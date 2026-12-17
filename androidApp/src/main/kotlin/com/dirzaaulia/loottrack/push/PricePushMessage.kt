package com.dirzaaulia.loottrack.push

internal data class PricePushMessage(
    val uid: String,
    val eventId: String,
    val title: String,
    val priceUsd: String,
    val dealId: String,
)

internal fun Map<String, String>.toPricePushMessage(): PricePushMessage? {
    if (get("kind") != "price_drop") return null
    val uid = get("uid")?.takeIf { it.isNotBlank() && it.length <= MAX_UID_LENGTH } ?: return null
    val event = get("eventId")?.takeIf { EVENT_PATTERN.matches(it) } ?: return null
    val title = get("title")?.takeIf { it.isNotBlank() }?.take(MAX_TITLE_LENGTH) ?: return null
    val price = get("priceUsd")?.takeIf { PRICE_PATTERN.matches(it) } ?: return null
    if (price.toDoubleOrNull()?.let { it.isFinite() && it <= MAX_PRICE_USD } != true) return null
    val deal = get("dealId")?.takeIf { it.isNotBlank() && it.encodeToByteArray().size <= MAX_DEAL_BYTES } ?: return null
    return PricePushMessage(uid, event, title, price, deal)
}

private const val MAX_UID_LENGTH = 128
private const val MAX_TITLE_LENGTH = 200
private const val MAX_DEAL_BYTES = 2_048
private const val MAX_PRICE_USD = 1_000_000
private val EVENT_PATTERN = Regex("[A-Za-z0-9-]{1,100}")
private val PRICE_PATTERN = Regex("[0-9]+(?:\\.[0-9]{1,2})?")
