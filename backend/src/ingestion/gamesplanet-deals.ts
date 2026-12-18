import type { CatalogStore } from '../catalog-contracts.ts';

const GAMESPLANET_FEED_URL = 'https://us.gamesplanet.com/api/v1/products/feed.xml';
const USER_AGENT = 'LootTrack-Ingestion/1.0 (+https://lt.dirzaaulia.com)';

function decodeXmlEntities(value: string): string {
    return value
        .replace(/<!\[CDATA\[([\s\S]*?)\]\]>/g, '$1')
        .replace(/&amp;/g, '&')
        .replace(/&lt;/g, '<')
        .replace(/&gt;/g, '>')
        .replace(/&quot;/g, '"')
        .replace(/&#39;/g, "'")
        .trim();
}

function extractTag(block: string, tag: string): string | null {
    const startTag = `<${tag}>`;
    const endTag = `</${tag}>`;
    const start = block.indexOf(startTag);
    if (start === -1) return null;
    const end = block.indexOf(endTag, start + startTag.length);
    if (end === -1) return null;
    const raw = block.slice(start + startTag.length, end);
    const decoded = decodeXmlEntities(raw);
    return decoded.length > 0 ? decoded : null;
}

function parseSteamAppId(steamTag: string | null): number | null {
    if (!steamTag) return null;
    const match = steamTag.match(/(\d+)/);
    if (!match) return null;
    const parsed = Number.parseInt(match[1], 10);
    return Number.isFinite(parsed) && parsed > 0 ? parsed : null;
}

function parsePlatforms(block: string): string {
    const platBlock = extractTag(block, 'platforms');
    if (!platBlock) return 'PC';
    const list: string[] = [];
    if (platBlock.includes('<pc>true</pc>')) list.push('PC');
    if (platBlock.includes('<mac>true</mac>')) list.push('Mac');
    if (platBlock.includes('<linux>true</linux>')) list.push('Linux');
    return list.length > 0 ? list.join(', ') : 'PC';
}

export async function ingestGamesplanetDeals(
    store: CatalogStore,
    signal?: AbortSignal,
): Promise<{ ingestedCount: number; atlCount: number }> {
    const response = await fetch(GAMESPLANET_FEED_URL, {
        headers: {
            'User-Agent': USER_AGENT,
            Accept: 'application/xml, text/xml',
        },
        signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(30_000)]) : AbortSignal.timeout(30_000),
    });

    if (!response.ok) {
        throw new Error(`Gamesplanet feed returned HTTP ${response.status}`);
    }

    const xml = await response.text();
    let ingestedCount = 0;
    let atlCount = 0;
    let cursor = 0;

    while (!signal?.aborted) {
        const startIdx = xml.indexOf('<product>', cursor);
        if (startIdx === -1) break;
        const endIdx = xml.indexOf('</product>', startIdx);
        if (endIdx === -1) break;
        cursor = endIdx + '</product>'.length;

        const block = xml.slice(startIdx, endIdx);
        const uid = extractTag(block, 'uid');
        const name = extractTag(block, 'name');
        const priceStr = extractTag(block, 'price');
        const baseStr = extractTag(block, 'price_base');
        const link = extractTag(block, 'link');
        if (!uid || !name || !priceStr || !baseStr || !link) continue;

        const saleDollars = Number.parseFloat(priceStr);
        const regularDollars = Number.parseFloat(baseStr);
        if (!Number.isFinite(saleDollars) || !Number.isFinite(regularDollars)) continue;

        const saleCents = Math.round(saleDollars * 100);
        const regularCents = Math.round(regularDollars * 100);
        if (regularCents <= 0 || saleCents < 0 || saleCents >= regularCents) continue;

        const discountPercent = Math.min(
            Math.max(Math.round(((regularCents - saleCents) / regularCents) * 100), 0),
            100,
        );
        if (discountPercent < 5 && saleCents > 0) continue;

        const steamAppId = parseSteamAppId(extractTag(block, 'steam_id'));
        const steamBanner = steamAppId
            ? `https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/${steamAppId}/header.jpg`
            : null;
        const bannerImage = steamBanner ?? extractTag(block, 'teaser620') ?? extractTag(block, 'packshot');
        const publisher = extractTag(block, 'publisher');
        const category = extractTag(block, 'category');
        const delivery = extractTag(block, 'delivery_type');
        const platforms = parsePlatforms(block);

        const gameId = await store.upsertGame({
            title: name,
            cleanTitle: name,
            steamAppId,
            bannerImage,
            headerImage: bannerImage,
            genres: category ? [category] : [],
            publisher,
            steamDeckStatus: platforms.includes('Linux') ? 'playable' : 'unknown',
        });

        const isAtl = await store.recordPriceObservation(gameId, 'gamesplanet', saleCents);
        if (isAtl) atlCount++;

        const discountScore = Math.min(discountPercent * 0.5, 50);
        const atlBonus = isAtl ? 25 : 0;
        const dealScore = Number((discountScore + atlBonus + 25).toFixed(2));

        await store.upsertDeal({
            gameId,
            storeId: 'gamesplanet',
            storeName: 'Gamesplanet',
            dealId: `gp_${uid}`,
            regularCents,
            saleCents,
            discountPercent,
            dealScore,
            dealUrl: link,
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
            drmNotice: delivery ? `${delivery.toUpperCase()} Key` : 'Official Key',
            platforms,
        });

        ingestedCount++;
    }

    return { ingestedCount, atlCount };
}
