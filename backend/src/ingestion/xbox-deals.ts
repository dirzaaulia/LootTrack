import type { CatalogStore } from '../catalog-contracts.ts';

interface XboxCatalogImage {
    ImagePurpose: string;
    Uri: string;
}

interface XboxProduct {
    ProductId: string;
    Properties?: {
        Categories?: string[];
    };
    LocalizedProperties?: Array<{
        ProductTitle?: string;
        PublisherName?: string;
        DeveloperName?: string;
        ProductDescription?: string;
        Images?: XboxCatalogImage[];
    }>;
    DisplaySkuAvailabilities?: Array<{
        Availabilities?: Array<{
            OrderManagementData?: {
                Price?: {
                    CurrencyCode?: string;
                    MSRP?: number;
                    ListPrice?: number;
                    WholesalePrice?: number;
                };
            };
        }>;
    }>;
}

interface XboxCatalogResponse {
    Products?: XboxProduct[];
}

const XBOX_DEALS_PAGE_URL = 'https://www.microsoft.com/en-us/store/deals/games/xbox';
const XBOX_CATALOG_API_URL = 'https://displaycatalog.mp.microsoft.com/v7.0/products';
const USER_AGENT =
    'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36';

function normalizeImageUrl(uri?: string | null): string | null {
    if (!uri) return null;
    if (uri.startsWith('//')) return `https:${uri}`;
    return uri;
}

export async function ingestXboxDeals(
    store: CatalogStore,
    signal?: AbortSignal,
): Promise<{ ingestedCount: number; atlCount: number }> {
    let ingestedCount = 0;
    let atlCount = 0;

    // 1. Fetch deal product IDs from public Microsoft deals pages (skip 0, 90, 180, 270)
    const productIds = new Set<string>();
    const skipSteps = [0, 90, 180, 270];

    for (const skip of skipSteps) {
        if (signal?.aborted) break;

        const pageUrl = skip === 0 ? XBOX_DEALS_PAGE_URL : `${XBOX_DEALS_PAGE_URL}?skipitems=${skip}`;
        try {
            const pageRes = await fetch(pageUrl, {
                headers: { 'User-Agent': USER_AGENT },
                signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15_000)]) : AbortSignal.timeout(15_000),
            });

            if (!pageRes.ok) continue;

            const html = await pageRes.text();
            const matches = html.matchAll(/\/p\/[^\/]+\/([a-zA-Z0-9]{12})/g);
            for (const match of matches) {
                if (match[1]) productIds.add(match[1].toLowerCase());
            }
        } catch (err) {
            console.warn(`[Xbox Ingestion] Error fetching deals page with skip=${skip}:`, err);
        }
    }

    const idList = Array.from(productIds);
    if (idList.length === 0) {
        console.warn('[Xbox Ingestion] No Xbox product IDs discovered from deals page');
        return { ingestedCount: 0, atlCount: 0 };
    }

    // 2. Query DisplayCatalog API in chunks of 30 products
    const chunkSize = 30;
    for (let i = 0; i < idList.length; i += chunkSize) {
        if (signal?.aborted) break;

        const chunk = idList.slice(i, i + chunkSize);
        const catalogUrl = `${XBOX_CATALOG_API_URL}?bigIds=${chunk.join(',')}&market=US&languages=en-us`;

        try {
            const response = await fetch(catalogUrl, {
                headers: {
                    'User-Agent': USER_AGENT,
                    Accept: 'application/json',
                },
                signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15_000)]) : AbortSignal.timeout(15_000),
            });

            if (!response.ok) {
                console.warn(`[Xbox Ingestion] DisplayCatalog API returned HTTP ${response.status}`);
                continue;
            }

            const data = (await response.json()) as XboxCatalogResponse;
            const products = data.Products || [];

            for (const product of products) {
                const localized = product.LocalizedProperties?.[0];
                const priceData =
                    product.DisplaySkuAvailabilities?.[0]?.Availabilities?.[0]?.OrderManagementData?.Price;

                if (!localized?.ProductTitle || !priceData) continue;

                const msrp = priceData.MSRP ?? 0;
                const listPrice = priceData.ListPrice ?? 0;

                const regularCents = Math.round(msrp * 100);
                const saleCents = Math.round(listPrice * 100);

                if (regularCents <= 0 && saleCents <= 0) continue;

                const discountPercent = regularCents > 0
                    ? Math.round(((regularCents - saleCents) / regularCents) * 100)
                    : 0;

                // Pick banner image
                const images = localized.Images || [];
                const bannerUri = images.find((img) => img.ImagePurpose === 'SuperHeroArt')?.Uri
                    || images.find((img) => img.ImagePurpose === 'TitledHeroArt')?.Uri
                    || images.find((img) => img.ImagePurpose === 'Poster')?.Uri
                    || images.find((img) => img.ImagePurpose === 'BoxArt')?.Uri
                    || images[0]?.Uri;

                const bannerImage = normalizeImageUrl(bannerUri);
                const dealUrl = `https://www.xbox.com/en-us/games/store/p/${product.ProductId.toLowerCase()}`;
                const genres = product.Properties?.Categories ?? [];
                const publisher = localized.PublisherName ?? null;
                const developer = localized.DeveloperName ?? null;
                const description = localized.ProductDescription ?? null;

                const gameId = await store.upsertGame({
                    title: localized.ProductTitle,
                    cleanTitle: localized.ProductTitle,
                    bannerImage,
                    headerImage: bannerImage,
                    steamDeckStatus: 'unknown',
                    genres,
                    publisher,
                    developer,
                });

                // Freebie registration for 100% off promotions
                if (discountPercent === 100 || (saleCents === 0 && regularCents > 0)) {
                    await store.upsertFreebie({
                        gameId,
                        title: localized.ProductTitle,
                        storeId: 'xbox',
                        storeName: 'Xbox / Microsoft Store',
                        giveawayUrl: dealUrl,
                        bannerImage,
                        worthCents: regularCents,
                        freebieType: 'keep_forever',
                        platforms: 'Xbox Series X|S, Xbox One, PC',
                        instructions: 'Claim on Xbox / Microsoft Store to keep permanently in your library.',
                        description,
                        claimType: 'store_entitlement',
                        startsAt: new Date(),
                        endsAt: null,
                        isActive: true,
                    });
                }

                const isAtl = await store.recordPriceObservation(gameId, 'xbox', saleCents);
                if (isAtl) atlCount++;

                const discountScore = Math.min(discountPercent * 0.5, 50);
                const atlBonus = isAtl ? 25 : 0;
                const dealScore = Number((discountScore + atlBonus + 25).toFixed(2));

                await store.upsertDeal({
                    gameId,
                    storeId: 'xbox',
                    storeName: 'Xbox / Microsoft Store',
                    dealId: `xbox_${product.ProductId.toLowerCase()}`,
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
                    drmNotice: 'Xbox Play Anywhere / Microsoft Store',
                    platforms: 'Xbox Series X|S, Xbox One, PC',
                });

                ingestedCount++;
            }
        } catch (err) {
            console.warn(`[Xbox Ingestion] Error processing chunk:`, err);
        }
    }

    return { ingestedCount, atlCount };
}
