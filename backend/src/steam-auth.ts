import { randomBytes } from 'node:crypto';
import { HttpError, json } from './errors.ts';
import { body } from './validation.ts';
import { steamLoginUrl, verifySteam } from './steam-openid.ts';

type MintSteam = (steamId: string) => Promise<string>;
interface Session {
    expires: number; returnTo: string; verifying: boolean;
    status: 'pending' | 'ready' | 'failed'; steamId?: string; customToken?: string;
}

export function steamAuthentication(
    origin: string, mint: MintSteam, fetcher: typeof fetch = fetch, now = Date.now,
): (request: Request) => Promise<Response | null> {
    const sessions = new Map<string, Session>();
    return async (request) => {
        const url = new URL(request.url);
        if (!url.pathname.startsWith('/api/steam/auth/')) return null;
        for (const [key, value] of sessions) if (value.expires <= now()) sessions.delete(key);
        if (url.pathname === '/api/steam/auth/start' && request.method === 'POST') {
            return start(origin, sessions, now());
        }
        if (url.pathname === '/api/steam/auth/result' && request.method === 'POST') {
            return result(request, sessions);
        }
        if (url.pathname === '/api/steam/auth/callback' && request.method === 'GET') {
            return callback(url, sessions, mint, fetcher, now());
        }
        throw new HttpError(405, 'METHOD_NOT_ALLOWED');
    };
}

function start(origin: string, sessions: Map<string, Session>, now: number): Response {
    if (sessions.size >= 256) throw new HttpError(429, 'STEAM_LOGIN_LIMIT');
    const state = randomBytes(32).toString('hex');
    const returnTo = origin + '/api/steam/auth/callback?state=' + state;
    sessions.set(state, { expires: now + 180_000, returnTo, verifying: false, status: 'pending' });
    return json({ state, url: steamLoginUrl(returnTo, origin + '/') });
}

async function result(request: Request, sessions: Map<string, Session>): Promise<Response> {
    const input = await body(request);
    const state = String(input.state);
    const session = sessions.get(state);
    if (!session) throw new HttpError(410, 'STEAM_LOGIN_EXPIRED');
    if (session.status !== 'pending') sessions.delete(state);
    return json({ status: session.status, steamId: session.steamId, customToken: session.customToken });
}

async function callback(
    url: URL, sessions: Map<string, Session>, mint: MintSteam, fetcher: typeof fetch, now: number,
): Promise<Response> {
    const session = sessions.get(url.searchParams.get('state') ?? '');
    if (!session || session.verifying || session.status !== 'pending' || url.href.length > 16_384) {
        throw new HttpError(401, 'STEAM_LOGIN_INVALID');
    }
    session.verifying = true;
    try {
        session.steamId = await verifySteam(url.searchParams, session.returnTo, fetcher, now);
        session.customToken = await mint(session.steamId);
        session.status = 'ready';
    } catch {
        session.status = 'failed';
    }
    return new Response(null, {
        status: 303,
        headers: {
            Location: 'https://loottrack-app.web.app/sign-in/done.html',
            'Cache-Control': 'no-store',
            'Referrer-Policy': 'no-referrer',
        },
    });
}
