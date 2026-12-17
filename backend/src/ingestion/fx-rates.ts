const FRANKFURTER_GBP_URL = 'https://api.frankfurter.app/latest?from=GBP&to=USD,EUR';
const FALLBACK_GBP_TO_USD = 1.28;
const CACHE_TTL_MS = 24 * 60 * 60 * 1000;

let cachedGbpToUsd: { rate: number; fetchedAt: number } | null = null;

export async function getGbpToUsdRate(signal?: AbortSignal): Promise<number> {
    const now = Date.now();
    if (cachedGbpToUsd && now - cachedGbpToUsd.fetchedAt < CACHE_TTL_MS) {
        return cachedGbpToUsd.rate;
    }

    try {
        const timeoutSignal = AbortSignal.timeout(8_000);
        const res = await fetch(FRANKFURTER_GBP_URL, {
            headers: { Accept: 'application/json' },
            signal: signal ? AbortSignal.any([signal, timeoutSignal]) : timeoutSignal,
        });
        if (!res.ok) {
            return cachedGbpToUsd?.rate ?? FALLBACK_GBP_TO_USD;
        }
        const data = (await res.json()) as { rates?: { USD?: number } };
        const rate = data.rates?.USD;
        if (typeof rate === 'number' && Number.isFinite(rate) && rate > 0.5 && rate < 3) {
            cachedGbpToUsd = { rate, fetchedAt: now };
            return rate;
        }
    } catch {
        // Fallback cleanly to cached or default rate
    }

    return cachedGbpToUsd?.rate ?? FALLBACK_GBP_TO_USD;
}
