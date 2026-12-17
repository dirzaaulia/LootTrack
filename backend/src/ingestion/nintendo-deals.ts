import type { CatalogStore } from '../catalog-contracts.ts';

interface NintendoAlgoliaHit {
    title: string;
    msrp?: number | null;
    salePrice?: number | null;
    lowestPrice?: number | null;
    horizontalHeaderImage?: string | null;
    boxart?: string | null;
    url?: string | null;
    nsuid?: string | null;
    slug?: string | null;
    objectID: string;
    releaseDateDisplay?: string | null;
    genres?: string[];
    publishers?: string[];
    developers?: string[];
    description?: string;
}

interface NintendoAlgoliaResponse {
    results?: Array<{
        hits?: NintendoAlgoliaHit[];
        nbHits?: number;
        page?: number;
        nbPages?: number;
    }>;
}

const ALGOLIA_URL = 'https://U3B6GR4UA3-dsn.algolia.net/1/indexes/*/queries';
const ALGOLIA_HEADERS = {
    'Content-Type': 'application/json',
    'X-Algolia-API-Key': 'c4da8be7fd29f0f5bfa42920b0a99dc7',
    'X-Algolia-Application-Id': 'U3B6GR4UA3',
};

export async function ingestNintendoDeals(
    store: CatalogStore,
    signal?: AbortSignal,
): Promise<{ ingestedCount: number; atlCount: number }> {
    let ingestedCount = 0;
    let atlCount = 0;

    // Fetch up to 5 pages of 100 deals (~500 active deals)
    const maxPages = 5;
    const hitsPerPage = 100;

    for (let page = 0; page < maxPages; page++) {
        if (signal?.aborted) break;

        const body = {
            requests: [
                {
                    indexName: 'ncom_game_en_us_title_asc',
                    params: `hitsPerPage=${hitsPerPage}&page=${page}&facetFilters=[["generalFilters:Deals"],["platform:Nintendo Switch"]]`,
                },
            ],
        };

        const response = await fetch(ALGOLIA_URL, {
            method: 'POST',
            headers: ALGOLIA_HEADERS,
            body: JSON.stringify(body),
            signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15_000)]) : AbortSignal.timeout(15_000),
        });

        if (!response.ok) {
            throw new Error(`Nintendo Algolia API returned HTTP ${response.status}`);
        }

        const data = (await response.json()) as NintendoAlgoliaResponse;
        const hits = data.results?.[0]?.hits || [];
        if (hits.length === 0) break;

        for (const hit of hits) {
            if (!hit.title || hit.salePrice === undefined || hit.salePrice === null || hit.msrp === undefined || hit.msrp === null) {
                continue;
            }

            const regularCents = Math.round(Number(hit.msrp) * 100);
            const saleCents = Math.round(Number(hit.salePrice) * 100);

            if (regularCents <= 0 || saleCents < 0 || saleCents > regularCents) continue;

            const discountPercent = regularCents > 0
                ? Math.round(((regularCents - saleCents) / regularCents) * 100)
                : 0;

            if (discountPercent < 5 && saleCents > 0) continue;

            const bannerImage = hit.horizontalHeaderImage || hit.boxart || null;
            const fullUrl = hit.url ? `https://www.nintendo.com${hit.url}` : 'https://www.nintendo.com/store/games/';

            const gameId = await store.upsertGame({
                title: hit.title,
                cleanTitle: hit.title,
                bannerImage,
                headerImage: bannerImage,
                releaseDate: hit.releaseDateDisplay ? hit.releaseDateDisplay.split('T')[0] : null,
                genres: hit.genres ?? [],
                publisher: hit.publishers?.[0] ?? null,
                developer: hit.developers?.[0] ?? null,
                steamDeckStatus: 'unsupported',
            });

            // If 100% off, also register as a freebie
            if (discountPercent === 100 || saleCents === 0) {
                await store.upsertFreebie({
                    gameId,
                    title: hit.title,
                    storeId: 'nintendo',
                    storeName: 'Nintendo eShop',
                    giveawayUrl: fullUrl,
                    bannerImage,
                    worthCents: regularCents,
                    freebieType: 'keep_forever',
                    platforms: 'Nintendo Switch',
                    instructions: 'Claim on Nintendo eShop to download to your Nintendo Switch.',
                    description: hit.description ?? null,
                    claimType: 'store_entitlement',
                    startsAt: new Date(),
                    endsAt: null,
                    isActive: true,
                });
            }

            const isAtl = await store.recordPriceObservation(gameId, 'nintendo', saleCents);
            if (isAtl) atlCount++;

            const discountScore = Math.min(discountPercent * 0.5, 50);
            const atlBonus = isAtl ? 25 : 0;
            const dealScore = Number((discountScore + atlBonus + 25).toFixed(2));

            const dealId = `nintendo_${hit.nsuid || hit.objectID}`;

            await store.upsertDeal({
                gameId,
                storeId: 'nintendo',
                storeName: 'Nintendo eShop',
                dealId,
                regularCents,
                saleCents,
                discountPercent,
                dealScore,
                dealUrl: fullUrl,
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
                drmNotice: 'Nintendo eShop Digital',
                platforms: 'Nintendo Switch',
            });

            ingestedCount++;
        }
    }

    return { ingestedCount, atlCount };
}
