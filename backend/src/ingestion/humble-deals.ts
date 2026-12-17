import type { CatalogStore } from '../catalog-contracts.ts';

interface HumbleResultItem {
    human_name: string;
    machine_name: string;
    current_price: [number, string]; // [price, currency] e.g. [14.99, "USD"]
    full_price: [number, string];    // [price, currency] e.g. [29.99, "USD"]
    delivery_types?: string[];       // e.g. ["steam", "download"]
    steam_app_id?: number | null;
    icon_image?: string;
    featured_image?: string;
}

interface HumbleApiResponse {
    results?: HumbleResultItem[];
}

const HUMBLE_ON_SALE_URL =
    'https://www.humblebundle.com/store/api/search?sort=discount&filter=onsale&request=1&page_size=40';

export async function ingestHumbleDeals(
    store: CatalogStore,
    signal?: AbortSignal,
): Promise<{ ingestedCount: number; atlCount: number }> {
    const response = await fetch(HUMBLE_ON_SALE_URL, {
        headers: {
            'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) LootTrack-Ingestion/1.0',
            Accept: 'application/json',
        },
        signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15_000)]) : AbortSignal.timeout(15_000),
    });

    if (!response.ok) {
        if (response.status === 403) {
            console.warn('[Humble Ingestion] Blocked by anti-bot challenge (HTTP 403); skipping.');
            return { ingestedCount: 0, atlCount: 0 };
        }
        throw new Error(`Humble Store API returned HTTP ${response.status}`);
    }

    const data = (await response.json()) as HumbleApiResponse;
    const items = data.results ?? [];

    let ingestedCount = 0;
    let atlCount = 0;

    for (const item of items) {
        if (!item.human_name || !item.current_price || !item.full_price) continue;

        const saleCents = Math.round(item.current_price[0] * 100);
        const regularCents = Math.round(item.full_price[0] * 100);
        if (regularCents <= 0 || saleCents < 0) continue;

        const discountPercent = Math.min(Math.max(Math.round(((regularCents - saleCents) / regularCents) * 100), 0), 100);
        if (discountPercent < 5) continue;

        const steamAppId = typeof item.steam_app_id === 'number' && item.steam_app_id > 0 ? item.steam_app_id : null;
        const bannerImage = item.featured_image ?? item.icon_image ?? null;

        const gameId = await store.upsertGame({
            title: item.human_name,
            cleanTitle: item.human_name,
            steamAppId,
            bannerImage,
            headerImage: bannerImage,
            steamDeckStatus: 'unknown',
        });

        const isAtl = await store.recordPriceObservation(gameId, 'humble', saleCents);
        if (isAtl) atlCount++;

        // Deal Score: (Discount % * 0.5) + (ATL Bonus: 25 pts) + (Popularity Tier: 25 pts)
        const discountScore = Math.min(discountPercent * 0.5, 50);
        const atlBonus = isAtl ? 25 : 0;
        const dealScore = Number((discountScore + atlBonus + 25).toFixed(2));

        const dealUrl = `https://www.humblebundle.com/store/${encodeURIComponent(item.machine_name)}`;

        await store.upsertDeal({
            gameId,
            storeId: 'humble',
            storeName: 'Humble Bundle',
            dealId: `humble_${item.machine_name}`,
            regularCents,
            saleCents,
            discountPercent,
            dealScore,
            dealUrl,
            voucherCode: null,
            steamRatingPercent: null,
            steamRatingText: null,
            isAllTimeLow: isAtl,
            isCheaperThanSteam: false,
            steamSavingsCents: 0,
            expiresAt: null,
        });

        ingestedCount++;
    }

    return { ingestedCount, atlCount };
}
