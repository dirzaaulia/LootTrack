CREATE TABLE IF NOT EXISTS loottrack_games (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title TEXT NOT NULL,
    clean_title TEXT NOT NULL,
    steam_app_id INTEGER UNIQUE,
    epic_slug TEXT UNIQUE,
    gog_id TEXT UNIQUE,
    header_image TEXT,
    banner_image TEXT,
    release_date DATE,
    steam_deck_status TEXT NOT NULL DEFAULT 'unknown',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS loottrack_games_clean_title ON loottrack_games(clean_title);
CREATE INDEX IF NOT EXISTS loottrack_games_steam_app ON loottrack_games(steam_app_id);

CREATE TABLE IF NOT EXISTS loottrack_deals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    game_id UUID NOT NULL REFERENCES loottrack_games(id) ON DELETE CASCADE,
    store_id TEXT NOT NULL,
    store_name TEXT NOT NULL,
    deal_id TEXT NOT NULL,
    regular_cents BIGINT NOT NULL CHECK (regular_cents >= 0),
    sale_cents BIGINT NOT NULL CHECK (sale_cents >= 0),
    discount_percent INTEGER NOT NULL CHECK (discount_percent BETWEEN 0 AND 100),
    deal_score NUMERIC(5,2) NOT NULL DEFAULT 0.00,
    deal_url TEXT NOT NULL,
    voucher_code TEXT,
    steam_rating_percent INTEGER CHECK (steam_rating_percent BETWEEN 0 AND 100),
    steam_rating_text TEXT,
    is_all_time_low BOOLEAN NOT NULL DEFAULT FALSE,
    is_cheaper_than_steam BOOLEAN NOT NULL DEFAULT FALSE,
    steam_savings_cents BIGINT NOT NULL DEFAULT 0,
    expires_at TIMESTAMPTZ,
    last_checked_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE(store_id, deal_id)
);

CREATE INDEX IF NOT EXISTS loottrack_deals_game_id ON loottrack_deals(game_id);
CREATE INDEX IF NOT EXISTS loottrack_deals_score ON loottrack_deals(deal_score DESC);
CREATE INDEX IF NOT EXISTS loottrack_deals_atl ON loottrack_deals(is_all_time_low) WHERE is_all_time_low = TRUE;
CREATE INDEX IF NOT EXISTS loottrack_deals_store ON loottrack_deals(store_id);

CREATE TABLE IF NOT EXISTS loottrack_freebies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    game_id UUID REFERENCES loottrack_games(id) ON DELETE SET NULL,
    title TEXT NOT NULL,
    store_id TEXT NOT NULL,
    store_name TEXT NOT NULL,
    giveaway_url TEXT NOT NULL,
    banner_image TEXT,
    worth_cents BIGINT NOT NULL DEFAULT 0,
    freebie_type TEXT NOT NULL DEFAULT 'keep_forever',
    platforms TEXT NOT NULL DEFAULT 'PC',
    instructions TEXT,
    starts_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    ends_at TIMESTAMPTZ,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE(store_id, giveaway_url)
);

CREATE INDEX IF NOT EXISTS loottrack_freebies_active ON loottrack_freebies(is_active, ends_at);
CREATE INDEX IF NOT EXISTS loottrack_freebies_store ON loottrack_freebies(store_id);

CREATE TABLE IF NOT EXISTS loottrack_price_history (
    id BIGSERIAL PRIMARY KEY,
    game_id UUID NOT NULL REFERENCES loottrack_games(id) ON DELETE CASCADE,
    store_id TEXT NOT NULL,
    price_cents BIGINT NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS loottrack_history_lookup ON loottrack_price_history(game_id, store_id, recorded_at DESC);

CREATE TABLE IF NOT EXISTS loottrack_all_time_lows (
    game_id UUID NOT NULL REFERENCES loottrack_games(id) ON DELETE CASCADE,
    store_id TEXT NOT NULL,
    lowest_cents BIGINT NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY(game_id, store_id)
);

CREATE TABLE IF NOT EXISTS loottrack_guest_subscriptions (
    token_hash TEXT PRIMARY KEY,
    token TEXT NOT NULL,
    freebies_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    weekly_atl_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS loottrack_guest_subs_freebies ON loottrack_guest_subscriptions(freebies_enabled) WHERE freebies_enabled = TRUE;
