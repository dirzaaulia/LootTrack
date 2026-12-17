CREATE TABLE IF NOT EXISTS loottrack_alerts (
    id UUID PRIMARY KEY,
    uid TEXT NOT NULL,
    game_id TEXT NOT NULL,
    verified_email TEXT NOT NULL,
    target_cents BIGINT NOT NULL CHECK (target_cents BETWEEN 0 AND 100000000),
    revision INTEGER NOT NULL DEFAULT 1,
    status TEXT NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'TRIGGERED')),
    next_check_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (uid, game_id)
);
CREATE INDEX IF NOT EXISTS loottrack_alerts_due ON loottrack_alerts(next_check_at) WHERE status = 'ACTIVE';
CREATE TABLE IF NOT EXISTS loottrack_devices (
    token_hash TEXT PRIMARY KEY,
    uid TEXT NOT NULL,
    token TEXT NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS loottrack_devices_uid ON loottrack_devices(uid);
CREATE TABLE IF NOT EXISTS loottrack_deliveries (
    alert_id UUID NOT NULL REFERENCES loottrack_alerts(id) ON DELETE CASCADE,
    revision INTEGER NOT NULL,
    token_hash TEXT NOT NULL,
    delivered_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (alert_id, revision, token_hash)
);
