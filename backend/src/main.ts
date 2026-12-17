import { Pool } from 'pg';
import { loadAffiliateConfig } from './affiliate.ts';
import { catalogRoute } from './catalog-routes.ts';
import { PostgresCatalogStore } from './catalog-store.ts';
import { configuration } from './config.ts';
import { firebaseServices } from './firebase.ts';
import { createHandler } from './handler.ts';
import { httpServer } from './http.ts';
import { startIngestionScheduler } from './ingestion/ingestion-runner.ts';
import { migrate } from './migrate.ts';
import { PostgresAlertStore } from './postgres-store.ts';
import { checkPriceAlerts } from './price-check.ts';
import { fetchUniversalPrice } from './prices.ts';
import { RateLimit } from './rate-limit.ts';
import { runScheduler } from './scheduler.ts';
import { steamAuthentication } from './steam-auth.ts';
import { steamDirectory } from './steam-directory.ts';

const config = await configuration();
const affiliateConfig = loadAffiliateConfig();
const pool = new Pool(config.database);
pool.on('error', () => console.error('[LootTrack] Database connection unavailable'));
await migrate(pool);
const { verify, send, sendTopic, mintSteam } = firebaseServices(config.projectId);
const steamAuth = steamAuthentication(config.publicOrigin, mintSteam);
const steamData = steamDirectory(config.steamKey);
const store = new PostgresAlertStore(pool);
const catalogStore = new PostgresCatalogStore(pool);
const guestRateLimit = new RateLimit(60);
const abort = new AbortController();

const server = httpServer(createHandler(
    store,
    verify,
    config.origins,
    async (request) => await steamAuth(request) ?? await steamData(request),
    async (request) => await catalogRoute(request, catalogStore, guestRateLimit, affiliateConfig),
));
server.listen(config.port, '0.0.0.0');

const scheduled = runScheduler(pool, () => checkPriceAlerts(
    store, send, (id) => fetchUniversalPrice(pool, id, abort.signal), abort.signal,
), abort.signal);


const scheduledIngestion = startIngestionScheduler(catalogStore, sendTopic, 30 * 60 * 1000, abort.signal, pool);

let closing = false;
async function shutdown(): Promise<void> {
    if (closing) return;
    closing = true;
    abort.abort();
    server.close();
    server.closeIdleConnections();
    const timeout = setTimeout(() => process.exit(1), 20_000).unref();
    await Promise.allSettled([
        scheduled.catch(() => undefined),
        scheduledIngestion.catch(() => undefined),
    ]);
    await pool.end();
    clearTimeout(timeout);
}
process.once('SIGTERM', () => { void shutdown(); });
process.once('SIGINT', () => { void shutdown(); });
