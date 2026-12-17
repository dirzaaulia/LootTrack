import type { AlertStore, PriceAlert, SendPush } from './contracts.ts';
import type { PriceOffer } from './prices.ts';

export async function checkPriceAlerts(
    store: AlertStore,
    send: SendPush,
    price: (id: string) => Promise<PriceOffer | null>,
    signal: AbortSignal,
): Promise<void> {
    const alerts = await store.due();
    const prices = new Map<string, PriceOffer | null>();
    for (const alert of alerts) {
        signal.throwIfAborted();
        try {
            if (!prices.has(alert.gameId)) prices.set(alert.gameId, await price(alert.gameId));
            const offer = prices.get(alert.gameId);
            if (offer && offer.cents <= alert.targetCents && await store.current(alert)) {
                await deliver(store, send, alert, offer);
            }
        } catch {
            if (signal.aborted) throw signal.reason;
            console.error('[LootTrack] Price check failed');
        }
    }
}

async function deliver(store: AlertStore, send: SendPush, alert: PriceAlert, offer: PriceOffer): Promise<void> {
    const devices = await store.pendingDevices(alert);
    if (devices.length > 0) {
        const results = await send(
            devices.map((device) => device.token), alert.uid, offer.title, offer.price,
            offer.dealId, alert.id + '-' + alert.revision,
        );
        for (const [index, result] of results.entries()) {
            const device = devices[index];
            if (!device) continue;
            if (result.success) await store.delivered(alert, device.hash);
            else if (result.invalidToken) await store.invalidDevice(alert.uid, device.hash);
        }
    }
    await store.complete(alert);
}
