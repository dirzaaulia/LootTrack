export interface AffiliateConfig {
    cjPublisherId?: string;
    cjFanaticalAid?: string;
    cjGmgAid?: string;
    impactHumbleMemberId?: string;
    impactHumbleCampaignId?: string;
    epicCreatorTag?: string;
}

export function loadAffiliateConfig(env = process.env): AffiliateConfig {
    return {
        cjPublisherId: env.AFFILIATE_CJ_PID?.trim() || undefined,
        cjFanaticalAid: env.AFFILIATE_CJ_FANATICAL_AID?.trim() || undefined,
        cjGmgAid: env.AFFILIATE_CJ_GMG_AID?.trim() || undefined,
        impactHumbleMemberId: env.AFFILIATE_IMPACT_HUMBLE_MEMBER_ID?.trim() || undefined,
        impactHumbleCampaignId: env.AFFILIATE_IMPACT_HUMBLE_CAMPAIGN_ID?.trim() || undefined,
        epicCreatorTag: env.AFFILIATE_EPIC_CREATOR_TAG?.trim() || undefined,
    };
}

export function resolveAffiliateUrl(
    targetUrl: string,
    storeId?: string,
    config?: AffiliateConfig,
): string {
    let parsed: URL;
    try {
        parsed = new URL(targetUrl);
    } catch {
        return targetUrl;
    }

    const host = parsed.hostname.toLowerCase();

    // Fanatical -> CJ Affiliate
    if ((host.includes('fanatical.com') || storeId === '15' || storeId === 'fanatical') &&
        config?.cjPublisherId && config?.cjFanaticalAid) {
        return `https://www.anrdoezrs.net/click-${config.cjPublisherId}-${config.cjFanaticalAid}?url=${encodeURIComponent(targetUrl)}`;
    }

    // Green Man Gaming -> CJ Affiliate
    if ((host.includes('greenmangaming.com') || storeId === '3' || storeId === 'greenmangaming') &&
        config?.cjPublisherId && config?.cjGmgAid) {
        return `https://www.anrdoezrs.net/click-${config.cjPublisherId}-${config.cjGmgAid}?url=${encodeURIComponent(targetUrl)}`;
    }

    // Humble Bundle -> Impact.com
    if ((host.includes('humblebundle.com') || storeId === '11' || storeId === 'humble') &&
        config?.impactHumbleMemberId) {
        const campaign = config.impactHumbleCampaignId ?? 'default';
        return `https://humblebundle.sjv.io/c/${config.impactHumbleMemberId}/${campaign}/loottrack?u=${encodeURIComponent(targetUrl)}`;
    }

    // Epic Games Store -> Creator Tag
    if ((host.includes('epicgames.com') || storeId === '25' || storeId === 'epic') &&
        config?.epicCreatorTag) {
        parsed.searchParams.set('epic_creator_id', config.epicCreatorTag);
        return parsed.toString();
    }

    // MacGameStore & WinGameStore -> partner param
    if (host.includes('macgamestore.com') || storeId === 'macgamestore' ||
        host.includes('wingamestore.com') || storeId === 'wingamestore') {
        parsed.searchParams.set('partner', 'loottrack');
        return parsed.toString();
    }

    // IndieGala -> ref param
    if (host.includes('indiegala.com') || storeId === 'indiegala') {
        parsed.searchParams.set('ref', 'loottrack');
        return parsed.toString();
    }

    // GamersGate -> caff param
    if (host.includes('gamersgate.com') || storeId === 'gamersgate') {
        parsed.searchParams.set('caff', 'loottrack');
        return parsed.toString();
    }

    // GOG -> pp param
    if (host.includes('gog.com') || storeId === 'gog') {
        parsed.searchParams.set('pp', 'loottrack');
        return parsed.toString();
    }

    // Amazon / Prime Gaming -> tag param
    if (host.includes('amazon.com') || storeId === 'prime') {
        parsed.searchParams.set('tag', 'loottrack-20');
        return parsed.toString();
    }

    return targetUrl;
}

