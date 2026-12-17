export interface Identity { uid: string; email: string; verified: boolean }
export interface AlertInput { gameId: string; targetCents: number }
export interface PriceAlert extends AlertInput { id: string; uid: string; revision: number }
export interface Device { hash: string; token: string }
export interface AlertStore {
    ready(): Promise<void>;
    register(identity: Identity, alert: AlertInput): Promise<boolean>;
    remove(uid: string, gameId: string): Promise<void>;
    registerDevice(uid: string, token: string): Promise<boolean>;
    removeDevice(uid: string, token: string): Promise<void>;
    due(): Promise<PriceAlert[]>;
    current(alert: PriceAlert): Promise<boolean>;
    pendingDevices(alert: PriceAlert): Promise<Device[]>;
    delivered(alert: PriceAlert, hash: string): Promise<void>;
    invalidDevice(uid: string, hash: string): Promise<void>;
    complete(alert: PriceAlert): Promise<void>;
}
export interface PushResult { success: boolean; invalidToken: boolean }
export type SendPush = (
    tokens: string[], uid: string, title: string, price: string, dealId: string, tag: string,
) => Promise<PushResult[]>;
export type SendTopicPush = (
    topic: string, title: string, body: string, data?: Record<string, string>,
) => Promise<boolean>;
export type VerifyIdentity = (token: string) => Promise<Identity>;
