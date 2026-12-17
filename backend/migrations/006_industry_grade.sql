-- Migration 006: Industry-Grade Trigram Fuzzy Search & Price History Indexes

CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- GIN Trigram index for ultra-fast typo-tolerant fuzzy searching
CREATE INDEX IF NOT EXISTS loottrack_games_trgm_title 
ON loottrack_games USING gin (clean_title gin_trgm_ops);

-- Index for fast daily price aggregation
CREATE INDEX IF NOT EXISTS loottrack_price_history_game_date 
ON loottrack_price_history (game_id, recorded_at ASC);
