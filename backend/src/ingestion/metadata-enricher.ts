import type { GameRecord } from '../catalog-contracts.ts';

interface SteamAppDetailsResponse {
    [appId: string]: {
        success: boolean;
        data?: {
            name?: string;
            developers?: string[];
            publishers?: string[];
            genres?: Array<{ id: string; description: string }>;
            metacritic?: { score: number; url: string };
            header_image?: string;
            release_date?: { coming_soon: boolean; date: string };
        };
    };
}

interface IgdbGame {
    id: number;
    name: string;
    summary?: string;
    genres?: Array<{ id: number; name: string }>;
    involved_companies?: Array<{
        developer?: boolean;
        publisher?: boolean;
        company?: { name: string };
    }>;
    aggregated_rating?: number;
    first_release_date?: number;
    cover?: { url: string; image_id?: string };
}

// In-memory enrichment cache to prevent redundant external queries
const enrichedCache = new Map<string, Partial<GameRecord>>();
let igdbToken: { token: string; expiresAt: number } | null = null;

async function getTwitchToken(): Promise<string | null> {
    const clientId = process.env.TWITCH_CLIENT_ID;
    const clientSecret = process.env.TWITCH_CLIENT_SECRET;
    if (!clientId || !clientSecret) return null;

    const now = Date.now();
    if (igdbToken && igdbToken.expiresAt > now + 60_000) {
        return igdbToken.token;
    }

    try {
        const url = `https://id.twitch.tv/oauth2/token?client_id=${encodeURIComponent(clientId)}&client_secret=${encodeURIComponent(clientSecret)}&grant_type=client_credentials`;
        const res = await fetch(url, { method: 'POST' });
        if (!res.ok) return null;
        const data = (await res.json()) as { access_token: string; expires_in: number };
        igdbToken = {
            token: data.access_token,
            expiresAt: now + data.expires_in * 1000,
        };
        return igdbToken.token;
    } catch {
        return null;
    }
}

export async function enrichFromSteamStore(appId: number): Promise<Partial<GameRecord> | null> {
    const cacheKey = `steam:${appId}`;
    if (enrichedCache.has(cacheKey)) return enrichedCache.get(cacheKey)!;

    try {
        const url = `https://store.steampowered.com/api/appdetails?appids=${appId}&l=english`;
        const res = await fetch(url, {
            headers: {
                'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)',
                Accept: 'application/json',
            },
            signal: AbortSignal.timeout(5_000),
        });

        if (!res.ok) return null;

        const data = (await res.json()) as SteamAppDetailsResponse;
        const appData = data[appId]?.data;
        if (!data[appId]?.success || !appData) return null;

        const result: Partial<GameRecord> = {
            developer: appData.developers?.[0] ?? null,
            publisher: appData.publishers?.[0] ?? null,
            genres: appData.genres?.map((g) => g.description) ?? [],
            metacriticScore: appData.metacritic?.score ?? null,
            headerImage: appData.header_image ?? null,
            bannerImage: appData.header_image ?? null,
        };

        enrichedCache.set(cacheKey, result);
        return result;
    } catch {
        return null;
    }
}

export async function enrichFromIgdb(gameTitle: string): Promise<Partial<GameRecord> | null> {
    const cacheKey = `igdb:${gameTitle.toLowerCase().trim()}`;
    if (enrichedCache.has(cacheKey)) return enrichedCache.get(cacheKey)!;

    const clientId = process.env.TWITCH_CLIENT_ID;
    const token = await getTwitchToken();
    if (!clientId || !token) return null;

    try {
        const cleanSearch = gameTitle.replace(/["\\]/g, ' ').trim();
        const body = `search "${cleanSearch}"; fields name, summary, genres.name, involved_companies.developer, involved_companies.publisher, involved_companies.company.name, aggregated_rating, cover.url; limit 1;`;

        const res = await fetch('https://api.igdb.com/v4/games', {
            method: 'POST',
            headers: {
                'Client-ID': clientId,
                Authorization: `Bearer ${token}`,
                Accept: 'application/json',
            },
            body,
            signal: AbortSignal.timeout(5_000),
        });

        if (!res.ok) return null;

        const data = (await res.json()) as IgdbGame[];
        const item = data[0];
        if (!item) return null;

        const dev = item.involved_companies?.find((c) => c.developer)?.company?.name ?? null;
        const pub = item.involved_companies?.find((c) => c.publisher)?.company?.name ?? null;
        const genres = item.genres?.map((g) => g.name) ?? [];
        const coverUrl = item.cover?.url ? `https:${item.cover.url.replace('/t_thumb/', '/t_cover_big/')}` : null;

        const result: Partial<GameRecord> = {
            developer: dev,
            publisher: pub,
            genres,
            metacriticScore: item.aggregated_rating ? Math.round(item.aggregated_rating) : null,
            bannerImage: coverUrl,
            headerImage: coverUrl,
        };

        enrichedCache.set(cacheKey, result);
        return result;
    } catch {
        return null;
    }
}
