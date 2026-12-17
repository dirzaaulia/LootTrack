package com.dirzaaulia.loottrack.ui.giveaways

import com.dirzaaulia.loottrack.model.Giveaway
import kotlin.math.roundToLong

private const val USD_MINOR_UNITS = 100
private const val MAX_PLATFORM_TAGS = 4

enum class GiveawayPlatformFilter {
    ALL,
    EPIC,
    STEAM,
    GOG_PRIME,
    DLC_LOOT,
    ;

    fun matches(giveaway: Giveaway): Boolean {
        val text = "${giveaway.platforms} ${giveaway.title}".lowercase()
        return when (this) {
            ALL -> true
            EPIC -> "epic" in text
            STEAM -> "steam" in text
            GOG_PRIME -> "gog" in text || "prime" in text || "amazon" in text
            DLC_LOOT -> "dlc" in text || "pack" in text || "bundle" in text || "key" in text || "loot" in text
        }
    }
}

data class GiveawaysUiState(
    val giveaways: List<Giveaway> = emptyList(),
    val selectedFilter: GiveawayPlatformFilter = GiveawayPlatformFilter.ALL,
    val isLoading: Boolean = true,
    val refreshFailed: Boolean = false,
    val isPushEnabled: Boolean = false,
    val isPushSupported: Boolean = false,
) {
    val filteredGiveaways: List<Giveaway> get() = giveaways.filter { selectedFilter.matches(it) }
    val availableWorthUsd: Double get() = giveaways.mapNotNull { it.worthUsd }.sum()
}

sealed interface GiveawaysUiAction {
    data object Refresh : GiveawaysUiAction
    data class Claim(val giveaway: Giveaway) : GiveawaysUiAction
    data class SelectFilter(val filter: GiveawayPlatformFilter) : GiveawaysUiAction
    data class TogglePushAlerts(val enabled: Boolean) : GiveawaysUiAction
    data object Attribution : GiveawaysUiAction
}

sealed interface GiveawaysUiEffect {
    data class OpenUrl(val url: String) : GiveawaysUiEffect
}

internal fun formatUsdAmount(amount: Double): String =
    ((amount * USD_MINOR_UNITS).roundToLong() / USD_MINOR_UNITS.toDouble()).toString()

internal fun Giveaway.formattedWorth(): String? = worthUsd?.takeIf { it > 0.0 }?.let { "$${formatUsdAmount(it)}" }

internal fun Giveaway.primaryPlatform(): String =
    platforms.split(',').map { it.trim() }.firstOrNull { it.isNotEmpty() } ?: platforms

internal fun Giveaway.platformTags(): List<String> =
    platforms.split(',').map { it.trim() }.filter { it.isNotEmpty() }.take(MAX_PLATFORM_TAGS)
