package com.dirzaaulia.loottrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.dirzaaulia.loottrack.model.AppCurrency
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.app_name
import loottrack.shared.generated.resources.currency_select
import loottrack.shared.generated.resources.search_hint
import org.jetbrains.compose.resources.stringResource

@Composable
fun DesktopTopNavBar(
    selectedNavIndex: Int,
    searchQuery: String,
    selectedCurrency: AppCurrency,
    onSearchQueryChange: (String) -> Unit,
    onSelectNavIndex: (Int) -> Unit,
    onOpenCurrencySheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(
                horizontal = NavigationTokens.horizontalPadding,
                vertical = NavigationTokens.verticalPadding,
            ),
            horizontalArrangement = Arrangement.spacedBy(NavigationTokens.spacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(Res.string.app_name), style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                label = { Text(stringResource(Res.string.search_hint)) },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            LootTrackNavigationTabs(
                selectedNavIndex,
                onSelectNavIndex,
                Modifier.width(NavigationTokens.desktopTabsWidth),
            )
            TextButton(onClick = onOpenCurrencySheet) {
                Text(stringResource(Res.string.currency_select, selectedCurrency.code.uppercase()))
            }
        }
    }
}
