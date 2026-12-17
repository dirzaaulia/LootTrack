import type { CatalogStore } from '../catalog-contracts.ts';

const STEAM_SEARCH_URL = 'https://store.steampowered.com/search/results/?query=&specials=1&infinite=1&cc=us&l=english';

export async function ingestSteamSpecials(
    store: CatalogStore,
    signal?: AbortSignal,
): Promise<{ ingestedCount: number; atlCount: number }> {
    let ingestedCount = 0;
    let atlCount = 0;

    // Fetch up to 10 pages of 50 items (~500 active deals)
    const pageSize = 50;
    const maxPages = 10;

    const rowRegex = /<a href="https:\/\/store\.steampowered\.com\/app\/(\d+)\/([^"]*?)\/.*?".*?data-ds-appid="(\d+)".*?<span class="title">(.*?)<\/span>.*?data-price-final="(\d+)".*?data-discount="(\d+)".*?<\/a>/gs;

    for (let page = 0; page < maxPages; page++) {
        if (signal?.aborted) break;

        const start = page * pageSize;
        const pageUrl = `${STEAM_SEARCH_URL}&start=${start}&count=${pageSize}`;

        const response = await fetch(pageUrl, {
            headers: {
                'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) LootTrack-Ingestion/1.0',
                Accept: 'application/json',
            },
            signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15_000)]) : AbortSignal.timeout(15_000),
        });

        if (!response.ok) {
            throw new Error(`Steam search specials API responded with ${response.status} at offset ${start}`);
        }

        const data = (await response.json()) as { results_html?: string };
        const html = data.results_html || '';
        if (!html.includes('data-ds-appid')) break;

        let match: RegExpExecArray | null;
        rowRegex.lastIndex = 0;

        while ((match = rowRegex.exec(html)) !== null) {
            const [, appIdStr, , , rawTitle, priceFinalStr, discountStr] = match;
            const appId = Number.parseInt(appIdStr, 10);
            const saleCents = Number.parseInt(priceFinalStr, 10);
            const discountPercent = Number.parseInt(discountStr, 10);
            const title = rawTitle.replace(/&amp;/g, '&').replace(/&#39;/g, "'").replace(/&quot;/g, '"').trim();

            if (!title || Number.isNaN(appId) || Number.isNaN(saleCents)) continue;

            const regularCents = discountPercent > 0 && discountPercent < 100
                ? Math.round(saleCents / (1 - discountPercent / 100))
                : saleCents;

            if (discountPercent < 5 && saleCents > 0) continue;

            const headerImage = `https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/${appId}/header.jpg`;
            const bannerImage = `https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/${appId}/capsule_616x353.jpg`;
            const dealUrl = `https://store.steampowered.com/app/${appId}`;

            const gameId = await store.upsertGame({
                title,
                cleanTitle: title,
                steamAppId: appId,
                bannerImage,
                headerImage,
                steamDeckStatus: 'playable',
            });

            // 100% off detection -> upsert into freebies
            if (discountPercent === 100 || saleCents === 0) {
                await store.upsertFreebie({
                    gameId,
                    title,
                    storeId: 'steam',
                    storeName: 'Steam',
                    giveawayUrl: dealUrl,
                    bannerImage,
                    worthCents: regularCents,
                    freebieType: 'keep_forever',
                    platforms: 'PC, Steam Deck',
                    instructions: 'Add to account on Steam during promotional period to keep permanently in your library.',
                    description: title,
                    claimType: 'store_entitlement',
                    startsAt: new Date(),
                    endsAt: null,
                    isActive: true,
                });
            }

            const isAtl = await store.recordPriceObservation(gameId, '1', saleCents);
            if (isAtl) atlCount++;

            const discountScore = Math.min(discountPercent * 0.5, 50);
            const atlBonus = isAtl ? 25 : 0;
            const dealScore = Number((discountScore + atlBonus + 25).toFixed(2));

            await store.upsertDeal({
                gameId,
                storeId: '1',
                storeName: 'Steam',
                dealId: `steam_${appId}`,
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
                drmNotice: 'Steam',
                platforms: 'PC, Steam Deck',
            });

            ingestedCount++;
        }
    }

    return { ingestedCount, atlCount };
}
