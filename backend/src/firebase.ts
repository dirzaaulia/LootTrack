import { applicationDefault, initializeApp } from 'firebase-admin/app';
import { getAuth } from 'firebase-admin/auth';
import { getMessaging } from 'firebase-admin/messaging';
import { verifiedGuestIdentity, verifiedSteamIdentity } from './steam-identity.ts';
import type { SendPush, SendTopicPush, VerifyIdentity } from './contracts.ts';

export function firebaseServices(projectId: string): {
    verify: VerifyIdentity;
    send: SendPush;
    sendTopic: SendTopicPush;
    mintSteam: (id: string) => Promise<string>;
} {
    const app = initializeApp({ projectId, credential: applicationDefault() });
    return {
        mintSteam: (id) => {
            if (!/^[0-9]{17}$/.test(id)) throw new Error('Invalid Steam identity');
            return getAuth(app).createCustomToken('steam:' + id, { steam_id: id });
        },
        verify: async (token) => {
            const decoded = await getAuth(app).verifyIdToken(token, true);
            const steam = verifiedSteamIdentity(decoded);
            const guest = verifiedGuestIdentity(decoded);
            return {
                uid: decoded.uid, email: decoded.email ?? '',
                verified: guest || steam || decoded.email_verified === true,
            };
        },
        send: async (tokens, uid, title, price, dealId, tag) => {
            const result = await getMessaging(app).sendEachForMulticast({
                tokens,
                data: { kind: 'price_drop', uid, eventId: tag, title, priceUsd: price, dealId },
                android: { priority: 'normal', ttl: 3_600_000 },
            });
            return result.responses.map((item) => ({
                success: item.success,
                invalidToken: item.error?.code === 'messaging/registration-token-not-registered' ||
                    item.error?.code === 'messaging/invalid-registration-token',
            }));
        },
        sendTopic: async (topic, title, body, data) => {
            try {
                await getMessaging(app).send({
                    topic,
                    notification: { title, body },
                    data: data ?? {},
                    android: { priority: 'high', ttl: 86_400_000 },
                });
                return true;
            } catch (error) {
                console.error(`[LootTrack Push] Failed to broadcast to topic ${topic}:`, error);
                return false;
            }
        },
    };
}
