import type { CatalogStore } from '../catalog-contracts.ts';

interface GmgHit {
    GameVariantId?: number;
    ProductId?: number;
    DisplayName?: string;
    Url?: string;
    ImageUrl?: string;
    PlatformName?: string[];
    PublisherName?: string;
    SteamAppId?: string | number | null;
    DrmName?: string;
    Genre?: string[];
    Regions?: {
        US?: {
            Mrp?: number;
            Rrp?: number;
            Drp?: number;
            DrpDiscountPercentage?: number;
            CurrencyCode?: string;
        };
        GB?: {
            Mrp?: number;
            Drp?: number;
        };
        EU?: {
            Mrp?: number;
            Drp?: number;
        };
    };
    objectID?: string;
}

interface GmgSearchResponse {
    results?: Array<{
        hits?: GmgHit[];
        nbHits?: number;
        page?: number;
        nbPages?: number;
    }>;
}

const GMG_ALGOLIA_APP_ID = 'SCZIZSP09Z';
const GMG_ALGOLIA_API_KEY = '5420d3ea58371da39dacf5a666ee94da';
const GMG_ALGOLIA_URL = `https://${GMG_ALGOLIA_APP_ID}-dsn.algolia.net/1/indexes/*/queries`;
const GMG_REFERER = 'https://www.greenmangaming.com/';
const USER_AGENT =
    'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36';

export async function ingestGmgDeals(
    store: CatalogStore,
    signal?: AbortSignal,
): Promise<{ ingestedCount: number; atlCount: number }> {
    let ingestedCount = 0;
    let atlCount = 0;
    const hitsPerPage = 100;
    const maxPages = 10; // ~1,000 deals max

    for (let page = 0; page < maxPages; page++) {
        if (signal?.aborted) break;

        const body = {
            requests: [
                {
                    indexName: 'prod_ProductSearch_US_Drp_DESC',
                    params: `hitsPerPage=${hitsPerPage}&page=${page}&numericFilters=["Regions.US.DrpDiscountPercentage>0"]`,
                },
            ],
        };

        const res = await fetch(GMG_ALGOLIA_URL, {
            method: 'POST',
            headers: {
                'x-algolia-application-id': GMG_ALGOLIA_APP_ID,
                'x-algolia-api-key': GMG_ALGOLIA_API_KEY,
                Referer: GMG_REFERER,
                'Content-Type': 'application/json',
                'User-Agent': USER_AGENT,
            },
            body: JSON.stringify(body),
            signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15_000)]) : AbortSignal.timeout(15_000),
        });

        if (!res.ok) {
            console.warn(`[GMG Deals] Query returned HTTP ${res.status} on page ${page}`);
            break;
        }

        const data = (await res.json()) as GmgSearchResponse;
        const result = data.results?.[0];
        const hits = result?.hits ?? [];
        if (hits.length === 0) break;

        for (const hit of hits) {
            if (!hit.DisplayName || !hit.Regions?.US) continue;

            const usPricing = hit.Regions.US;
            const salePrice = usPricing.Drp ?? usPricing.Mrp;
            const regularPrice = usPricing.Rrp ?? usPricing.Mrp ?? salePrice;

            if (salePrice === undefined || regularPrice === undefined) continue;

            const saleCents = Math.round(salePrice * 100);
            const regularCents = Math.round(regularPrice * 100);
            if (regularCents <= 0 || saleCents < 0) continue;

            const discountPercent = usPricing.DrpDiscountPercentage
                ?? Math.min(Math.max(Math.round(((regularCents - saleCents) / regularCents) * 100), 0), 100);

            if (discountPercent < 5 && saleCents > 0) continue;

            const parsedAppId = hit.SteamAppId ? parseInt(String(hit.SteamAppId), 10) : null;
            const steamAppId = parsedAppId && !isNaN(parsedAppId) ? parsedAppId : null;

            const bannerImage = hit.ImageUrl
                ? (hit.ImageUrl.startsWith('http') ? hit.ImageUrl : `https://images.greenmangaming.com${hit.ImageUrl}`)
                : null;

            const dealUrl = hit.Url
                ? (hit.Url.startsWith('http') ? hit.Url : `https://www.greenmangaming.com${hit.Url}`)
                : 'https://www.greenmangaming.com/';

            const platforms = hit.PlatformName && hit.PlatformName.length > 0
                ? hit.PlatformName.join(', ')
                : 'PC';

            const drmNotice = hit.DrmName ? hit.DrmName : 'Steam';

            const gameId = await store.upsertGame({
                title: hit.DisplayName,
                cleanTitle: hit.DisplayName,
                steamAppId,
                bannerImage,
                headerImage: bannerImage,
                genres: hit.Genre ?? [],
                publisher: hit.PublisherName ?? null,
                steamDeckStatus: platforms.toLowerCase().includes('pc') ? 'playable' : 'unknown',
            });

            // 100% off detection -> freebie
            if (discountPercent === 100 || saleCents === 0) {
                await store.upsertFreebie({
                    gameId,
                    title: hit.DisplayName,
                    storeId: 'greenmangaming',
                    storeName: 'Green Man Gaming',
                    giveawayUrl: dealUrl,
                    bannerImage,
                    worthCents: regularCents,
                    freebieType: 'keep_forever',
                    platforms,
                    instructions: 'Claim on Green Man Gaming store to activate your key.',
                    description: hit.DisplayName,
                    claimType: 'code_redemption',
                    startsAt: new Date(),
                    endsAt: null,
                    isActive: true,
                });
            }

            const regionalPrices: Record<string, { regularCents: number; saleCents: number }> = {
                USD: { regularCents, saleCents },
            };
            if (hit.Regions.GB?.Drp && hit.Regions.GB?.Mrp) {
                regionalPrices.GBP = {
                    regularCents: Math.round(hit.Regions.GB.Mrp * 100),
                    saleCents: Math.round(hit.Regions.GB.Drp * 100),
                };
            }
            if (hit.Regions.EU?.Drp && hit.Regions.EU?.Mrp) {
                regionalPrices.EUR = {
                    regularCents: Math.round(hit.Regions.EU.Mrp * 100),
                    saleCents: Math.round(hit.Regions.EU.Drp * 100),
                };
            }

            const isAllTimeLow = discountPercent >= 80;
            await store.upsertDeal({
                gameId,
                storeId: 'greenmangaming',
                storeName: 'Green Man Gaming',
                dealId: `gmg-${hit.GameVariantId || hit.ProductId || hit.objectID || hit.DisplayName}`,
                regularCents,
                saleCents,
                discountPercent,
                dealScore: discountPercent,
                dealUrl,
                isAllTimeLow,
                isCheaperThanSteam: false,
                steamSavingsCents: 0,
                regionalPrices,
                drmNotice,
                platforms,
            });

            ingestedCount++;
            if (isAllTimeLow) {
                atlCount++;
            }
        }

        const nbPages = result?.nbPages ?? 1;
        if (page + 1 >= nbPages) break;

        // 250ms courteous delay between pages
        await new Promise((r) => setTimeout(r, 250));
    }

    return { ingestedCount, atlCount };
}
