import type { CatalogStore } from '../catalog-contracts.ts';

interface EpicKeyImage {
    type?: string;
    url?: string;
}

interface EpicOfferNode {
    id?: string;
    title?: string;
    namespace?: string;
    description?: string;
    productSlug?: string | null;
    urlSlug?: string | null;
    seller?: { name?: string };
    categories?: Array<{ path?: string }>;
    catalogNs?: { mappings?: Array<{ pageSlug?: string; pageType?: string }> };
    offerMappings?: Array<{ pageSlug?: string; pageType?: string }>;
    keyImages?: EpicKeyImage[];
    price?: {
        totalPrice?: {
            discountPrice?: number;
            originalPrice?: number;
            currencyCode?: string;
        };
        lineOffers?: Array<{
            appliedRules?: Array<{ endDate?: string }>;
        }>;
    };
}

interface EpicModule {
    offers?: Array<{ offer?: EpicOfferNode }>;
    slides?: Array<{ offer?: EpicOfferNode } & EpicOfferNode>;
    modules?: EpicModule[];
}

interface EpicStorefrontResponse {
    data?: {
        Storefront?: {
            storefrontModulesPaginated?: {
                modules?: EpicModule[];
            };
        };
    };
}

const EPIC_STOREFRONT_URL =
    'https://store-site-backend-static-ipv4.ak.epicgames.com/storefrontLayout?locale=en-US&country=US';
const USER_AGENT = 'LootTrack-Ingestion/1.0 (+https://lt.dirzaaulia.com)';

function collectOffers(modules: EpicModule[], out: Map<string, EpicOfferNode>): void {
    for (const mod of modules) {
        for (const entry of mod.offers ?? []) {
            const offer = entry.offer;
            if (offer?.id && offer.title) {
                out.set(offer.id, offer);
            }
        }
        for (const slide of mod.slides ?? []) {
            const offer = slide.offer ?? slide;
            if (offer?.id && offer.title) {
                out.set(offer.id, offer);
            }
        }
        if (Array.isArray(mod.modules) && mod.modules.length > 0) {
            collectOffers(mod.modules, out);
        }
    }
}

export async function ingestEpicDeals(
    store: CatalogStore,
    signal?: AbortSignal,
): Promise<{ ingestedCount: number; atlCount: number }> {
    let ingestedCount = 0;
    let atlCount = 0;

    const res = await fetch(EPIC_STOREFRONT_URL, {
        headers: {
            'User-Agent': USER_AGENT,
            Accept: 'application/json',
        },
        signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15_000)]) : AbortSignal.timeout(15_000),
    });

    if (!res.ok) {
        throw new Error(`Epic Games storefront endpoint returned HTTP ${res.status}`);
    }

    const payload = (await res.json()) as EpicStorefrontResponse;
    const rootModules = payload.data?.Storefront?.storefrontModulesPaginated?.modules ?? [];
    const offerMap = new Map<string, EpicOfferNode>();
    collectOffers(rootModules, offerMap);

    for (const offer of offerMap.values()) {
        if (signal?.aborted) break;
        if (!offer.id || !offer.title) continue;

        const totalPrice = offer.price?.totalPrice;
        if (!totalPrice) continue;

        const saleCents = totalPrice.discountPrice ?? -1;
        const regularCents = totalPrice.originalPrice ?? 0;
        if (regularCents <= 0 || saleCents < 0 || saleCents >= regularCents) continue;

        const discountPercent = Math.min(
            Math.max(Math.round(((regularCents - saleCents) / regularCents) * 100), 0),
            100,
        );
        if (discountPercent < 5 && saleCents > 0) continue;

        const slug =
            offer.offerMappings?.find((m) => m.pageSlug)?.pageSlug ??
            offer.catalogNs?.mappings?.find((m) => m.pageSlug)?.pageSlug ??
            (offer.productSlug && offer.productSlug !== '[]' ? offer.productSlug : null) ??
            offer.urlSlug ??
            null;

        const dealUrl = slug
            ? `https://store.epicgames.com/p/${encodeURIComponent(slug)}`
            : 'https://store.epicgames.com/en-US/browse?sortBy=relevancy&priceTier=tierDiscouted';

        const bannerImage =
            offer.keyImages?.find((img) => img.type === 'OfferImageWide')?.url ??
            offer.keyImages?.find((img) => img.type === 'DieselStoreFrontWide')?.url ??
            offer.keyImages?.find((img) => img.type === 'Thumbnail')?.url ??
            offer.keyImages?.[0]?.url ??
            null;

        const endDateStr = offer.price?.lineOffers?.[0]?.appliedRules?.[0]?.endDate;
        const expiresAt = endDateStr ? new Date(endDateStr) : null;

        const gameId = await store.upsertGame({
            title: offer.title,
            cleanTitle: offer.title,
            epicSlug: slug,
            bannerImage,
            headerImage: bannerImage,
            publisher: offer.seller?.name ?? null,
            steamDeckStatus: 'unknown',
        });

        const isAllTimeLow = await store.recordPriceObservation(gameId, 'epic', saleCents);
        const discountScore = Math.min(discountPercent * 0.5, 50);
        const atlBonus = isAllTimeLow ? 25 : 0;
        const dealScore = Number((discountScore + atlBonus + 25).toFixed(2));

        await store.upsertDeal({
            gameId,
            storeId: 'epic',
            storeName: 'Epic Games Store',
            dealId: `epic_${offer.id}`,
            regularCents,
            saleCents,
            discountPercent,
            dealScore,
            dealUrl,
            voucherCode: null,
            steamRatingPercent: null,
            steamRatingText: null,
            isAllTimeLow,
            isCheaperThanSteam: false,
            steamSavingsCents: 0,
            expiresAt: expiresAt && !Number.isNaN(expiresAt.getTime()) ? expiresAt : null,
            regionalPrices: {
                USD: { regularCents, saleCents },
            },
            drmNotice: 'Epic Games Launcher',
            platforms: 'PC',
        });

        if (discountPercent === 100 || saleCents === 0) {
            await store.upsertFreebie({
                gameId,
                title: offer.title,
                storeId: 'epic',
                storeName: 'Epic Games Store',
                giveawayUrl: dealUrl,
                bannerImage,
                worthCents: regularCents,
                freebieType: 'keep_forever',
                platforms: 'PC',
                instructions: 'Claim on Epic Games Store during promotional period to keep forever.',
                description: offer.description ?? `${offer.title} is currently 100% free on Epic Games Store.`,
                claimType: 'store_entitlement',
                startsAt: new Date(),
                endsAt: expiresAt && !Number.isNaN(expiresAt.getTime()) ? expiresAt : null,
                isActive: true,
            });
        }

        ingestedCount++;
        if (isAllTimeLow) atlCount++;
    }

    return { ingestedCount, atlCount };
}
