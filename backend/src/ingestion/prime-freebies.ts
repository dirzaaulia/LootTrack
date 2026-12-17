import type { CatalogStore, FreebieRecord } from '../catalog-contracts.ts';

export async function ingestPrimeFreebies(
    _store: CatalogStore,
    _signal?: AbortSignal,
): Promise<{ activeCount: number; newFreebies: FreebieRecord[] }> {
    // Prime Gaming direct GraphQL endpoint enforces authenticated Amazon session / anti-bot gates.
    // Third-party aggregators are disabled by policy; return cleanly until an authenticated first-party feed is configured.
    console.log('[LootTrack Ingestion] Prime Gaming: direct endpoint requires authenticated session; skipping.');
    return { activeCount: 0, newFreebies: [] };
}
