package com.dirzaaulia.loottrack.ui.info

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dirzaaulia.loottrack.utils.openUrl
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.info_github
import loottrack.shared.generated.resources.info_github_url
import loottrack.shared.generated.resources.info_kofi
import loottrack.shared.generated.resources.info_kofi_url
import loottrack.shared.generated.resources.info_privacy
import loottrack.shared.generated.resources.info_privacy_url
import loottrack.shared.generated.resources.info_saweria
import loottrack.shared.generated.resources.info_saweria_url
import loottrack.shared.generated.resources.info_website
import loottrack.shared.generated.resources.info_website_url
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun InfoSupportLinks(modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(InfoTokens.spacing)) {
        InfoLink(stringResource(Res.string.info_website), stringResource(Res.string.info_website_url))
        InfoLink(stringResource(Res.string.info_kofi), stringResource(Res.string.info_kofi_url))
        InfoLink(stringResource(Res.string.info_saweria), stringResource(Res.string.info_saweria_url))
        InfoLink(stringResource(Res.string.info_github), stringResource(Res.string.info_github_url))
    }
}

@Composable
internal fun InfoPrivacyLink(modifier: Modifier = Modifier) {
    InfoLink(
        label = stringResource(Res.string.info_privacy),
        url = stringResource(Res.string.info_privacy_url),
        modifier = modifier,
    )
}

@Composable
private fun InfoLink(label: String, url: String, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = { openUrl(url) },
        modifier = modifier.fillMaxWidth().minimumInteractiveComponentSize(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(InfoTokens.linkSpacing)) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(url, style = MaterialTheme.typography.bodySmall)
        }
    }
}
