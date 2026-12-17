package com.dirzaaulia.loottrack.ui.info

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.info_app_name
import loottrack.shared.generated.resources.info_cheapshark
import loottrack.shared.generated.resources.info_currency
import loottrack.shared.generated.resources.info_gamerpower
import loottrack.shared.generated.resources.info_history
import loottrack.shared.generated.resources.info_sources_title
import loottrack.shared.generated.resources.info_tagline
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun InfoHeader(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(
            Modifier.padding(InfoTokens.padding),
            verticalArrangement = Arrangement.spacedBy(InfoTokens.spacing),
        ) {
            Text(stringResource(Res.string.info_app_name), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(Res.string.info_tagline), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
internal fun InfoAttribution(modifier: Modifier = Modifier) {
    InfoSection(stringResource(Res.string.info_sources_title), modifier) {
        InfoBody(stringResource(Res.string.info_cheapshark))
        InfoBody(stringResource(Res.string.info_gamerpower))
        InfoBody(stringResource(Res.string.info_currency))
        InfoBody(stringResource(Res.string.info_history))
    }
}

@Composable
internal fun InfoSection(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(InfoTokens.padding),
            verticalArrangement = Arrangement.spacedBy(InfoTokens.spacing),
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}

@Composable
internal fun InfoBody(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
