import { HttpError } from './errors.ts';

const endpoint = 'https://steamcommunity.com/openid/login';
const namespace = 'http://specs.openid.net/auth/2.0';

export function steamLoginUrl(returnTo: string, realm: string): string {
    const url = new URL(endpoint);
    url.search = new URLSearchParams({
        'openid.ns': namespace, 'openid.mode': 'checkid_setup',
        'openid.return_to': returnTo, 'openid.realm': realm,
        'openid.identity': 'http://specs.openid.net/auth/2.0/identifier_select',
        'openid.claimed_id': 'http://specs.openid.net/auth/2.0/identifier_select',
    }).toString();
    return url.href;
}

export async function verifySteam(
    params: URLSearchParams, returnTo: string, fetcher: typeof fetch = fetch, now = Date.now(),
): Promise<string> {
    const get = (name: string) => params.get('openid.' + name);
    const claimed = get('claimed_id') ?? '';
    const match = /^https:\/\/steamcommunity\.com\/openid\/id\/([0-9]{17})$/.exec(claimed);
    const signed = new Set((get('signed') ?? '').split(','));
    const required = ['op_endpoint', 'claimed_id', 'identity', 'return_to', 'response_nonce', 'assoc_handle'];
    const nonceTime = Date.parse((get('response_nonce') ?? '').slice(0, 20));
    const duplicates = [...params.keys()].some((key) => params.getAll(key).length !== 1);
    if (duplicates || !match || get('identity') !== claimed || get('ns') !== namespace ||
        get('mode') !== 'id_res' || get('op_endpoint') !== endpoint || get('return_to') !== returnTo ||
        required.some((field) => !signed.has(field)) || !Number.isFinite(nonceTime) ||
        now - nonceTime > 300_000 || nonceTime - now > 30_000) {
        throw new HttpError(401, 'STEAM_IDENTITY_INVALID');
    }
    const body = new URLSearchParams();
    for (const [key, value] of params) if (key.startsWith('openid.')) body.set(key, value);
    body.set('openid.mode', 'check_authentication');
    const response = await fetcher(endpoint, {
        method: 'POST', body, redirect: 'manual', signal: AbortSignal.timeout(10_000),
    });
    if (!response.ok || Number(response.headers.get('content-length') ?? 0) > 16_384) {
        await response.body?.cancel();
        throw new HttpError(401, 'STEAM_IDENTITY_INVALID');
    }
    const result = await response.text();
    if (result.length > 16_384 || !result.split(/\r?\n/).includes('is_valid:true')) {
        throw new HttpError(401, 'STEAM_IDENTITY_INVALID');
    }
    return match[1];
}
