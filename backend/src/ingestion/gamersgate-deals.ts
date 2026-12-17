import type { CatalogStore } from '../catalog-contracts.ts';

const GAMERSGATE_BASE_URL = 'https://www.gamersgate.com';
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

function sleep(ms: number): Promise<void> {
    return new Promise((resolve) => setTimeout(resolve, ms));
}

export async function ingestGamersGateDeals(
    store: CatalogStore,
    signal?: AbortSignal,
): Promise<{ ingestedCount: number; atlCount: number }> {
    let ingestedCount = 0;
    let atlCount = 0;

    // Fetch up to 3 pages (~90 deals)
    const maxPages = 3;

    for (let page = 1; page <= maxPages; page++) {
        if (signal?.aborted) break;

        const pageUrl = `${GAMERSGATE_BASE_URL}/games/?query=&state=available&discount=1&page=${page}`;
        try {
            const response = await fetch(pageUrl, {
                headers: {
                    'User-Agent': USER_AGENT,
                    Accept: 'text/html,application/xhtml+xml,application/xml;q=0.9',
                    'Accept-Language': 'en-US,en;q=0.9',
                    Cookie: 'currency=USD; gg_currency=USD',
                },
                signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15_000)]) : AbortSignal.timeout(15_000),
            });

            if (!response.ok) {
                console.warn(`[GamersGate Ingestion] HTTP ${response.status} on page ${page}`);
                break;
            }

            const html = await response.text();
            const items = html.split('product--item"');
            if (items.length <= 1) break;

            for (let i = 1; i < items.length; i++) {
                const item = items[i];
                const idMatch = item.match(/data-id="([^"]+)"/);
                const nameMatch = item.match(/data-name="([^"]+)"/);
                const vendorMatch = item.match(/data-vendor_name="([^"]+)"/);
                const priceMatch = item.match(/data-price="([^"]+)"/);
                const urlMatch = item.match(/data-url="([^"]+)"/);
                const imgMatch = item.match(/src="(https:\/\/sttc\.gamersgate\.com\/images\/product\/[^"]+)"/);
                const discMatch = item.match(/class="[^"]*discount[^"]*"[^>]*>([\s\S]*?)<\/span>/) || item.match(/-(\d+)%/);
                const origMatch = item.match(/class="[^"]*price-old[^"]*"[^>]*>([\s\S]*?)<\/span>/) || item.match(/class="[^"]*original[^"]*"[^>]*>([\s\S]*?)<\/span>/);

                if (!idMatch?.[1] || !nameMatch?.[1]) continue;

                const ggId = idMatch[1];
                const title = nameMatch[1].trim();
                const publisher = vendorMatch?.[1]?.replace(/\(PP\)/g, '').trim() || null;
                const dealUrl = urlMatch?.[1] ? `${GAMERSGATE_BASE_URL}${urlMatch[1]}` : `${GAMERSGATE_BASE_URL}/product/${ggId}/`;
                const bannerImage = imgMatch?.[1] || null;

                const saleCents = parsePriceToCents(priceMatch?.[1]);
                let regularCents = parsePriceToCents(origMatch?.[1]);
                let discountPercent = parseDiscount(discMatch?.[0] || discMatch?.[1]);

                if (regularCents <= 0 && discountPercent > 0 && discountPercent < 100 && saleCents > 0) {
                    regularCents = Math.round(saleCents / (1 - discountPercent / 100));
                } else if (regularCents <= 0) {
                    regularCents = saleCents;
                }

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
                    publisher,
                    developer: publisher,
                    steamDeckStatus: 'playable',
                });

                // 100% freebie detection
                if (discountPercent === 100 || saleCents === 0) {
                    await store.upsertFreebie({
                        gameId,
                        title,
                        storeId: 'gamersgate',
                        storeName: 'GamersGate',
                        giveawayUrl: dealUrl,
                        bannerImage,
                        worthCents: regularCents,
                        freebieType: 'keep_forever',
                        platforms: 'PC',
                        instructions: 'Claim on GamersGate to receive your key.',
                        description: title,
                        claimType: 'code_redemption',
                        startsAt: new Date(),
                        endsAt: null,
                        isActive: true,
                    });
                }

                const isAtl = await store.recordPriceObservation(gameId, 'gamersgate', saleCents);
                if (isAtl) atlCount++;

                const discountScore = Math.min(discountPercent * 0.5, 50);
                const atlBonus = isAtl ? 25 : 0;
                const dealScore = Number((discountScore + atlBonus + 25).toFixed(2));

                await store.upsertDeal({
                    gameId,
                    storeId: 'gamersgate',
                    storeName: 'GamersGate',
                    dealId: `gg_${ggId}`,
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
                    drmNotice: 'Steam Key',
                    platforms: 'PC',
                });

                ingestedCount++;
            }

            await sleep(500);
        } catch (err) {
            console.warn(`[GamersGate Ingestion] Error on page ${page}:`, err);
        }
    }

    return { ingestedCount, atlCount };
}
