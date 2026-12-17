import type { CatalogStore } from '../catalog-contracts.ts';

interface FanaticalAlgoliaKeyResponse {
    key: string;
    validUntil: number;
}

interface FanaticalHit {
    objectID: string;
    name: string;
    slug: string;
    type?: string;
    display_type?: string;
    cover?: string | null;
    discount_percent?: number;
    price?: Record<string, number>;
    fullPrice?: Record<string, number>;
    drm?: string[];
    operating_systems?: string[];
    categories?: string[];
    metacritic_score?: number | null;
    available_valid_until?: number | null;
    best_ever?: boolean;
}

interface FanaticalSearchResponse {
    results?: Array<{
        hits?: FanaticalHit[];
        nbHits?: number;
        page?: number;
        nbPages?: number;
    }>;
}

const FANATICAL_KEY_URL = 'https://www.fanatical.com/api/algolia/key';
const FANATICAL_ALGOLIA_APP_ID = 'W2M9492DDV';
const FANATICAL_ALGOLIA_URL = `https://${FANATICAL_ALGOLIA_APP_ID}-dsn.algolia.net/1/indexes/*/queries`;
const USER_AGENT =
    'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36';

export async function ingestFanaticalDeals(
    store: CatalogStore,
    signal?: AbortSignal,
): Promise<{ ingestedCount: number; atlCount: number }> {
    let ingestedCount = 0;
    let atlCount = 0;

    // 1. Fetch dynamic session key from Fanatical API
    const keyRes = await fetch(FANATICAL_KEY_URL, {
        headers: {
            'User-Agent': USER_AGENT,
            Accept: 'application/json',
        },
        signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15_000)]) : AbortSignal.timeout(15_000),
    });

    if (!keyRes.ok) {
        throw new Error(`Fanatical Algolia key endpoint returned HTTP ${keyRes.status}`);
    }

    const keyData = (await keyRes.json()) as FanaticalAlgoliaKeyResponse;
    if (!keyData.key) {
        throw new Error('Fanatical Algolia key missing from response');
    }

    // 2. Query Algolia index 'fan_discount' across 5 pages (~500 top deals)
    const maxPages = 5;
    const hitsPerPage = 100;

    for (let page = 0; page < maxPages; page++) {
        if (signal?.aborted) break;

        const body = {
            requests: [
                {
                    indexName: 'fan_discount',
                    params: `hitsPerPage=${hitsPerPage}&page=${page}&facetFilters=[["on_sale:true"]]`,
                },
            ],
        };

        const response = await fetch(FANATICAL_ALGOLIA_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-Algolia-API-Key': keyData.key,
                'X-Algolia-Application-Id': FANATICAL_ALGOLIA_APP_ID,
            },
            body: JSON.stringify(body),
            signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15_000)]) : AbortSignal.timeout(15_000),
        });

        if (!response.ok) {
            console.warn(`[Fanatical Ingestion] Algolia API returned HTTP ${response.status} on page ${page}`);
            break;
        }

        const data = (await response.json()) as FanaticalSearchResponse;
        const hits = data.results?.[0]?.hits || [];
        if (hits.length === 0) break;

        for (const hit of hits) {
            if (!hit.name || !hit.price || !hit.fullPrice) continue;

            const usdSale = hit.price.USD;
            const usdRegular = hit.fullPrice.USD;
            if (usdSale === undefined || usdRegular === undefined) continue;

            const saleCents = Math.round(usdSale * 100);
            const regularCents = Math.round(usdRegular * 100);
            if (regularCents <= 0 || saleCents < 0) continue;

            const discountPercent = hit.discount_percent
                ?? Math.min(Math.max(Math.round(((regularCents - saleCents) / regularCents) * 100), 0), 100);
            if (discountPercent < 5 && saleCents > 0) continue;

            const bannerImage = hit.cover
                ? `https://fanatical.imgix.net/product/original/${hit.cover}`
                : null;

            const dealUrl = hit.slug
                ? `https://www.fanatical.com/en/game/${hit.slug}`
                : 'https://www.fanatical.com/en/on-sale';

            const drmNotice = hit.drm && hit.drm.length > 0
                ? hit.drm.map((d) => d.toLowerCase() === 'steam' ? 'Steam' : d.toUpperCase()).join(', ')
                : 'Steam';

            const platforms = hit.operating_systems && hit.operating_systems.length > 0
                ? hit.operating_systems.map((os) => os === 'windows' ? 'PC' : os.toUpperCase()).join(', ')
                : 'PC';

            const gameId = await store.upsertGame({
                title: hit.name,
                cleanTitle: hit.name,
                bannerImage,
                headerImage: bannerImage,
                genres: hit.categories ?? [],
                metacriticScore: hit.metacritic_score ?? null,
                steamDeckStatus: hit.operating_systems?.includes('linux') ? 'playable' : 'unknown',
            });

            // 100% off detection -> freebie
            if (discountPercent === 100 || saleCents === 0) {
                await store.upsertFreebie({
                    gameId,
                    title: hit.name,
                    storeId: 'fanatical',
                    storeName: 'Fanatical',
                    giveawayUrl: dealUrl,
                    bannerImage,
                    worthCents: regularCents,
                    freebieType: 'keep_forever',
                    platforms,
                    instructions: 'Claim on Fanatical to receive your key.',
                    description: hit.name,
                    claimType: 'code_redemption',
                    startsAt: new Date(),
                    endsAt: hit.available_valid_until ? new Date(hit.available_valid_until * 1000) : null,
                    isActive: true,
                });
            }

            const isAtl = hit.best_ever ?? await store.recordPriceObservation(gameId, 'fanatical', saleCents);
            if (isAtl) atlCount++;

            const discountScore = Math.min(discountPercent * 0.5, 50);
            const atlBonus = isAtl ? 25 : 0;
            const dealScore = Number((discountScore + atlBonus + 25).toFixed(2));

            // Map regional currencies
            const regionalPrices: Record<string, { regularCents: number; saleCents: number }> = {
                USD: { regularCents, saleCents },
            };
            if (hit.price.GBP !== undefined && hit.fullPrice.GBP !== undefined) {
                regionalPrices.GBP = {
                    regularCents: Math.round(hit.fullPrice.GBP * 100),
                    saleCents: Math.round(hit.price.GBP * 100),
                };
            }
            if (hit.price.EUR !== undefined && hit.fullPrice.EUR !== undefined) {
                regionalPrices.EUR = {
                    regularCents: Math.round(hit.fullPrice.EUR * 100),
                    saleCents: Math.round(hit.price.EUR * 100),
                };
            }

            await store.upsertDeal({
                gameId,
                storeId: 'fanatical',
                storeName: 'Fanatical',
                dealId: `fanatical_${hit.objectID}`,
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
                expiresAt: hit.available_valid_until ? new Date(hit.available_valid_until * 1000) : null,
                regionalPrices,
                drmNotice,
                platforms,
            });

            ingestedCount++;
        }
    }

    return { ingestedCount, atlCount };
}
