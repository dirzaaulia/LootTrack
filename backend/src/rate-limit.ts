export class RateLimit {
    private readonly windows = new Map<string, { count: number; until: number }>();
    private readonly maximum: number;
    constructor(maximum: number) { this.maximum = maximum; }
    take(key: string, now = Date.now()): boolean {
        for (const [id, window] of this.windows) if (window.until <= now) this.windows.delete(id);
        const window = this.windows.get(key);
        if (window) {
            if (window.count >= this.maximum) return false;
            window.count++;
            return true;
        }
        if (this.windows.size >= 4096) return false;
        this.windows.set(key, { count: 1, until: now + 60_000 });
        return true;
    }
}
