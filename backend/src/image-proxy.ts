import { isIP } from 'node:net';
import { HttpError } from './errors.ts';

const MAX_IMAGE_BYTES = 5 * 1024 * 1024;
const FETCH_TIMEOUT_MS = 12_000;
const MAX_REDIRECTS = 3;
const MAX_URL_LENGTH = 2048;

const EXACT_ALLOWED_HOSTS = new Set([
    'img-prod-cms-rt-microsoft-com.akamaized.net',
    'fanatical.imgix.net',
]);

const ALLOWED_HOST_SUFFIXES = [
    'steamstatic.com',
    'steampowered.com',
    'akamaihd.net',
    'gog-statics.com',
    'epicgames.com',
    'unrealengine.com',
    'humblebundle.com',
    'fanatical.com',
    's-microsoft.com',
    'xboxlive.com',
    'itch.zone',
    'itch.io',
    'playstation.com',
    'playstation.net',
    'ubisoft.com',
    'ubi.com',
    'indiegalacdn.com',
    'indiegala.com',
    'greenmangaming.com',
    'gamersgate.com',
    'gamesplanet.com',
    'nintendo.com',
    'nintendo-europe.com',
    'nintendo.net',
    'wingamestore.com',
    'macgamestore.com',
    'gamerpower.com',
    'cheapshark.com',
];

function isAllowedHost(hostname: string): boolean {
    const normalized = hostname.toLowerCase().replace(/\.$/, '');
    if (!normalized || isIP(normalized) !== 0) return false;
    if (EXACT_ALLOWED_HOSTS.has(normalized)) return true;
    return ALLOWED_HOST_SUFFIXES.some(
        (suffix) => normalized === suffix || normalized.endsWith(`.${suffix}`),
    );
}

function validateUpstreamUrl(rawUrl: string): URL {
    if (!rawUrl || rawUrl.length > MAX_URL_LENGTH) {
        throw new HttpError(400, 'INVALID_IMAGE_URL');
    }
    let parsed: URL;
    try {
        parsed = new URL(rawUrl);
    } catch {
        throw new HttpError(400, 'INVALID_IMAGE_URL');
    }
    if (parsed.protocol !== 'https:' || parsed.username || parsed.password || parsed.port) {
        throw new HttpError(403, 'IMAGE_HOST_NOT_ALLOWED');
    }
    if (!isAllowedHost(parsed.hostname)) {
        throw new HttpError(403, 'IMAGE_HOST_NOT_ALLOWED');
    }
    return parsed;
}

async function fetchUpstreamImage(initialUrl: URL, method: 'GET' | 'HEAD'): Promise<Response> {
    let currentUrl = initialUrl;
    for (let attempt = 0; attempt <= MAX_REDIRECTS; attempt++) {
        let upstream: Response;
        try {
            upstream = await fetch(currentUrl.toString(), {
                method,
                redirect: 'manual',
                signal: AbortSignal.timeout(FETCH_TIMEOUT_MS),
                headers: {
                    Accept: 'image/avif,image/webp,image/png,image/jpeg,image/*;q=0.8,*/*;q=0.5',
                    'User-Agent': 'Mozilla/5.0 (compatible; LootTrackImageProxy/1.0)',
                },
            });
        } catch {
            throw new HttpError(502, 'IMAGE_UPSTREAM_FAILED');
        }

        if (upstream.status >= 300 && upstream.status < 400) {
            const location = upstream.headers.get('location');
            if (!location || attempt === MAX_REDIRECTS) {
                throw new HttpError(502, 'IMAGE_REDIRECT_FAILED');
            }
            let nextUrl: URL;
            try {
                nextUrl = new URL(location, currentUrl);
            } catch {
                throw new HttpError(403, 'IMAGE_HOST_NOT_ALLOWED');
            }
            currentUrl = validateUpstreamUrl(nextUrl.toString());
            continue;
        }

        return upstream;
    }
    throw new HttpError(502, 'IMAGE_REDIRECT_FAILED');
}

async function readBoundedBytes(response: Response): Promise<ArrayBuffer> {
    const contentLengthHeader = response.headers.get('content-length');
    if (contentLengthHeader) {
        const declared = Number(contentLengthHeader);
        if (Number.isFinite(declared) && declared > MAX_IMAGE_BYTES) {
            throw new HttpError(413, 'IMAGE_TOO_LARGE');
        }
    }

    if (!response.body) {
        const buffer = await response.arrayBuffer();
        if (buffer.byteLength > MAX_IMAGE_BYTES) {
            throw new HttpError(413, 'IMAGE_TOO_LARGE');
        }
        return buffer;
    }

    const reader = response.body.getReader();
    const chunks: Uint8Array[] = [];
    let totalBytes = 0;

    try {
        while (true) {
            const { done, value } = await reader.read();
            if (done) break;
            if (!value || value.byteLength === 0) continue;
            totalBytes += value.byteLength;
            if (totalBytes > MAX_IMAGE_BYTES) {
                await reader.cancel();
                throw new HttpError(413, 'IMAGE_TOO_LARGE');
            }
            chunks.push(value);
        }
    } finally {
        reader.releaseLock();
    }

    const merged = new Uint8Array(totalBytes);
    let offset = 0;
    for (const chunk of chunks) {
        merged.set(chunk, offset);
        offset += chunk.byteLength;
    }
    return merged.buffer;
}

export async function handleImageProxy(request: Request): Promise<Response> {
    const reqUrl = new URL(request.url);
    const rawTarget = reqUrl.searchParams.get('url')?.trim() ?? '';
    const targetUrl = validateUpstreamUrl(rawTarget);
    const method = request.method === 'HEAD' ? 'HEAD' : 'GET';

    const upstream = await fetchUpstreamImage(targetUrl, method);
    if (!upstream.ok) {
        throw new HttpError(upstream.status === 404 ? 404 : 502, 'IMAGE_UPSTREAM_STATUS');
    }

    const rawContentType = upstream.headers.get('content-type') ?? '';
    const contentType = rawContentType.split(';')[0]?.trim().toLowerCase() ?? '';
    if (!contentType.startsWith('image/')) {
        throw new HttpError(502, 'IMAGE_INVALID_CONTENT_TYPE');
    }

    const headers = {
        'Content-Type': contentType,
        'Cache-Control': 'public, max-age=604800, stale-while-revalidate=86400',
        'Access-Control-Allow-Origin': '*',
        'Cross-Origin-Resource-Policy': 'cross-origin',
        'X-Content-Type-Options': 'nosniff',
    };

    if (method === 'HEAD') {
        return new Response(null, { status: 200, headers });
    }

    const bytes = await readBoundedBytes(upstream);
    return new Response(bytes, { status: 200, headers });
}
