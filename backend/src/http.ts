import { createServer } from 'node:http';
import type { IncomingMessage, ServerResponse } from 'node:http';
import { HttpError, json } from './errors.ts';

const MAX_BODY_BYTES = 8192;
export function httpServer(handler: (request: Request) => Promise<Response>) {
    const server = createServer(async (incoming, outgoing) => {
        try {
            const response = await handler(await webRequest(incoming));
            await writeResponse(response, outgoing);
        } catch (error) {
            const known = error instanceof HttpError;
            await writeResponse(json({ success: false }, known ? error.status : 503), outgoing);
        }
    });
    server.requestTimeout = 15_000;
    server.headersTimeout = 10_000;
    server.keepAliveTimeout = 5_000;
    server.maxConnections = 64;
    return server;
}
async function webRequest(incoming: IncomingMessage): Promise<Request> {
    const headers = new Headers();
    for (const [name, value] of Object.entries(incoming.headers)) {
        if (value !== undefined) headers.set(name, Array.isArray(value) ? value.join(',') : value);
    }
    if (Number(headers.get('content-length') ?? '0') > MAX_BODY_BYTES) throw new HttpError(413, 'BODY_TOO_LARGE');
    const chunks: Buffer[] = [];
    let size = 0;
    for await (const chunk of incoming) {
        size += chunk.length;
        if (size > MAX_BODY_BYTES) throw new HttpError(413, 'BODY_TOO_LARGE');
        chunks.push(Buffer.from(chunk));
    }
    const method = incoming.method ?? 'GET';
    const bodyData = method === 'GET' || method === 'HEAD' || chunks.length === 0
        ? undefined
        : Buffer.concat(chunks).toString('utf8');
    return new Request('http://loottrack' + (incoming.url ?? '/'), {
        method, headers, body: bodyData,
    });
}
async function writeResponse(response: Response, outgoing: ServerResponse): Promise<void> {
    if (outgoing.destroyed) return;
    outgoing.writeHead(response.status, Object.fromEntries(response.headers));
    outgoing.end(Buffer.from(await response.arrayBuffer()));
}
