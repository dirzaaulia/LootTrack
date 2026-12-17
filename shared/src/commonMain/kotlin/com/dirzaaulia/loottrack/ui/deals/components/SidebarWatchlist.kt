package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import com.dirzaaulia.loottrack.model.SavedAlert
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.watchlist_count
import org.jetbrains.compose.resources.pluralStringResource

private const val SIDEBAR_PREVIEW_LIMIT = 3

@Composable
internal fun SidebarWatchlist(
    alerts: List<SavedAlert>,
    formatPrice: (String) -> String,
    onDelete: (SavedAlert) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(DealPanelTokens.compactSpacing)) {
        Text(
            pluralStringResource(Res.plurals.watchlist_count, alerts.size, alerts.size),
            style = MaterialTheme.typography.titleSmall,
        )
        alerts.take(SIDEBAR_PREVIEW_LIMIT).forEach { alert ->
            key(alert.gameId) { SavedAlertCard(alert, formatPrice, onDelete, showEmail = false) }
        }
    }
}
