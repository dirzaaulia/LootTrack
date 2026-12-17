export interface GameRecord {
    id: string;
    title: string;
    cleanTitle: string;
    steamAppId?: number | null;
    epicSlug?: string | null;
    gogId?: string | null;
    headerImage?: string | null;
    bannerImage?: string | null;
    releaseDate?: string | null;
    steamDeckStatus: string;
    genres?: string[];
    publisher?: string | null;
    developer?: string | null;
    metacriticScore?: number | null;
    createdAt?: string;
    updatedAt?: string;
}

export interface DealRecord {
    id?: string;
    gameId: string;
    storeId: string;
    storeName: string;
    dealId: string;
    regularCents: number;
    saleCents: number;
    discountPercent: number;
    dealScore: number;
    dealUrl: string;
    voucherCode?: string | null;
    steamRatingPercent?: number | null;
    steamRatingText?: string | null;
    isAllTimeLow: boolean;
    isCheaperThanSteam: boolean;
    steamSavingsCents: number;
    expiresAt?: Date | null;
    regionalPrices?: Record<string, { regularCents: number; saleCents: number }>;
    drmNotice?: string | null;
    platforms?: string | null;
}

export interface FreebieRecord {
    id?: string;
    gameId?: string | null;
    title: string;
    storeId: string;
    storeName: string;
    giveawayUrl: string;
    bannerImage?: string | null;
    worthCents: number;
    freebieType: string;
    platforms: string;
    instructions?: string | null;
    startsAt: Date;
    endsAt?: Date | null;
    isActive: boolean;
    description?: string | null;
    claimType?: string;
}

export interface GuestSubscription {
    tokenHash: string;
    token: string;
    freebiesEnabled: boolean;
    weeklyAtlEnabled: boolean;
}

export interface DealsFilterOptions {
    limit?: number;
    offset?: number;
    minDiscount?: number;
    maxPrice?: number;
    atlOnly?: boolean;
    storeId?: string;
    genre?: string;
    platform?: string;
    drm?: string;
    search?: string;
    sortBy?: 'score' | 'discount' | 'price_asc' | 'price_desc' | 'metacritic';
}

export interface StoreSummary {
    storeId: string;
    storeName: string;
    dealCount: number;
    freebieCount: number;
}

export interface PurgeResult {
    dealsDeleted: number;
    freebiesDeleted: number;
    historyDeleted: number;
}

export interface PriceHistoryPoint {
    recordedAt: string;
    storeId: string;
    storeName?: string;
    priceCents: number;
}

export interface IngestionRunRecord {
    storeId: string;
    storeName: string;
    status: 'ok' | 'error' | 'skipped';
    ingestedCount: number;
    atlCount: number;
    durationMs: number;
    errorMessage?: string | null;
    finishedAt?: string;
}

export interface CatalogStore {
    upsertGame(game: Omit<GameRecord, 'id' | 'createdAt' | 'updatedAt'>): Promise<string>;
    upsertDeal(deal: DealRecord): Promise<void>;
    upsertFreebie(freebie: FreebieRecord): Promise<{ isNew: boolean }>;
    getActiveFreebies(): Promise<FreebieRecord[]>;
    getTopDeals(options?: DealsFilterOptions): Promise<Array<DealRecord & {
        gameTitle: string;
        bannerImage?: string | null;
        genres?: string[];
        publisher?: string | null;
        developer?: string | null;
        metacriticScore?: number | null;
    }>>;
    getGameDeals(gameId: string): Promise<DealRecord[]>;
    getDealByDealId(dealId: string): Promise<{ dealUrl: string; storeId: string } | null>;
    getGamePriceHistory(gameId: string): Promise<PriceHistoryPoint[]>;
    getStoreSummaries(): Promise<StoreSummary[]>;
    recordPriceObservation(gameId: string, storeId: string, priceCents: number): Promise<boolean>;
    registerGuestSubscription(sub: GuestSubscription): Promise<boolean>;
    removeGuestSubscription(tokenHash: string): Promise<void>;
    purgeExpiredData(staleHours?: number, historyRetentionDays?: number): Promise<PurgeResult>;
    recordIngestionRun(run: Omit<IngestionRunRecord, 'finishedAt'>): Promise<void>;
    getLatestIngestionRuns(): Promise<IngestionRunRecord[]>;
    getGamesNeedingEnrichment(limit?: number): Promise<Array<{ id: string; steamAppId: number }>>;
    updateGameEnrichment(gameId: string, enriched: Partial<GameRecord>): Promise<void>;
}

