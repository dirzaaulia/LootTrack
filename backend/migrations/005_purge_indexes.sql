-- Migration 005: Purge and cleanup performance indexes

CREATE INDEX IF NOT EXISTS loottrack_deals_expires_at 
ON loottrack_deals(expires_at) 
WHERE expires_at IS NOT NULL;

CREATE INDEX IF NOT EXISTS loottrack_deals_last_checked 
ON loottrack_deals(last_checked_at);

CREATE INDEX IF NOT EXISTS loottrack_freebies_ends_at 
ON loottrack_freebies(ends_at) 
WHERE ends_at IS NOT NULL;

CREATE INDEX IF NOT EXISTS loottrack_price_history_recorded 
ON loottrack_price_history(recorded_at);
