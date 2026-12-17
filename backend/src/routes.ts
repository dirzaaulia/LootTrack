import type { RateLimit } from './rate-limit.ts';
import { authenticate } from './authentication.ts';
import { HttpError, json } from './errors.ts';
import { alertInput, body, deviceToken, gameId } from './validation.ts';
import type { AlertStore, VerifyIdentity } from './contracts.ts';

export async function alertRoute(
    request: Request, store: AlertStore, verify: VerifyIdentity, rate: RateLimit,
): Promise<Response> {
    const path = new URL(request.url).pathname;
    if (request.method !== 'POST') throw new HttpError(405, 'POST_REQUIRED');
    const identity = await authenticate(request, verify);
    if (!rate.take(identity.uid)) throw new HttpError(429, 'RATE_LIMIT');
    const input = await body(request);
    switch (path) {
        case '/api/alerts/register': {
            if (!identity.verified) throw new HttpError(403, 'EMAIL_NOT_VERIFIED');
            if (!await store.register(identity, alertInput(input))) throw new HttpError(429, 'ALERT_LIMIT');
            return json({ success: true });
        }
        case '/api/alerts/delete':
            await store.remove(identity.uid, gameId(input.gameId));
            return json({ success: true });
        case '/api/devices/register':
            if (!identity.verified) throw new HttpError(403, 'EMAIL_NOT_VERIFIED');
            if (!await store.registerDevice(identity.uid, deviceToken(input.token))) {
                throw new HttpError(409, 'DEVICE_CONFLICT_OR_LIMIT');
            }
            return json({ success: true });
        case '/api/devices/delete':
            await store.removeDevice(identity.uid, deviceToken(input.token));
            return json({ success: true });
        default: throw new HttpError(404, 'NOT_FOUND');
    }
}
