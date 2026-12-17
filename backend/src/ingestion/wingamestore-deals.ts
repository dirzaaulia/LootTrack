import type { CatalogStore } from '../catalog-contracts.ts';

const WGS_RSS_URL = 'https://www.wingamestore.com/feeds/wgs-specials.rss';
const USER_AGENT =
    'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36';

interface WgsParsedDeal {
    productId: string;
    productPath: string;
    title: string;
    saleCents: number;
    regularCents: number;
    discountPercent: number;
}

export async function ingestWinGameStoreDeals(
    store: CatalogStore,
    signal?: AbortSignal,
): Promise<{ ingestedCount: number; atlCount: number }> {
    let ingestedCount = 0;
    let atlCount = 0;

    const res = await fetch(WGS_RSS_URL, {
        headers: {
            'User-Agent': USER_AGENT,
            Accept: 'application/rss+xml, application/xml, text/xml;q=0.9',
        },
        signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(20_000)]) : AbortSignal.timeout(20_000),
    });

    if (!res.ok) {
        throw new Error(`WinGameStore RSS feed returned HTTP ${res.status}`);
    }

    const xml = await res.text();

    // Regex matches: <a href="/product/15319/Creatures-of-Ava/">Creatures of Ava</a> for $4.99! Normally $24.99.
    const regex = /<a href="(\/product\/(\d+)\/[^"/]+\/?)">([^<]+)<\/a>\s*for\s*\$([0-9.]+)!?\s*Normally\s*\$([0-9.]+)/gi;

    const uniqueDeals = new Map<string, WgsParsedDeal>();
    for (const match of xml.matchAll(regex)) {
        const productPath = match[1];
        const productId = match[2];
        const rawTitle = match[3]?.trim();
        const saleDollars = parseFloat(match[4]);
        const regularDollars = parseFloat(match[5]);

        if (!rawTitle || isNaN(saleDollars) || isNaN(regularDollars)) continue;

        const saleCents = Math.round(saleDollars * 100);
        const regularCents = Math.round(regularDollars * 100);
        if (regularCents <= 0 || saleCents < 0) continue;

        const discountPercent = Math.min(
            Math.max(Math.round(((regularCents - saleCents) / regularCents) * 100), 0),
            100,
        );

        if (discountPercent < 5 && saleCents > 0) continue;

        if (!uniqueDeals.has(productId)) {
            uniqueDeals.set(productId, {
                productId,
                productPath,
                title: rawTitle,
                saleCents,
                regularCents,
                discountPercent,
            });
        }
    }

    for (const deal of uniqueDeals.values()) {
        if (signal?.aborted) break;

        const dealUrl = `https://www.wingamestore.com${deal.productPath}`;

        const gameId = await store.upsertGame({
            title: deal.title,
            cleanTitle: deal.title,
            steamDeckStatus: 'playable',
        });

        // 100% off detection -> freebie
        if (deal.discountPercent === 100 || deal.saleCents === 0) {
            await store.upsertFreebie({
                gameId,
                title: deal.title,
                storeId: 'wingamestore',
                storeName: 'WinGameStore',
                giveawayUrl: dealUrl,
                bannerImage: null,
                worthCents: deal.regularCents,
                freebieType: 'keep_forever',
                platforms: 'PC, Mac',
                instructions: 'Claim on WinGameStore to receive your game code.',
                description: deal.title,
                claimType: 'code_redemption',
                startsAt: new Date(),
                endsAt: null,
                isActive: true,
            });
        }

        const isAllTimeLow = deal.discountPercent >= 80;
        await store.upsertDeal({
            gameId,
            storeId: 'wingamestore',
            storeName: 'WinGameStore',
            dealId: `wgs-${deal.productId}`,
            regularCents: deal.regularCents,
            saleCents: deal.saleCents,
            discountPercent: deal.discountPercent,
            dealScore: deal.discountPercent,
            dealUrl,
            isAllTimeLow,
            isCheaperThanSteam: false,
            steamSavingsCents: 0,
            drmNotice: 'Steam Key',
            platforms: 'PC, Mac',
        });

        ingestedCount++;
        if (isAllTimeLow) {
            atlCount++;
        }
    }

    return { ingestedCount, atlCount };
}
