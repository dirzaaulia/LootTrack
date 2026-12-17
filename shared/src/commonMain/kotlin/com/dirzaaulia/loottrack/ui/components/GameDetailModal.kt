package com.dirzaaulia.loottrack.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.ui.deals.components.dealClaimUrl
import com.dirzaaulia.loottrack.ui.detail.GameDetailEffect
import com.dirzaaulia.loottrack.utils.openUrl
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GameDetailModalEffects(
    effects: Flow<GameDetailEffect>,
    deal: CheapSharkDeal,
    sheet: SheetState,
    sideSheet: Boolean,
    onDismiss: () -> Unit,
    onAlert: (CheapSharkDeal) -> Unit,
    onShare: () -> Unit,
) {
    val dismiss by rememberUpdatedState(onDismiss)
    val alert by rememberUpdatedState(onAlert)
    val share by rememberUpdatedState(onShare)
    LaunchedEffect(effects, deal, sheet, sideSheet) {
        effects.collect { effect ->
            when (effect) {
                is GameDetailEffect.Claim ->
                    openUrl(dealClaimUrl(effect.dealId))

                GameDetailEffect.Share -> share()

                GameDetailEffect.Dismiss, GameDetailEffect.SetAlert -> {
                    if (!sideSheet) sheet.hide()
                    dismiss()
                    if (effect == GameDetailEffect.SetAlert) alert(deal)
                }
            }
        }
    }
}
