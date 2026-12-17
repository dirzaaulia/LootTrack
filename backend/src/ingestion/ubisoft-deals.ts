import type { CatalogStore } from '../catalog-contracts.ts';

const UBISOFT_DEALS_URL = 'https://store.ubisoft.com/us/deals/?sz=100';
const USER_AGENT =
    'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36';

function parsePriceToCents(priceStr?: string | null): number {
    if (!priceStr) return 0;
    const cleaned = priceStr.replace(/[^0-9.,]/g, '').replace(',', '.');
    const parsed = Number.parseFloat(cleaned);
    return Number.isFinite(parsed) ? Math.round(parsed * 100) : 0;
}

function parseDiscount(discountStr?: string | null): number {
    if (!discountStr) return 0;
    const match = discountStr.match(/(\d+)%/);
    return match ? Number.parseInt(match[1], 10) : 0;
}

export async function ingestUbisoftDeals(
    store: CatalogStore,
    signal?: AbortSignal,
): Promise<{ ingestedCount: number; atlCount: number }> {
    let ingestedCount = 0;
    let atlCount = 0;

    const response = await fetch(UBISOFT_DEALS_URL, {
        headers: {
            'User-Agent': USER_AGENT,
            Accept: 'text/html,application/xhtml+xml,application/xml;q=0.9',
            'Accept-Language': 'en-US,en;q=0.9',
        },
        signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(20_000)]) : AbortSignal.timeout(20_000),
    });

    if (!response.ok) {
        throw new Error(`Ubisoft Store responded with HTTP ${response.status}`);
    }

    const html = await response.text();
    const tiles = html.split('class="product-tile card');

    for (let i = 1; i < tiles.length; i++) {
        if (signal?.aborted) break;

        const tile = tiles[i];
        const idMatch = tile.match(/data-itemid="([^"]+)"/);
        const titleMatch = tile.match(/title="Go to product:\s*([^"]+)"/);
        const linkMatch = tile.match(/class="thumb-link"[^>]*href="([^"]+)"/);
        const imgMatch = tile.match(/data-src="([^"]+)"/) || tile.match(/src="([^"]+)"/);
        const saleMatch = tile.match(/class="[^"]*price-sales[^"]*"[^>]*>([\s\S]*?)<\/span>/) || tile.match(/class="[^"]*sales[^"]*"[^>]*>([\s\S]*?)<\/span>/);
        const origMatch = tile.match(/class="[^"]*price-standard[^"]*"[^>]*>([\s\S]*?)<\/span>/) || tile.match(/class="[^"]*standard[^"]*"[^>]*>([\s\S]*?)<\/span>/);
        const discMatch = tile.match(/class="[^"]*deal-percentage[^"]*"[^>]*>([\s\S]*?)<\/div>/) || tile.match(/class="[^"]*discount[^"]*"[^>]*>([\s\S]*?)<\/span>/);

        if (!idMatch?.[1] || !titleMatch?.[1]) continue;

        const ubiId = idMatch[1];
        const title = titleMatch[1].replace(/&ndash;/g, '-').replace(/&amp;/g, '&').trim();
        const dealUrl = linkMatch?.[1] ? `https://store.ubisoft.com${linkMatch[1]}` : `https://store.ubisoft.com/us/deals/`;
        const bannerImage = imgMatch?.[1]?.replace(/&amp;/g, '&') || null;

        const saleCents = parsePriceToCents(saleMatch?.[1]);
        const regularCents = parsePriceToCents(origMatch?.[1]) || saleCents;
        let discountPercent = parseDiscount(discMatch?.[1]);

        if (regularCents <= 0 || saleCents < 0) continue;

        if (discountPercent === 0 && regularCents > saleCents) {
            discountPercent = Math.round(((regularCents - saleCents) / regularCents) * 100);
        }

        if (discountPercent < 5 && saleCents > 0) continue;

        const gameId = await store.upsertGame({
            title,
            cleanTitle: title,
            bannerImage,
            headerImage: bannerImage,
            publisher: 'Ubisoft',
            developer: 'Ubisoft',
            genres: ['Action', 'Adventure'],
            steamDeckStatus: 'unknown',
        });

        // 100% freebie detection
        if (discountPercent === 100 || saleCents === 0) {
            await store.upsertFreebie({
                gameId,
                title,
                storeId: 'ubisoft',
                storeName: 'Ubisoft Store',
                giveawayUrl: dealUrl,
                bannerImage,
                worthCents: regularCents,
                freebieType: 'keep_forever',
                platforms: 'PC',
                instructions: 'Claim on Ubisoft Store to link to your Ubisoft Connect account.',
                description: title,
                claimType: 'store_entitlement',
                startsAt: new Date(),
                endsAt: null,
                isActive: true,
            });
        }

        const isAtl = await store.recordPriceObservation(gameId, 'ubisoft', saleCents);
        if (isAtl) atlCount++;

        const discountScore = Math.min(discountPercent * 0.5, 50);
        const atlBonus = isAtl ? 25 : 0;
        const dealScore = Number((discountScore + atlBonus + 25).toFixed(2));

        await store.upsertDeal({
            gameId,
            storeId: 'ubisoft',
            storeName: 'Ubisoft Store',
            dealId: `ubi_${ubiId}`,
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
            drmNotice: 'Ubisoft Connect',
            platforms: 'PC',
        });

        ingestedCount++;
    }

    return { ingestedCount, atlCount };
}
