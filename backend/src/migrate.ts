import { readdir, readFile } from 'node:fs/promises';
import { fileURLToPath } from 'node:url';
import type { Pool } from 'pg';

export async function migrate(pool: Pool): Promise<void> {
    const migrationsDir = fileURLToPath(new URL('../migrations', import.meta.url));
    const entries = await readdir(migrationsDir);
    const sqlFiles = entries.filter((file) => file.endsWith('.sql')).sort();

    const client = await pool.connect();
    try {
        const database = await client.query<{ name: string }>('SELECT current_database() AS name');
        if (database.rows[0]?.name !== 'loottrack') {
            throw new Error('Refusing migration outside loottrack');
        }

        await client.query('BEGIN');
        await client.query('SELECT pg_advisory_xact_lock(74829154)');

        await client.query(`
            CREATE TABLE IF NOT EXISTS loottrack_migrations (
                version TEXT PRIMARY KEY,
                applied_at TIMESTAMPTZ NOT NULL DEFAULT now()
            )
        `);

        const appliedResult = await client.query<{ version: string }>(
            'SELECT version FROM loottrack_migrations',
        );
        const applied = new Set(appliedResult.rows.map((row) => row.version));

        for (const file of sqlFiles) {
            if (applied.has(file)) continue;
            const fullPath = new URL(`../migrations/${file}`, import.meta.url);
            const sql = await readFile(fullPath, 'utf8');
            await client.query(sql);
            await client.query('INSERT INTO loottrack_migrations (version) VALUES ($1)', [file]);
        }

        await client.query('COMMIT');
    } catch (error) {
        await client.query('ROLLBACK');
        throw error;
    } finally {
        client.release();
    }
}
