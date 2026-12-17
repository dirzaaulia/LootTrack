import { readFile } from 'node:fs/promises';
import type { PoolConfig } from 'pg';

export interface Config {
    port: number;
    projectId: string;
    origins: Set<string>;
    database: PoolConfig;
    publicOrigin: string;
    steamKey: string;
}
export async function configuration(env = process.env): Promise<Config> {
    const projectId = env.FIREBASE_PROJECT_ID ?? '';
    if (!/^[a-z][a-z0-9-]{4,28}[a-z0-9]$/.test(projectId)) throw new Error('FIREBASE_PROJECT_ID required');
    if (env.PGDATABASE !== 'loottrack') throw new Error('PGDATABASE must be loottrack');
    if (!env.PGPASSWORD_FILE) throw new Error('PGPASSWORD_FILE required');
    const password = (await readFile(env.PGPASSWORD_FILE, 'utf8')).trimEnd();
    if (!password || !env.PGUSER || !env.PGHOST) throw new Error('Database configuration incomplete');
    const port = Number(env.PORT ?? '8088');
    if (!Number.isInteger(port) || port < 1024 || port > 65535) throw new Error('Invalid PORT');
    const origins = new Set((env.ALLOWED_ORIGINS ?? '').split(',').filter(Boolean));
    for (const origin of origins) {
        const url = new URL(origin);
        if (url.origin !== origin || url.protocol !== 'https:') throw new Error('Only exact HTTPS origins allowed');
    }
    const publicOrigin = env.PUBLIC_API_ORIGIN ?? 'https://lt.dirzaaulia.com';
    if (new URL(publicOrigin).origin !== publicOrigin || !publicOrigin.startsWith('https://')) {
        throw new Error('PUBLIC_API_ORIGIN must be an exact HTTPS origin');
    }
    const steamKey = env.STEAM_WEB_API_KEY_FILE ? (await readFile(env.STEAM_WEB_API_KEY_FILE, 'utf8')).trim() : '';
    return {
        port, projectId, origins, publicOrigin, steamKey,
        database: {
            host: env.PGHOST, port: 5432, database: 'loottrack', user: env.PGUSER, password,
            max: 4, connectionTimeoutMillis: 5_000, idleTimeoutMillis: 30_000,
            statement_timeout: 10_000, query_timeout: 15_000,
            application_name: 'loottrack',
        },
    };
}
