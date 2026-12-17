-- Add multi-region pricing support to loottrack_deals
ALTER TABLE loottrack_deals
ADD COLUMN IF NOT EXISTS regional_prices JSONB DEFAULT '{}'::jsonb NOT NULL;

-- High-performance index for filtering deals by store and sorting by deal_score
CREATE INDEX IF NOT EXISTS loottrack_deals_store_score
ON loottrack_deals(store_id, deal_score DESC);

-- Ensure all-time lows lookup is fast
CREATE INDEX IF NOT EXISTS loottrack_atl_lookup
ON loottrack_all_time_lows(store_id, lowest_cents);
