-- Migration 004: Rich Metadata for Games, Deals, and Freebies

-- Games: genres, publisher, developer, and Metacritic score
ALTER TABLE loottrack_games
ADD COLUMN IF NOT EXISTS genres TEXT[] DEFAULT '{}',
ADD COLUMN IF NOT EXISTS publisher TEXT,
ADD COLUMN IF NOT EXISTS developer TEXT,
ADD COLUMN IF NOT EXISTS metacritic_score INTEGER;

-- Deals: DRM notice (e.g. DRM-Free, Steam, Xbox Play Anywhere) and supported platforms
ALTER TABLE loottrack_deals
ADD COLUMN IF NOT EXISTS drm_notice TEXT,
ADD COLUMN IF NOT EXISTS platforms TEXT;

-- Freebies: detailed description and claim type (store_entitlement, code_redemption, direct_download)
ALTER TABLE loottrack_freebies
ADD COLUMN IF NOT EXISTS description TEXT,
ADD COLUMN IF NOT EXISTS claim_type TEXT NOT NULL DEFAULT 'store_entitlement';

-- GIN index for high-speed genre and tag filtering
CREATE INDEX IF NOT EXISTS loottrack_games_genres ON loottrack_games USING GIN(genres);
