import type { CatalogStore } from '../catalog-contracts.ts';
import { getGbpToUsdRate } from './fx-rates.ts';

interface PlaystationProductMedia {
    role: string;
    type: string;
    url: string;
}

interface PlaystationProduct {
    id: string;
    name: string;
    platforms?: string[];
    media?: PlaystationProductMedia[];
    price?: {
        basePrice?: string | null;
        discountedPrice?: string | null;
        discountText?: string | null;
        isFree?: boolean;
    } | null;
}

interface PlaystationGraphQLResponse {
    data?: {
        categoryGridRetrieve?: {
            pageInfo?: {
                totalCount?: number;
                isLast?: boolean;
            };
            products?: PlaystationProduct[];
        };
    };
}

const PSN_GRAPHQL_URL = 'https://web.np.playstation.com/api/graphql/v1/op';
const PSN_DEALS_CATEGORY_ID = '803cee19-e5a1-4d59-a463-0b6b2701bf7c';
const PSN_SHA256 = '4ce7d410a4db2c8b635a48c1dcec375906ff63b19dadd87e073f8fd0c0481d35';

function parsePriceToCents(priceStr?: string | null): number {
    if (!priceStr) return 0;
    // Normalize commas to dots and remove currency symbols
    const cleaned = priceStr.replace(/[^0-9.,]/g, '').replace(',', '.');
    const parsed = Number.parseFloat(cleaned);
    return Number.isFinite(parsed) ? Math.round(parsed * 100) : 0;
}

function parseDiscountPercent(discountText?: string | null, regularCents = 0, saleCents = 0): number {
    if (discountText) {
        const match = discountText.match(/(\d+)%/);
        if (match) return Number.parseInt(match[1], 10);
    }
    if (regularCents > 0 && regularCents > saleCents) {
        return Math.round(((regularCents - saleCents) / regularCents) * 100);
    }
    return 0;
}

export async function ingestPlaystationDeals(
    store: CatalogStore,
    signal?: AbortSignal,
): Promise<{ ingestedCount: number; atlCount: number }> {
    let ingestedCount = 0;
    let atlCount = 0;

    // Fetch 10 pages of 50 items (~500 active deals)
    const pageSize = 50;
    const maxPages = 10;

    // Live GBP to USD exchange rate cached daily for canonical USD sorting
    const GBP_TO_USD = await getGbpToUsdRate(signal);

    for (let page = 0; page < maxPages; page++) {
        if (signal?.aborted) break;

        const queryUrl = new URL(PSN_GRAPHQL_URL);
        queryUrl.searchParams.set('operationName', 'categoryGridRetrieve');
        queryUrl.searchParams.set(
            'variables',
            JSON.stringify({
                id: PSN_DEALS_CATEGORY_ID,
                pageArgs: { size: pageSize, offset: page * pageSize },
                sortBy: { name: 'sales30', isAscending: false },
            }),
        );
        queryUrl.searchParams.set(
            'extensions',
            JSON.stringify({
                persistedQuery: {
                    version: 1,
                    sha256Hash: PSN_SHA256,
                },
            }),
        );

        const response = await fetch(queryUrl.toString(), {
            headers: {
                'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
                Accept: 'application/json',
                'Content-Type': 'application/json',
                'x-apollo-operation-name': 'categoryGridRetrieve',
                'apollo-require-preflight': 'true',
                'X-PSN-Store-Locale-Override': 'en-GB',
            },
            signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15_000)]) : AbortSignal.timeout(15_000),
        });

        if (!response.ok) {
            throw new Error(`PlayStation GraphQL API returned HTTP ${response.status}`);
        }

        const data = (await response.json()) as PlaystationGraphQLResponse;
        const products = data.data?.categoryGridRetrieve?.products || [];
        if (products.length === 0) break;

        for (const product of products) {
            if (!product.name || !product.price) continue;

            const gbpRegularCents = parsePriceToCents(product.price.basePrice);
            const gbpSaleCents = parsePriceToCents(product.price.discountedPrice);

            if (gbpRegularCents <= 0 && !product.price.isFree) continue;

            const discountPercent = parseDiscountPercent(product.price.discountText, gbpRegularCents, gbpSaleCents);
            if (discountPercent < 5 && !product.price.isFree) continue;

            // Normalized canonical USD cents
            const regularCents = Math.round(gbpRegularCents * GBP_TO_USD);
            const saleCents = Math.round(gbpSaleCents * GBP_TO_USD);

            // Select best high-res artwork
            const mediaList = product.media || [];
            const bannerImage = mediaList.find((m) => m.role === 'GAMEHUB_COVER_ART')?.url
                || mediaList.find((m) => m.role === 'MASTER')?.url
                || mediaList.find((m) => m.role === 'EDITION_KEY_ART')?.url
                || mediaList.find((m) => m.role === 'BACKGROUND')?.url
                || mediaList[0]?.url
                || null;

            const platforms = (product.platforms && product.platforms.length > 0)
                ? product.platforms.join(', ')
                : 'PlayStation 5, PlayStation 4';

            const dealUrl = `https://store.playstation.com/en-gb/product/${product.id}`;

            const gameId = await store.upsertGame({
                title: product.name,
                cleanTitle: product.name,
                bannerImage,
                headerImage: bannerImage,
                steamDeckStatus: 'unsupported',
            });

            // If freebie, register into freebies table
            if (product.price.isFree || discountPercent === 100 || saleCents === 0) {
                await store.upsertFreebie({
                    gameId,
                    title: product.name,
                    storeId: 'psn',
                    storeName: 'PlayStation Store',
                    giveawayUrl: dealUrl,
                    bannerImage,
                    worthCents: regularCents,
                    freebieType: 'keep_forever',
                    platforms,
                    instructions: 'Claim on PlayStation Store during promotional period to keep permanently in your library.',
                    description: product.name,
                    claimType: 'store_entitlement',
                    startsAt: new Date(),
                    endsAt: null,
                    isActive: true,
                });
            }

            const isAtl = await store.recordPriceObservation(gameId, 'psn', saleCents);
            if (isAtl) atlCount++;

            const discountScore = Math.min(discountPercent * 0.5, 50);
            const atlBonus = isAtl ? 25 : 0;
            const dealScore = Number((discountScore + atlBonus + 25).toFixed(2));

            await store.upsertDeal({
                gameId,
                storeId: 'psn',
                storeName: 'PlayStation Store',
                dealId: `psn_${product.id}`,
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
                    GBP: { regularCents: gbpRegularCents, saleCents: gbpSaleCents },
                    USD: { regularCents, saleCents },
                },
                drmNotice: 'PlayStation Network Digital',
                platforms,
            });

            ingestedCount++;
        }
    }

    return { ingestedCount, atlCount };
}
