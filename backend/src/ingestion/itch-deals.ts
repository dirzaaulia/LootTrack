import type { CatalogStore } from '../catalog-contracts.ts';

const ITCH_BASE_URL = 'https://itch.io';
const USER_AGENT = 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko)';

function parsePriceToCents(priceStr?: string | null): number {
    if (!priceStr) return 0;
    const lower = priceStr.toLowerCase().trim();
    if (lower === 'free' || lower === '$0' || lower === '0') return 0;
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

export async function ingestItchDeals(
    store: CatalogStore,
    signal?: AbortSignal,
): Promise<{ ingestedCount: number; atlCount: number }> {
    let ingestedCount = 0;
    let atlCount = 0;

    const endpoints: Array<{ url: string; expectsJson: boolean }> = [
        // High priority: 100% off freebies (HTML page; format=json returns HTML on itch.io)
        { url: `${ITCH_BASE_URL}/games/on-sale/100-percent-off`, expectsJson: false },
        // Top curated sales pages 1 to 4
        { url: `${ITCH_BASE_URL}/games/on-sale?format=json&page=1`, expectsJson: true },
        { url: `${ITCH_BASE_URL}/games/on-sale?format=json&page=2`, expectsJson: true },
        { url: `${ITCH_BASE_URL}/games/on-sale?format=json&page=3`, expectsJson: true },
        { url: `${ITCH_BASE_URL}/games/on-sale?format=json&page=4`, expectsJson: true },
    ];

    for (const { url, expectsJson } of endpoints) {
        if (signal?.aborted) break;

        try {
            const res = await fetch(url, {
                headers: expectsJson
                    ? {
                        'User-Agent': USER_AGENT,
                        Accept: 'application/json, text/javascript, */*; q=0.01',
                        'X-Requested-With': 'XMLHttpRequest',
                    }
                    : {
                        'User-Agent': USER_AGENT,
                        Accept: 'text/html,application/xhtml+xml',
                    },
                signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15_000)]) : AbortSignal.timeout(15_000),
            });

            if (!res.ok) {
                console.warn(`[Itch Ingestion] HTTP ${res.status} from ${url}`);
                await sleep(500);
                continue;
            }

            const contentType = res.headers.get('content-type') || '';
            let html = '';
            if (contentType.includes('application/json')) {
                const data = (await res.json()) as { content?: string; page?: number };
                html = data.content || '';
            } else if (!expectsJson && contentType.includes('text/html')) {
                html = await res.text();
            } else {
                console.warn(`[Itch Ingestion] Unexpected response (${contentType}) from ${url}`);
                await sleep(500);
                continue;
            }
            const cells = html.split('<div dir="auto" class="game_cell');

            for (let i = 1; i < cells.length; i++) {
                const cell = cells[i];
                const idMatch = cell.match(/data-game_id="(\d+)"/);
                const titleMatch = cell.match(/class="title[^>]*>([^<]+)<\/a>/);
                const urlMatch = cell.match(/href="([^"]+)"[^>]*data-action="game_grid"/);
                const imgMatch = cell.match(/data-lazy_src="([^"]+)"/) || cell.match(/src="([^"]+)"/);
                const saleMatch = cell.match(/class="price_value">([^<]+)<\/div>/);
                const origMatch = cell.match(/class="original_value">([^<]+)<\/span>/);
                const discMatch = cell.match(/class="sale_tag">([^<]+)<\/div>/);
                const authorMatch = cell.match(/class="game_author"[^>]*><a[^>]*>([^<]+)<\/a>/);
                const genreMatch = cell.match(/class="game_genre">([^<]+)<\/div>/);
                const descMatch = cell.match(/class="game_text"[^>]*title="([^"]+)"/);

                if (!idMatch?.[1] || !titleMatch?.[1]) continue;

                const itchId = idMatch[1];
                const title = titleMatch[1].trim();
                const dealUrl = urlMatch?.[1] || `${ITCH_BASE_URL}/t/${itchId}`;
                const bannerImage = imgMatch?.[1] || null;
                const author = authorMatch?.[1]?.trim() || null;
                const genre = genreMatch?.[1]?.trim();
                const description = descMatch?.[1]?.trim() || null;

                const saleCents = parsePriceToCents(saleMatch?.[1]);
                let regularCents = parsePriceToCents(origMatch?.[1]);
                const discountPercent = parseDiscount(discMatch?.[1]);

                // Calculate regular price if missing but discount percent is given
                if (regularCents <= 0 && discountPercent > 0 && discountPercent < 100 && saleCents > 0) {
                    regularCents = Math.round(saleCents / (1 - discountPercent / 100));
                } else if (regularCents <= 0 && (discountPercent === 100 || saleCents === 0)) {
                    regularCents = 999; // Default nominal worth $9.99 for 100% free claimable promos
                } else if (regularCents <= 0) {
                    regularCents = saleCents;
                }

                const gameId = await store.upsertGame({
                    title,
                    cleanTitle: title,
                    bannerImage,
                    headerImage: bannerImage,
                    genres: genre ? [genre] : [],
                    developer: author,
                    publisher: author,
                    steamDeckStatus: 'playable', // DRM-free PC games run seamlessly on Steam Deck
                });

                // Freebie registration for 100% off deals
                if (discountPercent === 100 || saleCents === 0) {
                    await store.upsertFreebie({
                        gameId,
                        title,
                        storeId: 'itch',
                        storeName: 'itch.io',
                        giveawayUrl: dealUrl,
                        bannerImage,
                        worthCents: regularCents,
                        freebieType: 'keep_forever',
                        platforms: 'PC, Mac, Linux',
                        instructions: 'Download directly or claim to your itch.io library DRM-free.',
                        description,
                        claimType: 'direct_download',
                        startsAt: new Date(),
                        endsAt: null,
                        isActive: true,
                    });
                }

                const isAtl = await store.recordPriceObservation(gameId, 'itch', saleCents);
                if (isAtl) atlCount++;

                const effectiveDiscount = regularCents > 0
                    ? Math.max(discountPercent, Math.round(((regularCents - saleCents) / regularCents) * 100))
                    : 0;

                const discountScore = Math.min(effectiveDiscount * 0.5, 50);
                const atlBonus = isAtl ? 25 : 0;
                const dealScore = Number((discountScore + atlBonus + 25).toFixed(2));

                await store.upsertDeal({
                    gameId,
                    storeId: 'itch',
                    storeName: 'itch.io',
                    dealId: `itch_${itchId}`,
                    regularCents,
                    saleCents,
                    discountPercent: effectiveDiscount,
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
                    drmNotice: 'DRM-Free',
                    platforms: 'PC, Mac, Linux',
                });

                ingestedCount++;
            }

            // Pacing delay between pages
            await sleep(500);
        } catch (err) {
            console.warn(`[Itch Ingestion] Error processing ${url}:`, err);
        }
    }

    return { ingestedCount, atlCount };
}
