import { HttpError, json } from './errors.ts';
import { body } from './validation.ts';

const steamIdPattern = /^[0-9]{17}$/;
const vanityPattern = /^[A-Za-z0-9_-]{1,64}$/;
interface SteamProfile { steamId: string; name: string; avatarUrl: string }

export function steamDirectory(key: string, fetcher: typeof fetch = fetch) {
    return async (request: Request): Promise<Response | null> => {
        const path = new URL(request.url).pathname;
        if (path !== '/api/steam/profile' && path !== '/api/steam/library') return null;
        if (request.method !== 'POST') throw new HttpError(405, 'POST_REQUIRED');
        const input = await body(request);
        if (path === '/api/steam/profile') {
            return json(await profile(String(input.steamId ?? ''), String(input.vanity ?? ''), key, fetcher));
        }
        const id = String(input.steamId ?? '');
        if (!steamIdPattern.test(id)) throw new HttpError(400, 'INVALID_STEAM_ID');
        if (!key) throw new HttpError(503, 'STEAM_API_KEY_REQUIRED');
        const result = await steamJson('IPlayerService/GetOwnedGames/v1/', {
            steamid: id, include_appinfo: 'true', include_played_free_games: 'true',
        }, key, fetcher);
        const data = result.response;
        if (!data || !Number.isInteger(data.game_count) || !Array.isArray(data.games ?? [])) {
            throw new HttpError(403, 'STEAM_LIBRARY_PRIVATE');
        }
        const games = data.games ?? [];
        if (games.length !== data.game_count || games.some((g: any) => !Number.isInteger(g.appid) || g.appid <= 0)) {
            throw new HttpError(502, 'STEAM_LIBRARY_INVALID');
        }
        return json({ steamId: id, games });
    };
}

async function profile(id: string, vanity: string, key: string, fetcher: typeof fetch): Promise<SteamProfile> {
    if ((!steamIdPattern.test(id) || vanity) && (!vanityPattern.test(vanity) || id)) {
        throw new HttpError(400, 'INVALID_STEAM_PROFILE');
    }
    if (key) {
        if (vanity) {
            const resolved = await steamJson('ISteamUser/ResolveVanityURL/v1/', { vanityurl: vanity }, key, fetcher);
            id = resolved.response?.steamid ?? '';
            if (!steamIdPattern.test(id)) throw new HttpError(404, 'STEAM_PROFILE_NOT_FOUND');
        }
        const result = await steamJson('ISteamUser/GetPlayerSummaries/v2/', { steamids: id }, key, fetcher);
        const player = result.response?.players?.find((p: any) => p.steamid === id);
        if (!player) throw new HttpError(404, 'STEAM_PROFILE_NOT_FOUND');
        return { steamId: id, name: String(player.personaname ?? ''), avatarUrl: String(player.avatarfull ?? '') };
    }
    const url = new URL('https://steamcommunity.com/' + (id ? 'profiles/' + id : 'id/' + vanity) + '/');
    url.searchParams.set('xml', '1');
    const text = await upstream(url, fetcher);
    const resolved = /<steamID64>([0-9]{17})<\/steamID64>/.exec(text)?.[1];
    if (!resolved || (id && id !== resolved)) throw new HttpError(404, 'STEAM_PROFILE_NOT_FOUND');
    const name = /<steamID><!\[CDATA\[([\s\S]*?)\]\]><\/steamID>/.exec(text)?.[1] ?? '';
    return { steamId: resolved, name: name.slice(0, 128), avatarUrl: '' };
}

async function steamJson(path: string, values: Record<string, string>, key: string, fetcher: typeof fetch) {
    const url = new URL(path, 'https://api.steampowered.com/');
    url.search = new URLSearchParams({ ...values, key }).toString();
    try { return JSON.parse(await upstream(url, fetcher)); }
    catch { throw new HttpError(502, 'STEAM_UNAVAILABLE'); }
}

async function upstream(url: URL, fetcher: typeof fetch): Promise<string> {
    const response = await fetcher(url, { redirect: 'manual', signal: AbortSignal.timeout(10_000) });
    if (!response.ok || Number(response.headers.get('content-length') ?? 0) > MAX_BYTES) {
        await response.body?.cancel();
        throw new HttpError(502, 'STEAM_UNAVAILABLE');
    }
    const reader = response.body?.getReader();
    if (!reader) throw new HttpError(502, 'STEAM_UNAVAILABLE');
    const chunks: Uint8Array[] = [];
    let size = 0;
    try {
        for (;;) {
            const item = await reader.read();
            if (item.done) break;
            size += item.value.length;
            if (size > MAX_BYTES) throw new HttpError(502, 'STEAM_RESPONSE_TOO_LARGE');
            chunks.push(item.value);
        }
    } finally { await reader.cancel(); }
    const combined = new Uint8Array(size);
    let offset = 0;
    for (const chunk of chunks) { combined.set(chunk, offset); offset += chunk.length; }
    return new TextDecoder().decode(combined);
}
const MAX_BYTES = 4 * 1024 * 1024;
