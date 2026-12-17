export class HttpError extends Error {
    readonly status: number;
    readonly code: string;
    constructor(status: number, code: string) {
        super(code);
        this.status = status;
        this.code = code;
    }
}
export function json(value: unknown, status = 200): Response {
    return Response.json(value, { status, headers: { 'Cache-Control': 'no-store' } });
}
export function redirect(url: string, status = 302): Response {
    return new Response(null, {
        status,
        headers: {
            Location: url,
            'Cache-Control': 'no-store',
        },
    });
}
