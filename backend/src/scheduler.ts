import { setTimeout } from 'node:timers/promises';
import type { Pool, PoolClient } from 'pg';

export async function runScheduler(pool: Pool, check: () => Promise<void>, signal: AbortSignal): Promise<void> {
    while (!signal.aborted) {
        let client: PoolClient | undefined;
        let locked = false;
        try {
            client = await pool.connect();
            const result = await client.query('SELECT pg_try_advisory_lock(74829153) AS locked');
            locked = result.rows[0]?.locked === true;
            if (locked) await check();
        } catch {
            if (!signal.aborted) console.error('[LootTrack] Scheduled check unavailable');
        } finally {
            if (locked) await client?.query('SELECT pg_advisory_unlock(74829153)').catch(() => undefined);
            client?.release();
        }
        try { await setTimeout(60_000, undefined, { signal }); }
        catch { if (signal.aborted) return; }
    }
}
