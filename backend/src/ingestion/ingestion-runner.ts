import type { Pool, PoolClient } from 'pg';
import type { CatalogStore, FreebieRecord } from '../catalog-contracts.ts';
import type { SendTopicPush } from '../contracts.ts';
import { ingestEpicDeals } from './epic-deals.ts';
import { ingestEpicFreebies } from './epic-freebies.ts';
import { ingestFanaticalDeals } from './fanatical-deals.ts';
import { ingestGamersGateDeals } from './gamersgate-deals.ts';
import { ingestGamesplanetDeals } from './gamesplanet-deals.ts';
import { ingestGmgDeals } from './gmg-deals.ts';
import { ingestGogDeals } from './gog-deals.ts';
import { ingestHumbleDeals } from './humble-deals.ts';
import { ingestIndieGalaDeals } from './indiegala-deals.ts';
import { ingestItchDeals } from './itch-deals.ts';
import { ingestMacGameStoreDeals } from './macgamestore-deals.ts';
import { enrichFromSteamStore } from './metadata-enricher.ts';
import { ingestNintendoDeals } from './nintendo-deals.ts';
import { ingestPlaystationDeals } from './playstation-deals.ts';
import { ingestPrimeFreebies } from './prime-freebies.ts';
import { ingestSteamSpecials } from './steam-specials.ts';
import { ingestUbisoftDeals } from './ubisoft-deals.ts';
import { ingestWinGameStoreDeals } from './wingamestore-deals.ts';
import { ingestXboxDeals } from './xbox-deals.ts';

const INGESTION_CONCURRENCY = 4;
const ENRICHMENT_BATCH_LIMIT = 15;
const ENRICHMENT_SPACING_MS = 300;
const INGESTION_LOCK_KEY = 74829155;

interface AdapterTask {
    storeId: string;
    storeName: string;
    run: () => Promise<{ ingestedCount: number; atlCount: number; newFreebies?: FreebieRecord[] }>;
}

async function runBoundedPool<T>(tasks: Array<() => Promise<T>>, concurrency: number): Promise<void> {
    let cursor = 0;
    const workers = Array.from({ length: Math.min(concurrency, tasks.length) }, async () => {
        while (cursor < tasks.length) {
            const idx = cursor++;
            await tasks[idx]();
        }
    });
    await Promise.all(workers);
}

async function runSteamEnrichmentPass(store: CatalogStore, signal?: AbortSignal): Promise<void> {
    try {
        const candidates = await store.getGamesNeedingEnrichment(ENRICHMENT_BATCH_LIMIT);
        let enrichedCount = 0;
        for (const candidate of candidates) {
            if (signal?.aborted) break;
            const enriched = await enrichFromSteamStore(candidate.steamAppId);
            if (enriched) {
                await store.updateGameEnrichment(candidate.id, enriched);
                enrichedCount++;
            }
            await new Promise((resolve) => setTimeout(resolve, ENRICHMENT_SPACING_MS));
        }
        if (enrichedCount > 0) {
            console.log(`[LootTrack Enrichment] Enriched ${enrichedCount}/${candidates.length} Steam titles.`);
        }
    } catch (err) {
        console.warn('[LootTrack Enrichment] Batch pass skipped:', (err as Error).message);
    }
}

export async function runIngestionCycle(
    store: CatalogStore,
    sendTopic?: SendTopicPush,
    signal?: AbortSignal,
): Promise<{ totalIngested: number; storesUpdated: number }> {
    const newlyDiscovered: FreebieRecord[] = [];
    let totalIngested = 0;
    let storesUpdated = 0;

    const adapters: AdapterTask[] = [
        {
            storeId: 'epic_freebies',
            storeName: 'Epic Freebies',
            run: async () => {
                const res = await ingestEpicFreebies(store, signal);
                return {
                    ingestedCount: res.activeCount + res.upcomingCount,
                    atlCount: 0,
                    newFreebies: res.newFreebies,
                };
            },
        },
        {
            storeId: 'epic',
            storeName: 'Epic Games Store',
            run: () => ingestEpicDeals(store, signal),
        },
        {
            storeId: '1',
            storeName: 'Steam',
            run: () => ingestSteamSpecials(store, signal),
        },
        {
            storeId: 'gog',
            storeName: 'GOG',
            run: () => ingestGogDeals(store, signal),
        },
        {
            storeId: 'nintendo',
            storeName: 'Nintendo eShop',
            run: () => ingestNintendoDeals(store, signal),
        },
        {
            storeId: 'psn',
            storeName: 'PlayStation Store',
            run: () => ingestPlaystationDeals(store, signal),
        },
        {
            storeId: 'xbox',
            storeName: 'Xbox Store',
            run: () => ingestXboxDeals(store, signal),
        },
        {
            storeId: 'gamesplanet',
            storeName: 'Gamesplanet',
            run: () => ingestGamesplanetDeals(store, signal),
        },
        {
            storeId: 'fanatical',
            storeName: 'Fanatical',
            run: () => ingestFanaticalDeals(store, signal),
        },
        {
            storeId: 'gmg',
            storeName: 'Green Man Gaming',
            run: () => ingestGmgDeals(store, signal),
        },
        {
            storeId: 'wingamestore',
            storeName: 'WinGameStore',
            run: () => ingestWinGameStoreDeals(store, signal),
        },
        {
            storeId: 'macgamestore',
            storeName: 'MacGameStore',
            run: () => ingestMacGameStoreDeals(store, signal),
        },
        {
            storeId: 'itch',
            storeName: 'itch.io',
            run: () => ingestItchDeals(store, signal),
        },
        {
            storeId: 'indiegala',
            storeName: 'IndieGala',
            run: () => ingestIndieGalaDeals(store, signal),
        },
        {
            storeId: 'ubisoft',
            storeName: 'Ubisoft Store',
            run: () => ingestUbisoftDeals(store, signal),
        },
        {
            storeId: 'gamersgate',
            storeName: 'GamersGate',
            run: () => ingestGamersGateDeals(store, signal),
        },
        {
            storeId: 'humble',
            storeName: 'Humble Bundle',
            run: () => ingestHumbleDeals(store, signal),
        },
        {
            storeId: 'prime',
            storeName: 'Amazon Prime Gaming',
            run: async () => {
                const res = await ingestPrimeFreebies(store, signal);
                return {
                    ingestedCount: res.activeCount,
                    atlCount: 0,
                    newFreebies: res.newFreebies,
                };
            },
        },
    ];

    const tasks = adapters.map((adapter) => async () => {
        if (signal?.aborted) return;
        const startedAt = Date.now();
        try {
            const result = await adapter.run();
            const durationMs = Date.now() - startedAt;
            totalIngested += result.ingestedCount;
            if (result.ingestedCount > 0) storesUpdated++;
            if (result.newFreebies?.length) {
                newlyDiscovered.push(...result.newFreebies);
            }
            console.log(
                `[LootTrack Ingestion] ${adapter.storeName}: ${result.ingestedCount} items ingested (${result.atlCount} ATL) in ${durationMs}ms.`,
            );
            await store.recordIngestionRun({
                storeId: adapter.storeId,
                storeName: adapter.storeName,
                status: 'ok',
                ingestedCount: result.ingestedCount,
                atlCount: result.atlCount,
                durationMs,
                errorMessage: null,
            }).catch(() => undefined);
        } catch (err) {
            const durationMs = Date.now() - startedAt;
            const message = err instanceof Error ? err.message : String(err);
            console.error(`[LootTrack Ingestion] ${adapter.storeName} failed:`, message);
            await store.recordIngestionRun({
                storeId: adapter.storeId,
                storeName: adapter.storeName,
                status: 'error',
                ingestedCount: 0,
                atlCount: 0,
                durationMs,
                errorMessage: message.slice(0, 500),
            }).catch(() => undefined);
        }
    });

    await runBoundedPool(tasks, INGESTION_CONCURRENCY);

    if (!signal?.aborted) {
        await runSteamEnrichmentPass(store, signal);
    }

    if (sendTopic && newlyDiscovered.length > 0) {
        for (const freebie of newlyDiscovered) {
            const worthText = freebie.worthCents > 0
                ? ` (Worth $${(freebie.worthCents / 100).toFixed(2)})`
                : '';
            await sendTopic(
                'freebies_global',
                `Free Game: ${freebie.title}`,
                `100% Free on ${freebie.storeName}${worthText}! Tap to claim.`,
                {
                    kind: 'freebie',
                    title: freebie.title,
                    url: freebie.giveawayUrl,
                    storeId: freebie.storeId,
                },
            );
        }
        console.log(`[LootTrack Push] Dispatched ${newlyDiscovered.length} freebie broadcast notifications.`);
    }

    try {
        const purgeStats = await store.purgeExpiredData(24, 30);
        console.log(
            `[LootTrack Cleanup] Purged ${purgeStats.dealsDeleted} expired deals, ` +
            `${purgeStats.freebiesDeleted} expired freebies, and ` +
            `${purgeStats.historyDeleted} old price history records.`,
        );
    } catch (err) {
        console.error('[LootTrack Cleanup] Auto-purge failed:', (err as Error).message);
    }

    return { totalIngested, storesUpdated };
}

export function startIngestionScheduler(
    store: CatalogStore,
    sendTopic?: SendTopicPush,
    intervalMs = 30 * 60 * 1000,
    signal?: AbortSignal,
    pool?: Pool,
): Promise<void> {
    return new Promise<void>((resolve) => {
        let timer: NodeJS.Timeout | null = null;

        const runWithOptionalLock = async () => {
            if (!pool) {
                await runIngestionCycle(store, sendTopic, signal);
                return;
            }
            let client: PoolClient | undefined;
            let locked = false;
            try {
                client = await pool.connect();
                const lockRes = await client.query<{ locked: boolean }>(
                    'SELECT pg_try_advisory_lock($1) AS locked',
                    [INGESTION_LOCK_KEY],
                );
                locked = lockRes.rows[0]?.locked === true;
                if (locked) {
                    await runIngestionCycle(store, sendTopic, signal);
                } else {
                    console.log('[LootTrack Ingestion] Skipping cycle; advisory lock held by another worker.');
                }
            } finally {
                if (locked) {
                    await client?.query('SELECT pg_advisory_unlock($1)', [INGESTION_LOCK_KEY]).catch(() => undefined);
                }
                client?.release();
            }
        };

        const loop = async () => {
            if (signal?.aborted) {
                resolve();
                return;
            }
            try {
                await runWithOptionalLock();
            } catch (err) {
                if (!signal?.aborted) {
                    console.error('[LootTrack Ingestion] Scheduler cycle error:', (err as Error).message);
                }
            }
            if (signal?.aborted) {
                resolve();
                return;
            }
            timer = setTimeout(() => { void loop(); }, intervalMs);
        };

        if (signal) {
            signal.addEventListener('abort', () => {
                if (timer) clearTimeout(timer);
                resolve();
            }, { once: true });
        }

        void loop();
    });
}
