import { RateLimit } from './rate-limit.ts';
import { HttpError, json } from './errors.ts';
import { alertRoute } from './routes.ts';
import { proxy } from './proxy.ts';
import type { AlertStore, VerifyIdentity } from './contracts.ts';

type SteamRoute = (request: Request) => Promise<Response | null>;
type CatalogRoute = (request: Request) => Promise<Response | null>;

export function createHandler(
    store: AlertStore, verify: VerifyIdentity, origins: Set<string>, steam?: SteamRoute, catalog?: CatalogRoute,
) {
    const users = new RateLimit(60);
    const global = new RateLimit(600);
    return async (request: Request): Promise<Response> => {
        if (!global.take('requests')) return json({ success: false, code: 'RATE_LIMIT' }, 429);
        const origin = request.headers.get('Origin');
        if (origin && !origins.has(origin)) return json({ success: false, code: 'ORIGIN_DENIED' }, 403);
        let response: Response;
        try { response = await dispatch(request, store, verify, users, steam, catalog); }
        catch (error) {
            const known = error instanceof HttpError;
            response = json({ success: false, code: known ? error.code : 'UNAVAILABLE' }, known ? error.status : 503);
        }
        if (response.headers.get('Access-Control-Allow-Origin') !== '*') {
            response.headers.delete('Access-Control-Allow-Origin');
            if (origin) response.headers.set('Access-Control-Allow-Origin', origin);
            response.headers.set('Vary', 'Origin');
        }
        response.headers.set('X-Content-Type-Options', 'nosniff');
        return response;
    };
}

async function dispatch(
    request: Request, store: AlertStore, verify: VerifyIdentity, rate: RateLimit,
    steam?: SteamRoute, catalog?: CatalogRoute,
): Promise<Response> {
    const path = new URL(request.url).pathname;
    if (request.method === 'OPTIONS') return new Response(null, { status: 204, headers: {
        'Access-Control-Allow-Methods': 'GET, POST, OPTIONS',
        'Access-Control-Allow-Headers': 'Authorization, Content-Type',
        'Access-Control-Max-Age': '600',
    } });
    if (path === '/healthz' && request.method === 'GET') {
        await store.ready();
        return json({ service: 'loottrack', status: 'ok' });
    }
    if (path.startsWith('/api/alerts/') || path.startsWith('/api/devices/')) {
        return alertRoute(request, store, verify, rate);
    }
    const steamResponse = await steam?.(request);
    if (steamResponse) return steamResponse;
    const catalogResponse = await catalog?.(request);
    if (catalogResponse) return catalogResponse;
    return await proxy(request) ?? json({ success: false, code: 'NOT_FOUND' }, 404);
}
