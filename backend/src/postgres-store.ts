import { createHash, randomUUID } from 'node:crypto';
import type { Pool, PoolClient } from 'pg';
import type { AlertInput, AlertStore, Device, Identity, PriceAlert } from './contracts.ts';

export class PostgresAlertStore implements AlertStore {
    private readonly pool: Pool;
    constructor(pool: Pool) { this.pool = pool; }
    async ready(): Promise<void> { await this.pool.query('SELECT 1'); }

    async register(identity: Identity, alert: AlertInput): Promise<boolean> {
        return this.withUserLock(identity.uid, async (client) => {
            const result = await client.query(
                `INSERT INTO loottrack_alerts (id, uid, game_id, verified_email, target_cents)
                 SELECT $1, $2, $3, $4, $5 WHERE
                 EXISTS (SELECT 1 FROM loottrack_alerts WHERE uid = $2 AND game_id = $3)
                 OR (SELECT count(*) FROM loottrack_alerts WHERE uid = $2) < 100
                 ON CONFLICT (uid, game_id) DO UPDATE SET
                 verified_email = EXCLUDED.verified_email, target_cents = EXCLUDED.target_cents,
                 status = 'ACTIVE', revision = loottrack_alerts.revision + 1, next_check_at = now()
                 RETURNING id`,
                [randomUUID(), identity.uid, alert.gameId, identity.email, alert.targetCents],
            );
            if (result.rows.length > 0) {
                await client.query(
                    `DELETE FROM loottrack_deliveries WHERE alert_id = $1
                     AND revision < (SELECT revision FROM loottrack_alerts WHERE id = $1)`,
                    [result.rows[0].id],
                );
            }
            return result.rows.length > 0;
        });
    }

    async remove(uid: string, gameId: string): Promise<void> {
        await this.pool.query('DELETE FROM loottrack_alerts WHERE uid = $1 AND game_id = $2', [uid, gameId]);
    }

    async registerDevice(uid: string, token: string): Promise<boolean> {
        return this.withUserLock(uid, async (client) => {
            const result = await client.query(
                `INSERT INTO loottrack_devices (token_hash, uid, token)
                 SELECT $1, $2, $3 WHERE
                 EXISTS (SELECT 1 FROM loottrack_devices WHERE token_hash = $1 AND uid = $2)
                 OR (SELECT count(*) FROM loottrack_devices WHERE uid = $2) < 10
                 ON CONFLICT (token_hash) DO UPDATE SET updated_at = now()
                 WHERE loottrack_devices.uid = EXCLUDED.uid RETURNING token_hash`,
                [tokenHash(token), uid, token],
            );
            return result.rows.length > 0;
        });
    }

    async removeDevice(uid: string, token: string): Promise<void> {
        await this.invalidDevice(uid, tokenHash(token));
    }

    async invalidDevice(uid: string, hash: string): Promise<void> {
        await this.pool.query('DELETE FROM loottrack_devices WHERE uid = $1 AND token_hash = $2', [uid, hash]);
    }

    async due(): Promise<PriceAlert[]> {
        const result = await this.pool.query(
            `UPDATE loottrack_alerts SET next_check_at = now() + interval '15 minutes'
             WHERE id IN (SELECT id FROM loottrack_alerts WHERE status = 'ACTIVE'
             AND next_check_at <= now() ORDER BY next_check_at LIMIT 100)
             RETURNING id, uid, game_id AS "gameId", target_cents AS "targetCents", revision`,
        );
        return result.rows.map((row) => ({ ...row, targetCents: Number(row.targetCents) }));
    }

    async current(alert: PriceAlert): Promise<boolean> {
        const result = await this.pool.query(
            "SELECT 1 FROM loottrack_alerts WHERE id = $1 AND revision = $2 AND status = 'ACTIVE'",
            [alert.id, alert.revision],
        );
        return result.rows.length > 0;
    }

    async pendingDevices(alert: PriceAlert): Promise<Device[]> {
        const result = await this.pool.query(
            `SELECT d.token_hash AS hash, d.token FROM loottrack_devices d WHERE d.uid = $1
             AND NOT EXISTS (SELECT 1 FROM loottrack_deliveries x
             WHERE x.alert_id = $2 AND x.revision = $3 AND x.token_hash = d.token_hash)`,
            [alert.uid, alert.id, alert.revision],
        );
        return result.rows;
    }

    async delivered(alert: PriceAlert, hash: string): Promise<void> {
        await this.pool.query(
            `INSERT INTO loottrack_deliveries (alert_id, revision, token_hash)
             SELECT $1, $2, $3 WHERE EXISTS (SELECT 1 FROM loottrack_alerts WHERE id = $1 AND revision = $2)
             ON CONFLICT DO NOTHING`,
            [alert.id, alert.revision, hash],
        );
    }

    async complete(alert: PriceAlert): Promise<void> {
        if ((await this.pendingDevices(alert)).length > 0) return;
        await this.pool.query(
            `UPDATE loottrack_alerts SET status = 'TRIGGERED' WHERE id = $1 AND revision = $2
             AND EXISTS (SELECT 1 FROM loottrack_deliveries WHERE alert_id = $1 AND revision = $2)`,
            [alert.id, alert.revision],
        );
    }

    private async withUserLock<T>(uid: string, operation: (client: PoolClient) => Promise<T>): Promise<T> {
        const client = await this.pool.connect();
        try {
            await client.query('BEGIN');
            await client.query('SELECT pg_advisory_xact_lock(hashtextextended($1, 0))', [uid]);
            const result = await operation(client);
            await client.query('COMMIT');
            return result;
        } catch (error) {
            await client.query('ROLLBACK');
            throw error;
        } finally { client.release(); }
    }
}

function tokenHash(token: string): string { return createHash('sha256').update(token).digest('hex'); }
