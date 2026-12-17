package com.dirzaaulia.loottrack.ui.info

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dirzaaulia.loottrack.ui.deals.DealsLayoutTokens
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.info_developer
import loottrack.shared.generated.resources.info_developer_title
import loottrack.shared.generated.resources.info_legal_title
import loottrack.shared.generated.resources.info_support_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun InfoScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = InfoTokens.padding,
            top = InfoTokens.padding,
            end = InfoTokens.padding,
            bottom = DealsLayoutTokens.bottomClearance,
        ),
        verticalArrangement = Arrangement.spacedBy(InfoTokens.spacing),
    ) {
        item("header") { InfoHeader() }
        item("sources") { InfoAttribution() }
        item("developer") {
            InfoSection(stringResource(Res.string.info_developer_title)) {
                InfoBody(stringResource(Res.string.info_developer))
            }
        }
        item("support") {
            InfoSection(stringResource(Res.string.info_support_title)) { InfoSupportLinks() }
        }
        item("legal") {
            InfoSection(stringResource(Res.string.info_legal_title)) { InfoPrivacyLink() }
        }
    }
}
