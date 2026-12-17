export interface PriceOffer { cents: number; price: string; dealId: string; title: string }

export async function fetchUniversalPrice(
    pool: { query: (q: string, params: unknown[]) => Promise<{ rows: Array<{ deal_id: string; sale_cents: string; title: string; store_name: string }> }> },
    id: string,
    signal?: AbortSignal,
): Promise<PriceOffer | null> {
    if (signal?.aborted) return null;
    try {
        const res = await pool.query(
            `SELECT d.deal_id, d.sale_cents, g.title, d.store_name
             FROM loottrack_deals d
             JOIN loottrack_games g ON d.game_id = g.id
             WHERE d.game_id = $1 OR g.steam_app_id::text = $1
             ORDER BY d.sale_cents ASC
             LIMIT 1`,
            [id],
        );
        if (res.rows.length > 0) {
            const row = res.rows[0];
            const centsVal = Number(row.sale_cents);
            return {
                cents: centsVal,
                price: (centsVal / 100).toFixed(2),
                dealId: row.deal_id,
                title: `${row.title} (${row.store_name})`,
            };
        }
    } catch {
        // Query failed or table lock
    }

    return null;
}


