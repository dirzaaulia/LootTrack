interface Claims {
    uid: string;
    steam_id?: unknown;
    firebase?: { sign_in_provider?: string };
}

export function verifiedGuestIdentity(claims: Claims): boolean {
    return claims.uid.length > 0 && claims.firebase?.sign_in_provider === 'anonymous';
}

export function verifiedSteamIdentity(claims: Claims): boolean {
    return claims.firebase?.sign_in_provider === 'custom' &&
        typeof claims.steam_id === 'string' && /^[0-9]{17}$/.test(claims.steam_id) &&
        claims.uid === 'steam:' + claims.steam_id;
}
