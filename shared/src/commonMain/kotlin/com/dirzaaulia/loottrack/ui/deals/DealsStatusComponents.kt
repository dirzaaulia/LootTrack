package com.dirzaaulia.loottrack.ui.deals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.dirzaaulia.loottrack.viewmodel.DealsUiAction
import com.dirzaaulia.loottrack.viewmodel.DealsUiState
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.deals_cached
import loottrack.shared.generated.resources.deals_catalog
import loottrack.shared.generated.resources.deals_empty
import loottrack.shared.generated.resources.deals_error
import loottrack.shared.generated.resources.deals_items_count
import loottrack.shared.generated.resources.deals_loading
import loottrack.shared.generated.resources.deals_loading_more
import loottrack.shared.generated.resources.deals_page_error
import loottrack.shared.generated.resources.deals_retry
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DealsLoading() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealsLayoutTokens.medium, Alignment.CenterVertically),
    ) {
        CircularProgressIndicator()
        Text(stringResource(Res.string.deals_loading), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
internal fun DealsError(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(DealsLayoutTokens.large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealsLayoutTokens.medium, Alignment.CenterVertically),
    ) {
        Text(stringResource(Res.string.deals_error), color = MaterialTheme.colorScheme.error)
        Button(onClick = onRetry) { Text(stringResource(Res.string.deals_retry)) }
    }
}

@Composable
internal fun DealsEmpty() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(stringResource(Res.string.deals_empty), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
internal fun DealsGridFooter(state: DealsUiState, callbacks: DealsCallbacks) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(DealsLayoutTokens.medium),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealsLayoutTokens.small),
    ) {
        if (state.isLoadingNextPage) {
            CircularProgressIndicator()
            Text(stringResource(Res.string.deals_loading_more))
        }
        if (state.refreshFailed) {
            Text(stringResource(Res.string.deals_cached), style = MaterialTheme.typography.bodyMedium)
            Button(onClick = { callbacks.onAction(DealsUiAction.Refresh) }) {
                Text(stringResource(Res.string.deals_retry))
            }
        }
        if (state.pageLoadError) {
            Text(stringResource(Res.string.deals_page_error), color = MaterialTheme.colorScheme.error)
            Button(onClick = { callbacks.onAction(DealsUiAction.LoadMore) }) {
                Text(stringResource(Res.string.deals_retry))
            }
        }
    }
}

@Composable
internal fun DealsCatalogHeading(currencyCode: String, itemCount: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = DealsLayoutTokens.small),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.deals_catalog, currencyCode.uppercase()),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = pluralStringResource(Res.plurals.deals_items_count, itemCount, itemCount),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}
