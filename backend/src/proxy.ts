import { json } from './errors.ts';

const STEAM_DECK_URL = 'https://store.steampowered.com/saleaction/ajaxgetdeckappcompatibilityreport';
const STEAM_WISHLIST_URL = 'https://api.steampowered.com/IWishlistService/GetWishlist/v1/';
const USER_AGENT = 'LootTrack-Backend/1.0 (+https://lt.dirzaaulia.com)';

async function forwardSteamJson(targetUrl: string): Promise<Response> {
    try {
        const res = await fetch(targetUrl, {
            headers: {
                'User-Agent': USER_AGENT,
                Accept: 'application/json',
            },
            signal: AbortSignal.timeout(10_000),
        });
        if (!res.ok) {
            return json({ success: false, code: 'STEAM_UPSTREAM_ERROR' }, 502);
        }
        const text = await res.text();
        return new Response(text, {
            status: 200,
            headers: {
                'Content-Type': 'application/json; charset=utf-8',
                'Cache-Control': 'public, max-age=300',
            },
        });
    } catch {
        return json({ success: false, code: 'STEAM_UNAVAILABLE' }, 503);
    }
}

export async function proxy(request: Request): Promise<Response | null> {
    if (request.method !== 'GET') return null;
    const url = new URL(request.url);

    if (url.pathname === '/api/steam/deck') {
        const appId = url.searchParams.get('nAppID')?.trim();
        if (!appId || !/^\d{1,12}$/.test(appId)) {
            return json({ success: false, code: 'INVALID_APP_ID' }, 400);
        }
        return forwardSteamJson(`${STEAM_DECK_URL}?nAppID=${encodeURIComponent(appId)}`);
    }

    if (url.pathname === '/api/steam/wishlist') {
        const steamId = url.searchParams.get('steamid')?.trim();
        if (!steamId || !/^\d{17}$/.test(steamId)) {
            return json({ success: false, code: 'INVALID_STEAM_ID' }, 400);
        }
        return forwardSteamJson(`${STEAM_WISHLIST_URL}?steamid=${encodeURIComponent(steamId)}`);
    }

    return null;
}
