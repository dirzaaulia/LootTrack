import type { CatalogStore } from '../catalog-contracts.ts';

interface IndieGalaStoreItem {
    id?: string;
    gameId?: string;
    id_key_name?: string;
    title?: string;
    developer?: string;
    forcedPublisherName?: string;
    publisher?: string | number;
    priceUSD?: number;
    finalprice_USD?: number;
    discountUSD?: number;
    priceEUR?: number;
    finalprice_EUR?: number;
    priceGBP?: number;
    finalprice_GBP?: number;
    href?: string;
    img?: string;
    is_steam?: boolean;
    is_drmfree?: boolean;
    is_epic?: boolean;
    is_uplay?: boolean;
    is_win?: boolean;
    is_mac?: boolean;
    is_linux?: boolean;
    categories?: string;
    discount_end?: string;
}

interface IndieGalaStoreResponse {
    content?: {
        main_menu_store?: {
            categories_list?: Array<{
                info?: { name?: string; alt?: string };
                list?: IndieGalaStoreItem[];
            }>;
        };
    };
}

interface IndieGalaShowcaseResponse {
    status?: string;
    html?: string;
}

const INDIEGALA_STORE_URL = 'https://www.indiegala.com/ajax/main-menu/store';
const INDIEGALA_SHOWCASE_URL = 'https://www.indiegala.com/showcase/ajax?order=all&sort=release-date&page=';
const USER_AGENT =
    'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36';

export async function ingestIndieGalaDeals(
    store: CatalogStore,
    signal?: AbortSignal,
): Promise<{ ingestedCount: number; atlCount: number }> {
    let ingestedCount = 0;
    let atlCount = 0;

    // 1. Fetch Store Deals
    try {
        const storeRes = await fetch(INDIEGALA_STORE_URL, {
            headers: {
                'User-Agent': USER_AGENT,
                Accept: 'application/json, text/plain, */*',
            },
            signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(20_000)]) : AbortSignal.timeout(20_000),
        });

        if (storeRes.ok) {
            const data = (await storeRes.json()) as IndieGalaStoreResponse;
            const categories = data.content?.main_menu_store?.categories_list ?? [];

            const processedKeys = new Set<string>();

            for (const cat of categories) {
                if (signal?.aborted) break;
                const items = cat.list ?? [];

                for (const item of items) {
                    if (!item.title || item.priceUSD === undefined || item.finalprice_USD === undefined) continue;

                    const itemKey = item.id_key_name || item.id || item.gameId || item.title;
                    if (processedKeys.has(itemKey)) continue;
                    processedKeys.add(itemKey);

                    const regularCents = Math.round(item.priceUSD * 100);
                    const saleCents = Math.round(item.finalprice_USD * 100);
                    if (regularCents <= 0 || saleCents < 0) continue;

                    const discountPercent = item.discountUSD
                        ? Math.round(item.discountUSD)
                        : Math.min(Math.max(Math.round(((regularCents - saleCents) / regularCents) * 100), 0), 100);

                    if (discountPercent < 5 && saleCents > 0) continue;

                    const dealUrl = item.href
                        ? (item.href.startsWith('http') ? item.href : `https://www.indiegala.com${item.href}`)
                        : 'https://www.indiegala.com/store';

                    const bannerImage = item.img ?? null;

                    const drmNotice = item.is_steam
                        ? 'Steam'
                        : item.is_drmfree
                        ? 'DRM-Free'
                        : item.is_epic
                        ? 'Epic Games'
                        : item.is_uplay
                        ? 'Ubisoft Connect'
                        : 'Steam';

                    const platformList: string[] = [];
                    if (item.is_win) platformList.push('PC');
                    if (item.is_mac) platformList.push('Mac');
                    if (item.is_linux) platformList.push('Linux');
                    const platforms = platformList.length > 0 ? platformList.join(', ') : 'PC';

                    let parsedGenres: string[] = [];
                    if (item.categories) {
                        try {
                            const cleaned = item.categories.replace(/'/g, '"');
                            parsedGenres = JSON.parse(cleaned);
                        } catch {
                            if (cat.info?.name) parsedGenres = [cat.info.name];
                        }
                    } else if (cat.info?.name) {
                        parsedGenres = [cat.info.name];
                    }

                    const publisherName = item.forcedPublisherName
                        ?? (typeof item.publisher === 'string' ? item.publisher : null);

                    const gameId = await store.upsertGame({
                        title: item.title,
                        cleanTitle: item.title,
                        bannerImage,
                        headerImage: bannerImage,
                        genres: parsedGenres,
                        publisher: publisherName,
                        developer: item.developer ?? null,
                        steamDeckStatus: item.is_linux ? 'playable' : 'unknown',
                    });

                    // 100% off detection -> freebie
                    if (discountPercent === 100 || saleCents === 0) {
                        await store.upsertFreebie({
                            gameId,
                            title: item.title,
                            storeId: 'indiegala',
                            storeName: 'IndieGala',
                            giveawayUrl: dealUrl,
                            bannerImage,
                            worthCents: regularCents,
                            freebieType: 'keep_forever',
                            platforms,
                            instructions: 'Add to library on IndieGala to keep forever.',
                            description: item.title,
                            claimType: item.is_drmfree ? 'drm_free_download' : 'code_redemption',
                            startsAt: new Date(),
                            endsAt: item.discount_end ? new Date(item.discount_end) : null,
                            isActive: true,
                        });
                    }

                    const regionalPrices: Record<string, { regularCents: number; saleCents: number }> = {
                        USD: { regularCents, saleCents },
                    };
                    if (item.priceEUR !== undefined && item.finalprice_EUR !== undefined) {
                        regionalPrices.EUR = {
                            regularCents: Math.round(item.priceEUR * 100),
                            saleCents: Math.round(item.finalprice_EUR * 100),
                        };
                    }
                    if (item.priceGBP !== undefined && item.finalprice_GBP !== undefined) {
                        regionalPrices.GBP = {
                            regularCents: Math.round(item.priceGBP * 100),
                            saleCents: Math.round(item.finalprice_GBP * 100),
                        };
                    }

                    const isAllTimeLow = discountPercent >= 80;
                    await store.upsertDeal({
                        gameId,
                        storeId: 'indiegala',
                        storeName: 'IndieGala',
                        dealId: `ig-${itemKey}`,
                        regularCents,
                        saleCents,
                        discountPercent,
                        dealScore: discountPercent,
                        dealUrl,
                        isAllTimeLow,
                        isCheaperThanSteam: false,
                        steamSavingsCents: 0,
                        expiresAt: item.discount_end ? new Date(item.discount_end) : null,
                        regionalPrices,
                        drmNotice,
                        platforms,
                    });

                    ingestedCount++;
                    if (isAllTimeLow) {
                        atlCount++;
                    }
                }
            }
        }
    } catch (err) {
        console.warn('[IndieGala Deals] Failed to ingest store catalog:', err);
    }

    // 2. Fetch IndieGala Showcase Freebies
    try {
        for (let page = 1; page <= 2; page++) {
            if (signal?.aborted) break;

            const showcaseRes = await fetch(`${INDIEGALA_SHOWCASE_URL}${page}`, {
                headers: {
                    'User-Agent': USER_AGENT,
                    Accept: 'application/json',
                },
                signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15_000)]) : AbortSignal.timeout(15_000),
            });

            if (!showcaseRes.ok) break;

            const showcaseData = (await showcaseRes.json()) as IndieGalaShowcaseResponse;
            const html = showcaseData.html || '';

            const itemBlocks = html.split('class="main-list-item-col').slice(1);
            if (itemBlocks.length === 0) break;

            for (const block of itemBlocks) {
                const linkMatch = block.match(/href="(https:\/\/freebies\.indiegala\.com\/[^"]+)"/);
                const titleMatch = block.match(/title="([^"]+)"/) ?? block.match(/<div class="showcase-title">([^<]+)<\/div>/);
                const imgMatch = block.match(/data-img-src="([^"]+)"/);

                if (!linkMatch || !titleMatch) continue;

                const giveawayUrl = linkMatch[1];
                const title = titleMatch[1].trim();
                const bannerImage = imgMatch ? imgMatch[1] : null;

                const gameId = await store.upsertGame({
                    title,
                    cleanTitle: title,
                    bannerImage,
                    headerImage: bannerImage,
                    steamDeckStatus: 'playable',
                });

                await store.upsertFreebie({
                    gameId,
                    title,
                    storeId: 'indiegala',
                    storeName: 'IndieGala',
                    giveawayUrl,
                    bannerImage,
                    worthCents: 999, // Standard IndieGala showcase retail value
                    freebieType: 'keep_forever',
                    platforms: 'PC',
                    instructions: 'Claim on IndieGala Freebies and download DRM-free directly to your library.',
                    description: `${title} - DRM-Free full game on IndieGala Freebies Showcase.`,
                    claimType: 'drm_free_download',
                    startsAt: new Date(),
                    endsAt: null,
                    isActive: true,
                });
            }
        }
    } catch (err) {
        console.warn('[IndieGala Freebies] Failed to ingest showcase freebies:', err);
    }

    return { ingestedCount, atlCount };
}
