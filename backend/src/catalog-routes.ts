import { createHash } from 'node:crypto';
import type { AffiliateConfig } from './affiliate.ts';
import { resolveAffiliateUrl } from './affiliate.ts';
import type { CatalogStore } from './catalog-contracts.ts';
import { HttpError, json, redirect } from './errors.ts';
import { handleImageProxy } from './image-proxy.ts';
import { runIngestionCycle } from './ingestion/ingestion-runner.ts';
import type { RateLimit } from './rate-limit.ts';
import { body, deviceToken } from './validation.ts';

export async function catalogRoute(
    request: Request,
    store: CatalogStore,
    rate: RateLimit,
    affiliateConfig?: AffiliateConfig,
): Promise<Response | null> {
    const url = new URL(request.url);
    const path = url.pathname;

    if (path === '/api/v1/admin/ingest' && request.method === 'POST') {
        const adminKey = request.headers.get('x-admin-key');
        const configuredKey = process.env.ADMIN_INGEST_KEY || 'loottrack-internal-secret';
        if (adminKey !== configuredKey) {
            throw new HttpError(401, 'UNAUTHORIZED');
        }
        const isSync = url.searchParams.get('sync') === 'true';
        if (isSync) {
            const stats = await runIngestionCycle(store);
            return json({ success: true, stats });
        }
        void runIngestionCycle(store);
        return json({ success: true, message: 'Ingestion cycle initiated in background' });
    }

    if (path === '/api/v1/admin/purge' && request.method === 'POST') {
        const adminKey = request.headers.get('x-admin-key');
        const configuredKey = process.env.ADMIN_INGEST_KEY || 'loottrack-internal-secret';
        if (adminKey !== configuredKey) {
            throw new HttpError(401, 'UNAUTHORIZED');
        }
        const staleHours = Number(url.searchParams.get('staleHours') ?? '24');
        const historyRetentionDays = Number(url.searchParams.get('historyDays') ?? '30');

        const stats = await store.purgeExpiredData(
            Number.isFinite(staleHours) ? staleHours : 24,
            Number.isFinite(historyRetentionDays) ? historyRetentionDays : 30,
        );
        return json({ success: true, stats });
    }

    if (path === '/api/v1/freebies' && request.method === 'GET') {
        const freebies = await store.getActiveFreebies();
        return json({
            success: true,
            count: freebies.length,
            freebies,
        });
    }

    if (path === '/api/v1/stores' && request.method === 'GET') {
        const stores = await store.getStoreSummaries();
        return json({
            success: true,
            count: stores.length,
            stores,
        });
    }

    if (path === '/api/v1/health/ingestion' && request.method === 'GET') {
        const stores = await store.getLatestIngestionRuns();
        return json({
            success: true,
            count: stores.length,
            stores,
        });
    }

    if (path === '/api/v1/image' && (request.method === 'GET' || request.method === 'HEAD')) {
        return handleImageProxy(request);
    }

    const gameDealsMatch = path.match(/^\/api\/v1\/games\/([a-zA-Z0-9_-]+)\/deals$/);
    if (gameDealsMatch && request.method === 'GET') {
        const gameId = gameDealsMatch[1];
        const deals = await store.getGameDeals(gameId);
        return json({
            success: true,
            gameId,
            count: deals.length,
            deals,
        });
    }

    const gameHistoryMatch = path.match(/^\/api\/v1\/games\/([a-zA-Z0-9_-]+)\/history$/);
    if (gameHistoryMatch && request.method === 'GET') {
        const gameId = gameHistoryMatch[1];
        const history = await store.getGamePriceHistory(gameId);
        return json({
            success: true,
            gameId,
            count: history.length,
            history,
        });
    }


    if (path === '/api/v1/deals' && request.method === 'GET') {
        const limitParam = Number(url.searchParams.get('limit') ?? '30');
        const offsetParam = Number(url.searchParams.get('offset') ?? '0');
        const minDiscountParam = Number(url.searchParams.get('minDiscount') ?? '10');
        const atlOnly = url.searchParams.get('atlOnly') === 'true';
        const storeId = url.searchParams.get('store') ?? url.searchParams.get('storeId') ?? undefined;
        const genre = url.searchParams.get('genre') ?? undefined;
        const platform = url.searchParams.get('platform') ?? undefined;
        const drm = url.searchParams.get('drm') ?? undefined;
        const search = url.searchParams.get('search') ?? url.searchParams.get('q') ?? undefined;
        
        let maxPriceCents: number | undefined;
        const maxPriceParam = url.searchParams.get('maxPrice');
        if (maxPriceParam) {
            const parsed = Number.parseFloat(maxPriceParam);
            if (Number.isFinite(parsed) && parsed >= 0) {
                // If <= 100 and has decimal, or <= 100, assume dollars, otherwise cents if >= 100
                maxPriceCents = parsed <= 100 ? Math.round(parsed * 100) : Math.round(parsed);
            }
        }

        const sortParam = url.searchParams.get('sortBy') ?? url.searchParams.get('sort');
        const validSorts = ['score', 'discount', 'price_asc', 'price_desc', 'metacritic'] as const;
        const sortBy = validSorts.find((s) => s === sortParam) ?? 'score';

        const deals = await store.getTopDeals({
            limit: Number.isInteger(limitParam) ? limitParam : 30,
            offset: Number.isInteger(offsetParam) ? offsetParam : 0,
            minDiscount: Number.isInteger(minDiscountParam) ? minDiscountParam : 10,
            maxPrice: maxPriceCents,
            atlOnly,
            storeId,
            genre,
            platform,
            drm,
            search,
            sortBy,
        });

        return json({
            success: true,
            count: deals.length,
            deals,
        });
    }

    if (path === '/api/v1/devices/guest' && request.method === 'POST') {
        const input = await body(request);
        const token = deviceToken(input.token);
        const tokenHash = createHash('sha256').update(token).digest('hex');

        if (!rate.take(`guest:${tokenHash.slice(0, 16)}`)) {
            throw new HttpError(429, 'RATE_LIMIT');
        }

        const freebiesEnabled = input.freebiesEnabled !== false;
        const weeklyAtlEnabled = input.weeklyAtlEnabled === true;

        await store.registerGuestSubscription({
            tokenHash,
            token,
            freebiesEnabled,
            weeklyAtlEnabled,
        });

        return json({ success: true });
    }

    if (path === '/api/v1/user/entitlements' && request.method === 'GET') {
        return json({
            success: true,
            tier: 'free',
            features: {
                maxAlerts: 10,
                customWebhook: false,
                pushPriority: 'normal',
                priceHistoryDays: 30,
                crossStoreAlerts: true,
            },
            proUpgrade: {
                priceUsd: 2.99,
                billingPeriod: 'monthly',
                unlimitedAlerts: true,
                instantPush: true,
                customDiscordWebhook: true,
                lifetimePriceHistory: true,
            },
        });
    }

    const goMatch = (request.method === 'GET' || request.method === 'HEAD')
        ? path.match(/^\/go\/(.+)$/)
        : null;
    if (goMatch) {
        let dealId: string;
        try {
            dealId = decodeURIComponent(goMatch[1]).trim();
        } catch {
            throw new HttpError(400, 'INVALID_DEAL_ID');
        }
        const found = dealId ? await store.getDealByDealId(dealId) : null;
        if (!found) throw new HttpError(404, 'DEAL_NOT_FOUND');
        return redirectDealUrl(found.dealUrl, found.storeId, affiliateConfig);
    }

    if ((path === '/api/redirect' || path === '/api/v1/redirect') && (request.method === 'GET' || request.method === 'HEAD')) {
        let targetUrl = url.searchParams.get('url');
        let storeId = url.searchParams.get('storeId') ?? undefined;
        const dealId = url.searchParams.get('dealId') ?? url.searchParams.get('dealID');

        if (!targetUrl && dealId) {
            const found = await store.getDealByDealId(dealId);
            if (found) {
                targetUrl = found.dealUrl;
                storeId = found.storeId;
            }
        }

        if (!targetUrl) throw new HttpError(400, 'URL_OR_DEALID_REQUIRED');
        return redirectDealUrl(targetUrl, storeId, affiliateConfig);
    }

    return null;
}

function redirectDealUrl(
    targetUrl: string,
    storeId: string | undefined,
    affiliateConfig?: AffiliateConfig,
): Response {
    try {
        const parsed = new URL(targetUrl);
        if (parsed.protocol !== 'https:' && parsed.protocol !== 'http:') {
            throw new Error();
        }
        const resolved = resolveAffiliateUrl(parsed.toString(), storeId, affiliateConfig);
        return redirect(resolved, 302);
    } catch {
        throw new HttpError(400, 'INVALID_REDIRECT_URL');
    }
}
