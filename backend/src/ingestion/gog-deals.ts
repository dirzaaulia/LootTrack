import type { CatalogStore } from '../catalog-contracts.ts';

interface GogProductPrice {
    baseMoney?: { amount?: string };
    finalMoney?: { amount?: string };
    discountPercentage?: number;
}

interface GogProductItem {
    id: string;
    title: string;
    slug: string;
    price?: GogProductPrice;
    coverHorizontal?: string;
    coverVertical?: string;
    operatingSystems?: string[];
    genres?: Array<{ name: string; slug: string }>;
    publishers?: string[];
    developers?: string[];
    releaseDate?: string;
}

interface GogCatalogResponse {
    products?: GogProductItem[];
    pages?: number;
}

const GOG_BASE_CATALOG_URL =
    'https://catalog.gog.com/v1/catalog?limit=48&order=desc:discount&discounted=true&countryCode=US&locale=en-US';
const GOG_FREEBIES_CATALOG_URL =
    'https://catalog.gog.com/v1/catalog?limit=48&price=between:0,0&discounted=true&countryCode=US&locale=en-US';

export async function ingestGogDeals(
    store: CatalogStore,
    signal?: AbortSignal,
): Promise<{ ingestedCount: number; atlCount: number }> {
    let ingestedCount = 0;
    let atlCount = 0;

    // Fetch 100%-off freebie page first, then up to 10 pages of 48 discounted items (~480 deals)
    const maxPages = 10;
    const pageUrls = [
        GOG_FREEBIES_CATALOG_URL,
        ...Array.from({ length: maxPages }, (_, idx) => `${GOG_BASE_CATALOG_URL}&page=${idx + 1}`),
    ];

    for (const pageUrl of pageUrls) {
        if (signal?.aborted) break;

        const response = await fetch(pageUrl, {
            headers: {
                'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) LootTrack-Ingestion/1.0',
                Accept: 'application/json',
            },
            signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15_000)]) : AbortSignal.timeout(15_000),
        });

        if (!response.ok) {
            throw new Error(`GOG Catalog API returned HTTP ${response.status} on ${pageUrl}`);
        }

        const data = (await response.json()) as GogCatalogResponse;
        const items = data.products ?? [];
        if (items.length === 0) {
            if (pageUrl === GOG_FREEBIES_CATALOG_URL) continue;
            break;
        }

        for (const item of items) {
            if (!item.title || !item.price?.finalMoney?.amount || !item.price?.baseMoney?.amount) continue;

            const saleCents = Math.round(Number.parseFloat(item.price.finalMoney.amount) * 100);
            const regularCents = Math.round(Number.parseFloat(item.price.baseMoney.amount) * 100);
            if (regularCents <= 0 || saleCents < 0) continue;

            const discountPercent = item.price.discountPercentage
                ?? Math.min(Math.max(Math.round(((regularCents - saleCents) / regularCents) * 100), 0), 100);
            if (discountPercent < 5 && saleCents > 0) continue;

            const bannerImage = item.coverHorizontal ?? item.coverVertical ?? null;

            const platforms = item.operatingSystems && item.operatingSystems.length > 0
                ? item.operatingSystems.map((os) => os === 'windows' ? 'PC' : os.toUpperCase()).join(', ')
                : 'PC';

            const gameId = await store.upsertGame({
                title: item.title,
                cleanTitle: item.title,
                gogId: item.id,
                bannerImage,
                headerImage: bannerImage,
                releaseDate: item.releaseDate ? item.releaseDate.split('T')[0] : null,
                genres: (item.genres ?? []).map((g) => g.name),
                publisher: item.publishers?.[0] ?? null,
                developer: item.developers?.[0] ?? null,
                steamDeckStatus: item.operatingSystems?.includes('linux') ? 'playable' : 'unknown',
            });

            const dealUrl = item.slug ? `https://www.gog.com/game/${item.slug}` : 'https://www.gog.com';

            // If freebie, register in freebies table
            if (saleCents === 0 || discountPercent === 100) {
                await store.upsertFreebie({
                    gameId,
                    title: item.title,
                    storeId: 'gog',
                    storeName: 'GOG',
                    giveawayUrl: dealUrl,
                    bannerImage,
                    worthCents: regularCents,
                    freebieType: 'keep_forever',
                    platforms,
                    instructions: 'Claim on GOG to add DRM-free permanently to your account.',
                    description: item.title,
                    claimType: 'store_entitlement',
                    startsAt: new Date(),
                    endsAt: null,
                    isActive: true,
                });
            }

            const isAtl = await store.recordPriceObservation(gameId, 'gog', saleCents);
            if (isAtl) atlCount++;

            const discountScore = Math.min(discountPercent * 0.5, 50);
            const atlBonus = isAtl ? 25 : 0;
            const dealScore = Number((discountScore + atlBonus + 25).toFixed(2));

            await store.upsertDeal({
                gameId,
                storeId: 'gog',
                storeName: 'GOG',
                dealId: `gog_${item.id}`,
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
                regionalPrices: {
                    USD: { regularCents, saleCents },
                },
                drmNotice: 'DRM-Free',
                platforms,
            });

            ingestedCount++;
        }
    }

    return { ingestedCount, atlCount };
}
