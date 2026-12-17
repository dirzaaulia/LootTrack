import type { Pool } from 'pg';
import type {
    CatalogStore,
    DealRecord,
    DealsFilterOptions,
    FreebieRecord,
    GameRecord,
    GuestSubscription,
    IngestionRunRecord,
    PriceHistoryPoint,
    PurgeResult,
    StoreSummary,
} from './catalog-contracts.ts';
import { baseCleanTitle, cleanTitle } from './ingestion/title-normalizer.ts';

export { baseCleanTitle, cleanTitle };

export class PostgresCatalogStore implements CatalogStore {
    private readonly pool: Pool;
    constructor(pool: Pool) {
        this.pool = pool;
    }

    async upsertGame(game: Omit<GameRecord, 'id' | 'createdAt' | 'updatedAt'>): Promise<string> {
        const client = await this.pool.connect();
        try {
            const clean = cleanTitle(game.title);
            const base = baseCleanTitle(game.title);

            // Check if already exists by steamAppId, epicSlug, cleanTitle, or baseCleanTitle
            let existingId: string | null = null;
            if (game.steamAppId) {
                const res = await client.query<{ id: string }>(
                    'SELECT id FROM loottrack_games WHERE steam_app_id = $1 LIMIT 1',
                    [game.steamAppId],
                );
                if (res.rows[0]?.id) existingId = res.rows[0].id;
            }
            if (!existingId && game.epicSlug) {
                const res = await client.query<{ id: string }>(
                    'SELECT id FROM loottrack_games WHERE epic_slug = $1 LIMIT 1',
                    [game.epicSlug],
                );
                if (res.rows[0]?.id) existingId = res.rows[0].id;
            }
            if (!existingId && game.gogId) {
                const res = await client.query<{ id: string }>(
                    'SELECT id FROM loottrack_games WHERE gog_id = $1 LIMIT 1',
                    [game.gogId],
                );
                if (res.rows[0]?.id) existingId = res.rows[0].id;
            }
            if (!existingId) {
                const res = await client.query<{ id: string }>(
                    'SELECT id FROM loottrack_games WHERE clean_title = $1 LIMIT 1',
                    [clean],
                );
                if (res.rows[0]?.id) existingId = res.rows[0].id;
            }
            if (!existingId && base.length >= 4 && base !== clean) {
                const res = await client.query<{ id: string }>(
                    'SELECT id FROM loottrack_games WHERE clean_title = $1 LIMIT 1',
                    [base],
                );
                if (res.rows[0]?.id) existingId = res.rows[0].id;
            }

            const publisher = game.publisher ?? null;
            const developer = game.developer ?? null;
            const genres = game.genres ?? [];
            const metacriticScore = game.metacriticScore ?? null;
            const bannerImage = game.bannerImage ?? null;
            const headerImage = game.headerImage ?? null;

            let gameId: string;

            if (existingId) {
                await client.query(
                    `UPDATE loottrack_games
                     SET title = COALESCE(NULLIF($1, ''), title),
                         header_image = COALESCE($2, header_image),
                         banner_image = COALESCE($3, banner_image),
                         steam_app_id = COALESCE($4, steam_app_id),
                         epic_slug = COALESCE($5, epic_slug),
                         genres = CASE WHEN $6::text[] IS NOT NULL AND array_length($6::text[], 1) > 0 THEN $6::text[] ELSE genres END,
                         publisher = COALESCE($7, publisher),
                         developer = COALESCE($8, developer),
                         metacritic_score = COALESCE($9, metacritic_score),
                         gog_id = COALESCE($10, gog_id),
                         updated_at = now()
                     WHERE id = $11`,
                    [
                        game.title, headerImage, bannerImage, game.steamAppId, game.epicSlug,
                        genres, publisher, developer, metacriticScore, game.gogId ?? null,
                        existingId,
                    ],
                );
                gameId = existingId;
            } else {
                const insertRes = await client.query<{ id: string }>(
                    `INSERT INTO loottrack_games (
                        title, clean_title, steam_app_id, epic_slug, gog_id,
                        header_image, banner_image, release_date, steam_deck_status,
                        genres, publisher, developer, metacritic_score
                    ) VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11, $12, $13)
                    ON CONFLICT (gog_id) DO UPDATE SET
                        title = EXCLUDED.title,
                        updated_at = now()
                    RETURNING id`,
                    [
                        game.title,
                        clean,
                        game.steamAppId ?? null,
                        game.epicSlug ?? null,
                        game.gogId ?? null,
                        headerImage,
                        bannerImage,
                        game.releaseDate ?? null,
                        game.steamDeckStatus || 'unknown',
                        genres,
                        publisher,
                        developer,
                        metacriticScore,
                    ],
                );
                gameId = insertRes.rows[0].id;
            }


            return gameId;
        } finally {
            client.release();
        }
    }

    async upsertDeal(deal: DealRecord): Promise<void> {
        await this.pool.query(
            `INSERT INTO loottrack_deals (
                game_id, store_id, store_name, deal_id,
                regular_cents, sale_cents, discount_percent, deal_score,
                deal_url, voucher_code, steam_rating_percent, steam_rating_text,
                is_all_time_low, is_cheaper_than_steam, steam_savings_cents,
                expires_at, regional_prices, drm_notice, platforms, last_checked_at
            ) VALUES (
                $1, $2, $3, $4,
                $5, $6, $7, $8,
                $9, $10, $11, $12,
                $13, $14, $15,
                $16, $17, $18, $19, now()
            )
            ON CONFLICT (store_id, deal_id) DO UPDATE SET
                sale_cents = EXCLUDED.sale_cents,
                regular_cents = EXCLUDED.regular_cents,
                discount_percent = EXCLUDED.discount_percent,
                deal_score = EXCLUDED.deal_score,
                deal_url = EXCLUDED.deal_url,
                voucher_code = EXCLUDED.voucher_code,
                steam_rating_percent = EXCLUDED.steam_rating_percent,
                steam_rating_text = EXCLUDED.steam_rating_text,
                is_all_time_low = EXCLUDED.is_all_time_low,
                is_cheaper_than_steam = EXCLUDED.is_cheaper_than_steam,
                steam_savings_cents = EXCLUDED.steam_savings_cents,
                expires_at = EXCLUDED.expires_at,
                regional_prices = EXCLUDED.regional_prices,
                drm_notice = COALESCE(EXCLUDED.drm_notice, loottrack_deals.drm_notice),
                platforms = COALESCE(EXCLUDED.platforms, loottrack_deals.platforms),
                last_checked_at = now()`,
            [
                deal.gameId, deal.storeId, deal.storeName, deal.dealId,
                deal.regularCents, deal.saleCents, deal.discountPercent, deal.dealScore,
                deal.dealUrl, deal.voucherCode ?? null, deal.steamRatingPercent ?? null, deal.steamRatingText ?? null,
                deal.isAllTimeLow, deal.isCheaperThanSteam, deal.steamSavingsCents,
                deal.expiresAt ?? null,
                JSON.stringify(deal.regionalPrices ?? {}),
                deal.drmNotice ?? null,
                deal.platforms ?? null,
            ],
        );
    }

    async upsertFreebie(freebie: FreebieRecord): Promise<{ isNew: boolean }> {
        const res = await this.pool.query<{ is_new: boolean }>(
            `INSERT INTO loottrack_freebies (
                game_id, title, store_id, store_name, giveaway_url,
                banner_image, worth_cents, freebie_type, platforms,
                instructions, starts_at, ends_at, is_active,
                description, claim_type, updated_at
            ) VALUES (
                $1, $2, $3, $4, $5,
                $6, $7, $8, $9,
                $10, $11, $12, $13,
                $14, $15, now()
            )
            ON CONFLICT (store_id, giveaway_url) DO UPDATE SET
                title = EXCLUDED.title,
                banner_image = COALESCE(EXCLUDED.banner_image, loottrack_freebies.banner_image),
                worth_cents = EXCLUDED.worth_cents,
                starts_at = EXCLUDED.starts_at,
                ends_at = EXCLUDED.ends_at,
                is_active = EXCLUDED.is_active,
                description = COALESCE(EXCLUDED.description, loottrack_freebies.description),
                claim_type = EXCLUDED.claim_type,
                instructions = COALESCE(EXCLUDED.instructions, loottrack_freebies.instructions),
                platforms = COALESCE(EXCLUDED.platforms, loottrack_freebies.platforms),
                updated_at = now()
            RETURNING (xmax = 0) AS is_new`,
            [
                freebie.gameId ?? null, freebie.title, freebie.storeId, freebie.storeName, freebie.giveawayUrl,
                freebie.bannerImage ?? null, freebie.worthCents, freebie.freebieType, freebie.platforms,
                freebie.instructions ?? null, freebie.startsAt, freebie.endsAt ?? null, freebie.isActive,
                freebie.description ?? null, freebie.claimType ?? 'store_entitlement',
            ],
        );
        return { isNew: Boolean(res.rows[0]?.is_new) };
    }

    async getActiveFreebies(): Promise<FreebieRecord[]> {
        const result = await this.pool.query<{
            id: string;
            game_id: string | null;
            title: string;
            store_id: string;
            store_name: string;
            giveaway_url: string;
            banner_image: string | null;
            worth_cents: string;
            freebie_type: string;
            platforms: string;
            instructions: string | null;
            starts_at: Date;
            ends_at: Date | null;
            is_active: boolean;
            description: string | null;
            claim_type: string;
        }>(
            `SELECT id, game_id, title, store_id, store_name, giveaway_url,
                    banner_image, worth_cents, freebie_type, platforms,
                    instructions, starts_at, ends_at, is_active,
                    description, claim_type
             FROM loottrack_freebies
             WHERE is_active = TRUE AND (ends_at IS NULL OR ends_at > now())
             ORDER BY starts_at DESC`,
        );

        return result.rows.map((row) => ({
            id: row.id,
            gameId: row.game_id,
            title: row.title,
            storeId: row.store_id,
            storeName: row.store_name,
            giveawayUrl: row.giveaway_url,
            bannerImage: row.banner_image,
            worthCents: Number(row.worth_cents),
            freebieType: row.freebie_type,
            platforms: row.platforms,
            instructions: row.instructions,
            startsAt: row.starts_at,
            endsAt: row.ends_at,
            isActive: row.is_active,
            description: row.description,
            claimType: row.claim_type,
        }));
    }

    async getTopDeals(options: DealsFilterOptions = {}): Promise<Array<DealRecord & {
        gameTitle: string;
        bannerImage?: string | null;
        genres?: string[];
        publisher?: string | null;
        developer?: string | null;
        metacriticScore?: number | null;
    }>> {
        const limit = Math.min(Math.max(options.limit ?? 30, 1), 100);
        const offset = Math.max(options.offset ?? 0, 0);
        const minDiscount = Math.max(options.minDiscount ?? 10, 0);

        let whereSql = 'WHERE d.discount_percent >= $1';
        const params: unknown[] = [minDiscount];

        if (options.atlOnly) {
            whereSql += ' AND d.is_all_time_low = TRUE';
        }

        if (options.storeId) {
            params.push(options.storeId);
            whereSql += ` AND d.store_id = $${params.length}`;
        }

        if (options.maxPrice !== undefined && options.maxPrice >= 0) {
            params.push(options.maxPrice);
            whereSql += ` AND d.sale_cents <= $${params.length}`;
        }

        if (options.genre) {
            params.push(options.genre);
            whereSql += ` AND EXISTS (SELECT 1 FROM unnest(g.genres) elem WHERE elem ILIKE $${params.length})`;
        }

        if (options.platform) {
            params.push(`%${options.platform}%`);
            whereSql += ` AND (d.platforms ILIKE $${params.length} OR g.steam_deck_status ILIKE $${params.length})`;
        }

        if (options.drm) {
            params.push(`%${options.drm}%`);
            whereSql += ` AND d.drm_notice ILIKE $${params.length}`;
        }

        let searchCleanedIndex: number | undefined;
        if (options.search) {
            const cleaned = cleanTitle(options.search);
            params.push(cleaned);
            searchCleanedIndex = params.length;
            const cleanedParam = `$${searchCleanedIndex}`;
            params.push(`%${cleaned}%`);
            const likeParam = `$${params.length}`;
            whereSql += ` AND (g.clean_title ILIKE ${likeParam} OR word_similarity(${cleanedParam}, g.clean_title) >= 0.3)`;
        }

        const dedupeKey = options.search
            ? 'd.game_id::text'
            : `COALESCE(
                NULLIF(
                    BTRIM(
                        REGEXP_REPLACE(
                            g.clean_title,
                            '\\s+(digital\\s+deluxe|deluxe|ultimate|complete|definitive|gold|silver|premium|supporter|slayer|sacred|collector\\s*s?|goty|game\\s+of\\s+the\\s+year|standard|special|anniversary|legendary|director\\s*s?\\s+cut|enhanced|remastered|european\\s+manufacturers.*|japanese\\s+manufacturers.*|edition).*$',
                            '',
                            'i'
                        )
                    ),
                    ''
                ),
                g.clean_title
            )`;

        let innerOrder = 'd.deal_score DESC, d.discount_percent DESC, d.sale_cents ASC';
        let outerOrder = 'deduped.deal_score DESC, deduped.discount_percent DESC, deduped.sale_cents ASC';
        if (options.sortBy === 'discount') {
            innerOrder = 'd.discount_percent DESC, d.deal_score DESC, d.sale_cents ASC';
            outerOrder = 'deduped.discount_percent DESC, deduped.deal_score DESC, deduped.sale_cents ASC';
        } else if (options.sortBy === 'price_asc') {
            innerOrder = 'd.sale_cents ASC, d.deal_score DESC';
            outerOrder = 'deduped.sale_cents ASC, deduped.deal_score DESC';
        } else if (options.sortBy === 'price_desc') {
            innerOrder = 'd.sale_cents DESC, d.deal_score DESC';
            outerOrder = 'deduped.sale_cents DESC, deduped.deal_score DESC';
        } else if (options.sortBy === 'metacritic') {
            innerOrder = 'g.metacritic_score DESC NULLS LAST, d.deal_score DESC';
            outerOrder = 'deduped.metacritic_score DESC NULLS LAST, deduped.deal_score DESC';
        } else if (options.search && searchCleanedIndex !== undefined) {
            innerOrder = `word_similarity($${searchCleanedIndex}, g.clean_title) DESC, d.deal_score DESC, d.sale_cents ASC`;
            outerOrder = `word_similarity($${searchCleanedIndex}, deduped.clean_title) DESC, deduped.deal_score DESC`;
        }

        params.push(limit);
        const limitIndex = params.length;
        params.push(offset);
        const offsetIndex = params.length;

        const query = `
            SELECT * FROM (
                SELECT DISTINCT ON (${dedupeKey})
                       d.id, d.game_id, d.store_id, d.store_name, d.deal_id,
                       d.regular_cents, d.sale_cents, d.discount_percent, d.deal_score,
                       d.deal_url, d.voucher_code, d.steam_rating_percent, d.steam_rating_text,
                       d.is_all_time_low, d.is_cheaper_than_steam, d.steam_savings_cents,
                       d.expires_at, d.regional_prices, d.drm_notice, d.platforms,
                       g.title AS game_title, g.clean_title, g.banner_image, g.genres,
                       g.publisher, g.developer, g.metacritic_score
                FROM loottrack_deals d
                JOIN loottrack_games g ON d.game_id = g.id
                ${whereSql}
                ORDER BY (${dedupeKey}), ${innerOrder}
            ) deduped
            ORDER BY ${outerOrder}
            LIMIT $${limitIndex} OFFSET $${offsetIndex}
        `;

        const result = await this.pool.query(query, params);
        return result.rows.map((row) => ({
            id: row.id,
            gameId: row.game_id,
            gameTitle: row.game_title,
            bannerImage: row.banner_image,
            storeId: row.store_id,
            storeName: row.store_name,
            dealId: row.deal_id,
            regularCents: Number(row.regular_cents),
            saleCents: Number(row.sale_cents),
            discountPercent: row.discount_percent,
            dealScore: Number(row.deal_score),
            dealUrl: row.deal_url,
            voucherCode: row.voucher_code,
            steamRatingPercent: row.steam_rating_percent,
            steamRatingText: row.steam_rating_text,
            isAllTimeLow: row.is_all_time_low,
            isCheaperThanSteam: row.is_cheaper_than_steam,
            steamSavingsCents: Number(row.steam_savings_cents),
            expiresAt: row.expires_at,
            regionalPrices: row.regional_prices ?? {},
            drmNotice: row.drm_notice ?? null,
            platforms: row.platforms ?? null,
            genres: row.genres ?? [],
            publisher: row.publisher ?? null,
            developer: row.developer ?? null,
            metacriticScore: row.metacritic_score ?? null,
        }));
    }

    async getStoreSummaries(): Promise<StoreSummary[]> {
        const query = `
            SELECT 
                d.store_id, 
                d.store_name, 
                COUNT(d.id)::int AS deal_count,
                COALESCE(f.freebie_count, 0)::int AS freebie_count
            FROM loottrack_deals d
            LEFT JOIN (
                SELECT store_id, COUNT(*)::int AS freebie_count 
                FROM loottrack_freebies 
                WHERE is_active = TRUE AND (ends_at IS NULL OR ends_at > now())
                GROUP BY store_id
            ) f ON d.store_id = f.store_id
            GROUP BY d.store_id, d.store_name, f.freebie_count
            ORDER BY deal_count DESC
        `;
        const result = await this.pool.query<{
            store_id: string;
            store_name: string;
            deal_count: number;
            freebie_count: number;
        }>(query);

        return result.rows.map((row) => ({
            storeId: row.store_id,
            storeName: row.store_name,
            dealCount: Number(row.deal_count),
            freebieCount: Number(row.freebie_count),
        }));
    }

    async getGameDeals(gameId: string): Promise<DealRecord[]> {
        const result = await this.pool.query(
            `SELECT id, game_id, store_id, store_name, deal_id,
                    regular_cents, sale_cents, discount_percent, deal_score,
                    deal_url, voucher_code, steam_rating_percent, steam_rating_text,
                    is_all_time_low, is_cheaper_than_steam, steam_savings_cents,
                    expires_at, regional_prices, drm_notice, platforms
             FROM loottrack_deals
             WHERE game_id = $1
             ORDER BY sale_cents ASC`,
            [gameId],
        );
        return result.rows.map((row) => ({
            id: row.id,
            gameId: row.game_id,
            storeId: row.store_id,
            storeName: row.store_name,
            dealId: row.deal_id,
            regularCents: Number(row.regular_cents),
            saleCents: Number(row.sale_cents),
            discountPercent: row.discount_percent,
            dealScore: Number(row.deal_score),
            dealUrl: row.deal_url,
            voucherCode: row.voucher_code,
            steamRatingPercent: row.steam_rating_percent,
            steamRatingText: row.steam_rating_text,
            isAllTimeLow: row.is_all_time_low,
            isCheaperThanSteam: row.is_cheaper_than_steam,
            steamSavingsCents: Number(row.steam_savings_cents),
            expiresAt: row.expires_at,
            regionalPrices: row.regional_prices ?? {},
            drmNotice: row.drm_notice ?? null,
            platforms: row.platforms ?? null,
        }));
    }

    async getDealByDealId(dealId: string): Promise<{ dealUrl: string; storeId: string } | null> {
        const res = await this.pool.query<{ deal_url: string; store_id: string }>(
            'SELECT deal_url, store_id FROM loottrack_deals WHERE deal_id = $1 OR id::text = $1 LIMIT 1',
            [dealId],
        );
        if (res.rows.length === 0) return null;
        return {
            dealUrl: res.rows[0].deal_url,
            storeId: res.rows[0].store_id,
        };
    }


    async getGamePriceHistory(gameId: string): Promise<PriceHistoryPoint[]> {
        const query = `
            SELECT ph.recorded_at, ph.store_id, ph.price_cents,
                   COALESCE(d.store_name, ph.store_id) AS store_name
            FROM loottrack_price_history ph
            LEFT JOIN (
                SELECT DISTINCT store_id, store_name FROM loottrack_deals
            ) d ON ph.store_id = d.store_id
            WHERE ph.game_id = $1
            ORDER BY ph.recorded_at ASC
            LIMIT 500
        `;
        const result = await this.pool.query<{
            recorded_at: Date;
            store_id: string;
            price_cents: string;
            store_name: string;
        }>(query, [gameId]);

        return result.rows.map((row) => ({
            recordedAt: row.recorded_at.toISOString(),
            storeId: row.store_id,
            storeName: row.store_name,
            priceCents: Number(row.price_cents),
        }));
    }

    async recordPriceObservation(gameId: string, storeId: string, priceCents: number): Promise<boolean> {
        const client = await this.pool.connect();
        try {
            // Delta-only check: fetch the most recent price observation for this game & store
            const lastObsRes = await client.query<{ price_cents: string; recorded_at: Date }>(
                `SELECT price_cents, recorded_at 
                 FROM loottrack_price_history 
                 WHERE game_id = $1 AND store_id = $2 
                 ORDER BY recorded_at DESC 
                 LIMIT 1`,
                [gameId, storeId],
            );

            const lastObs = lastObsRes.rows[0];
            const hasRecentObservation = lastObs !== undefined;
            const priceChanged = hasRecentObservation && Number(lastObs.price_cents) !== priceCents;
            const olderThanOneDay = hasRecentObservation && 
                (Date.now() - new Date(lastObs.recorded_at).getTime()) > 24 * 60 * 60 * 1000;

            // Only insert if it's the first observation, price changed, or at least 24 hours have passed
            if (!hasRecentObservation || priceChanged || olderThanOneDay) {
                await client.query(
                    `INSERT INTO loottrack_price_history (game_id, store_id, price_cents)
                     VALUES ($1, $2, $3)`,
                    [gameId, storeId, priceCents],
                );
            }

            const atlRes = await client.query<{ lowest_cents: string }>(
                `SELECT lowest_cents FROM loottrack_all_time_lows
                 WHERE game_id = $1 AND store_id = $2`,
                [gameId, storeId],
            );

            let isNewAtl = false;
            if (atlRes.rows.length === 0) {
                isNewAtl = true;
                await client.query(
                    `INSERT INTO loottrack_all_time_lows (game_id, store_id, lowest_cents, recorded_at)
                     VALUES ($1, $2, $3, now())`,
                    [gameId, storeId, priceCents],
                );
            } else {
                const currentAtl = Number(atlRes.rows[0].lowest_cents);
                if (priceCents < currentAtl) {
                    isNewAtl = true;
                    await client.query(
                        `UPDATE loottrack_all_time_lows
                         SET lowest_cents = $1, recorded_at = now()
                         WHERE game_id = $2 AND store_id = $3`,
                        [priceCents, gameId, storeId],
                    );
                }
            }
            return isNewAtl;
        } finally {
            client.release();
        }
    }

    async registerGuestSubscription(sub: GuestSubscription): Promise<boolean> {
        await this.pool.query(
            `INSERT INTO loottrack_guest_subscriptions (
                token_hash, token, freebies_enabled, weekly_atl_enabled, updated_at
            ) VALUES ($1, $2, $3, $4, now())
            ON CONFLICT (token_hash) DO UPDATE SET
                token = EXCLUDED.token,
                freebies_enabled = EXCLUDED.freebies_enabled,
                weekly_atl_enabled = EXCLUDED.weekly_atl_enabled,
                updated_at = now()`,
            [sub.tokenHash, sub.token, sub.freebiesEnabled, sub.weeklyAtlEnabled],
        );
        return true;
    }

    async removeGuestSubscription(tokenHash: string): Promise<void> {
        await this.pool.query(
            'DELETE FROM loottrack_guest_subscriptions WHERE token_hash = $1',
            [tokenHash],
        );
    }

    async purgeExpiredData(staleHours = 24, historyRetentionDays = 30): Promise<PurgeResult> {
        const client = await this.pool.connect();
        try {
            await client.query('BEGIN');

            // 1. Delete deals that passed explicit expires_at OR not seen by scrapers in staleHours
            const dealsRes = await client.query<{ count: string }>(
                `WITH deleted AS (
                    DELETE FROM loottrack_deals
                    WHERE (expires_at IS NOT NULL AND expires_at < now())
                       OR (last_checked_at < now() - ($1 || ' hours')::interval)
                    RETURNING id
                ) SELECT count(*) AS count FROM deleted`,
                [staleHours],
            );

            // 2. Delete freebies past their promotion window
            const freebiesRes = await client.query<{ count: string }>(
                `WITH deleted AS (
                    DELETE FROM loottrack_freebies
                    WHERE ends_at IS NOT NULL AND ends_at < now()
                    RETURNING id
                ) SELECT count(*) AS count FROM deleted`,
            );

            // 3. Purge raw observation price history older than retention window
            const historyRes = await client.query<{ count: string }>(
                `WITH deleted AS (
                    DELETE FROM loottrack_price_history
                    WHERE recorded_at < now() - ($1 || ' days')::interval
                    RETURNING id
                ) SELECT count(*) AS count FROM deleted`,
                [historyRetentionDays],
            );

            await client.query('COMMIT');

            return {
                dealsDeleted: parseInt(dealsRes.rows[0]?.count ?? '0', 10),
                freebiesDeleted: parseInt(freebiesRes.rows[0]?.count ?? '0', 10),
                historyDeleted: parseInt(historyRes.rows[0]?.count ?? '0', 10),
            };
        } catch (err) {
            await client.query('ROLLBACK');
            throw err;
        } finally {
            client.release();
        }
    }

    async recordIngestionRun(run: Omit<IngestionRunRecord, 'finishedAt'>): Promise<void> {
        await this.pool.query(
            `INSERT INTO loottrack_ingestion_runs (
                store_id, store_name, status, ingested_count, atl_count, duration_ms, error_message
            ) VALUES ($1, $2, $3, $4, $5, $6, $7)`,
            [
                run.storeId,
                run.storeName,
                run.status,
                run.ingestedCount,
                run.atlCount,
                run.durationMs,
                run.errorMessage ?? null,
            ],
        );
    }

    async getLatestIngestionRuns(): Promise<IngestionRunRecord[]> {
        const res = await this.pool.query<{
            store_id: string;
            store_name: string;
            status: 'ok' | 'error' | 'skipped';
            ingested_count: number;
            atl_count: number;
            duration_ms: number;
            error_message: string | null;
            finished_at: Date;
        }>(
            `SELECT DISTINCT ON (store_id)
                store_id, store_name, status, ingested_count, atl_count, duration_ms, error_message, finished_at
             FROM loottrack_ingestion_runs
             ORDER BY store_id, finished_at DESC`,
        );

        return res.rows.map((row) => ({
            storeId: row.store_id,
            storeName: row.store_name,
            status: row.status,
            ingestedCount: row.ingested_count,
            atlCount: row.atl_count,
            durationMs: row.duration_ms,
            errorMessage: row.error_message,
            finishedAt: row.finished_at.toISOString(),
        }));
    }

    async getGamesNeedingEnrichment(limit = 15): Promise<Array<{ id: string; steamAppId: number }>> {
        const res = await this.pool.query<{ id: string; steam_app_id: number }>(
            `SELECT id, steam_app_id
             FROM loottrack_games
             WHERE steam_app_id IS NOT NULL
               AND (publisher IS NULL OR developer IS NULL OR COALESCE(array_length(genres, 1), 0) = 0)
             ORDER BY updated_at DESC
             LIMIT $1`,
            [limit],
        );
        return res.rows.map((r) => ({ id: r.id, steamAppId: Number(r.steam_app_id) }));
    }

    async updateGameEnrichment(gameId: string, enriched: Partial<GameRecord>): Promise<void> {
        await this.pool.query(
            `UPDATE loottrack_games
             SET publisher = COALESCE(publisher, $1),
                 developer = COALESCE(developer, $2),
                 genres = CASE WHEN COALESCE(array_length(genres, 1), 0) > 0 THEN genres ELSE $3 END,
                 metacritic_score = COALESCE(metacritic_score, $4),
                 banner_image = COALESCE(banner_image, $5),
                 header_image = COALESCE(header_image, $6),
                 updated_at = now()
             WHERE id = $7`,
            [
                enriched.publisher ?? null,
                enriched.developer ?? null,
                enriched.genres && enriched.genres.length > 0 ? enriched.genres : [],
                enriched.metacriticScore ?? null,
                enriched.bannerImage ?? null,
                enriched.headerImage ?? null,
                gameId,
            ],
        );
    }
}
