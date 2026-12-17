import type { CatalogStore, FreebieRecord } from '../catalog-contracts.ts';

interface EpicPromotionalOffer {
    startDate: string;
    endDate: string;
    discountSetting?: {
        discountType?: string;
        discountPercentage?: number;
    };
}

interface EpicOfferGroup {
    promotionalOffers: EpicPromotionalOffer[];
}

interface EpicElement {
    title: string;
    id: string;
    namespace: string;
    description?: string;
    productSlug?: string | null;
    urlSlug?: string | null;
    catalogNs?: {
        mappings?: Array<{ pageSlug?: string }>;
    };
    keyImages?: Array<{ type: string; url: string }>;
    price?: {
        totalPrice?: {
            discountPrice?: number;
            originalPrice?: number;
            currencyCode?: string;
        };
    };
    promotions?: {
        promotionalOffers?: EpicOfferGroup[];
        upcomingPromotionalOffers?: EpicOfferGroup[];
    } | null;
}

interface EpicApiResponse {
    data?: {
        Catalog?: {
            searchStore?: {
                elements?: EpicElement[];
            };
        };
    };
}

const EPIC_PROMOTIONS_URL =
    'https://store-site-backend-static.ak.epicgames.com/freeGamesPromotions?locale=en-US&country=US&allowCountries=US';

export async function ingestEpicFreebies(
    store: CatalogStore,
    signal?: AbortSignal,
): Promise<{ activeCount: number; upcomingCount: number; newFreebies: FreebieRecord[] }> {
    const response = await fetch(EPIC_PROMOTIONS_URL, {
        headers: {
            'User-Agent': 'LootTrack-Ingestion/1.0 (+https://loottrack.com)',
            Accept: 'application/json',
        },
        signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15_000)]) : AbortSignal.timeout(15_000),
    });

    if (!response.ok) {
        throw new Error(`Epic Games promotions API responded with ${response.status}`);
    }

    const json = (await response.json()) as EpicApiResponse;
    const elements = json.data?.Catalog?.searchStore?.elements ?? [];
    const now = new Date();

    let activeCount = 0;
    let upcomingCount = 0;
    const newFreebies: FreebieRecord[] = [];

    for (const elem of elements) {
        if (!elem.title) continue;

        const activePromos = elem.promotions?.promotionalOffers ?? [];
        const upcomingPromos = elem.promotions?.upcomingPromotionalOffers ?? [];

        let activeOffer: EpicPromotionalOffer | null = null;
        let upcomingOffer: EpicPromotionalOffer | null = null;

        for (const group of activePromos) {
            for (const offer of group.promotionalOffers) {
                const start = new Date(offer.startDate);
                const end = new Date(offer.endDate);
                if (start <= now && now <= end && offer.discountSetting?.discountPercentage === 0) {
                    activeOffer = offer;
                    break;
                }
            }
            if (activeOffer) break;
        }

        if (!activeOffer) {
            for (const group of upcomingPromos) {
                for (const offer of group.promotionalOffers) {
                    const start = new Date(offer.startDate);
                    if (start > now && offer.discountSetting?.discountPercentage === 0) {
                        upcomingOffer = offer;
                        break;
                    }
                }
                if (upcomingOffer) break;
            }
        }

        if (!activeOffer && !upcomingOffer) continue;

        const isCurrentlyActive = activeOffer !== null;
        const targetOffer = activeOffer ?? upcomingOffer!;

        const wideImage =
            elem.keyImages?.find((img) => img.type === 'OfferImageWide')?.url ??
            elem.keyImages?.find((img) => img.type === 'Thumbnail')?.url ??
            null;

        const slug =
            (elem.productSlug && elem.productSlug !== '[]' ? elem.productSlug : null) ??
            elem.urlSlug ??
            elem.catalogNs?.mappings?.[0]?.pageSlug ??
            '';

        const giveawayUrl = slug
            ? `https://store.epicgames.com/p/${slug}`
            : 'https://store.epicgames.com/free-games';

        const worthCents = elem.price?.totalPrice?.originalPrice ?? 0;

        const gameId = await store.upsertGame({
            title: elem.title,
            cleanTitle: elem.title,
            epicSlug: slug || null,
            bannerImage: wideImage,
            headerImage: wideImage,
            steamDeckStatus: 'unknown',
        });

        const freebieRecord = {
            gameId,
            title: elem.title,
            storeId: 'epic',
            storeName: 'Epic Games Store',
            giveawayUrl,
            bannerImage: wideImage,
            worthCents,
            freebieType: 'keep_forever',
            platforms: 'PC',
            instructions: 'Claim on Epic Games Store during promotion window to keep forever.',
            description: elem.description ?? null,
            claimType: 'store_entitlement',
            startsAt: new Date(targetOffer.startDate),
            endsAt: targetOffer.endDate ? new Date(targetOffer.endDate) : null,
            isActive: isCurrentlyActive,
        };

        const { isNew } = await store.upsertFreebie(freebieRecord);

        if (isCurrentlyActive) {
            activeCount++;
            if (isNew) newFreebies.push(freebieRecord);
        } else {
            upcomingCount++;
        }
    }

    return { activeCount, upcomingCount, newFreebies };
}
