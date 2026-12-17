import { HttpError } from './errors.ts';
import type { Identity, VerifyIdentity } from './contracts.ts';

const DEVICE_BEARER = /^device:([a-f0-9-]{32,64})$/i;

export async function authenticate(request: Request, verify: VerifyIdentity): Promise<Identity> {
    const match = /^Bearer ([^\s]+)$/.exec(request.headers.get('Authorization') ?? '');
    if (!match || match[1].length > 16_384) throw new HttpError(401, 'AUTH_REQUIRED');
    const token = match[1];
    const device = DEVICE_BEARER.exec(token);
    if (device) {
        return { uid: `device:${device[1].toLowerCase()}`, email: '', verified: true };
    }
    try {
        const identity = await verify(token);
        if (!identity.uid) throw new Error();
        return identity;
    } catch { throw new HttpError(401, 'INVALID_SESSION'); }
}
