-- Migration 007: Per-store ingestion telemetry table

CREATE TABLE IF NOT EXISTS loottrack_ingestion_runs (
    id BIGSERIAL PRIMARY KEY,
    store_id TEXT NOT NULL,
    store_name TEXT NOT NULL,
    status TEXT NOT NULL,
    ingested_count INTEGER NOT NULL DEFAULT 0,
    atl_count INTEGER NOT NULL DEFAULT 0,
    duration_ms INTEGER NOT NULL DEFAULT 0,
    error_message TEXT,
    finished_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_loottrack_ingestion_runs_store_time
ON loottrack_ingestion_runs (store_id, finished_at DESC);
