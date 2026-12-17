import { HttpError } from './errors.ts';
import type { AlertInput } from './contracts.ts';

export function gameId(value: unknown): string {
    if (typeof value !== 'string' || !/^[0-9]{1,20}$/.test(value)) throw new HttpError(400, 'INVALID_GAME');
    return value;
}
export function cents(value: unknown): number | null {
    if (typeof value !== 'string' || !/^[0-9]+(?:\.[0-9]{1,2})?$/.test(value)) return null;
    const [whole, fraction = ''] = value.split('.');
    const amount = Number(whole) * 100 + Number(fraction.padEnd(2, '0'));
    return Number.isSafeInteger(amount) && amount <= 100_000_000 ? amount : null;
}
export function alertInput(body: Record<string, unknown>): AlertInput {
    const targetCents = cents(body.targetPriceUsd);
    if (targetCents === null) throw new HttpError(400, 'INVALID_PRICE');
    return { gameId: gameId(body.gameId), targetCents };
}
export function deviceToken(value: unknown): string {
    if (typeof value !== 'string' || value.length < 20 || value.length > 4096 || /\s/.test(value)) {
        throw new HttpError(400, 'INVALID_DEVICE');
    }
    return value;
}
export async function body(request: Request): Promise<Record<string, unknown>> {
    try {
        const text = await request.text();
        if (!text) throw new Error('EMPTY_BODY');
        const value: unknown = JSON.parse(text);
        if (!value || typeof value !== 'object' || Array.isArray(value)) throw new Error('NOT_AN_OBJECT');
        return value as Record<string, unknown>;
    } catch (err) {
        console.error('[LootTrack Validation] Body parse error:', (err as Error).message);
        throw new HttpError(400, 'INVALID_JSON');
    }
}
