package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.ui.components.isAdsDisabledGlobal

@Composable
fun HeroCarousel(
    featuredDeal: CheapSharkDeal,
    formattedSalePrice: String,
    formattedNormalPrice: String,
    isAlertSet: Boolean,
    onOpenAlertModal: (CheapSharkDeal) -> Unit,
    modifier: Modifier = Modifier,
) {
    var page by remember { mutableIntStateOf(0) }
    val adsEnabled = !isAdsDisabledGlobal
    HeroRotation(
        enabled = adsEnabled,
        playing = true,
        onAdvance = { page = 1 - page },
        onDisable = { page = 0 },
    )
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(DealCardTokens.compactSpacing)) {
        HeroPages(
            if (adsEnabled) page else 0,
            featuredDeal,
            formattedSalePrice,
            formattedNormalPrice,
            isAlertSet,
            onOpenAlertModal,
        )
        if (adsEnabled) {
            HeroCarouselControls(
                page = page,
                onSelect = { page = it },
            )
        }
    }
}

@Composable
private fun HeroPages(
    page: Int,
    deal: CheapSharkDeal,
    sale: String,
    regular: String,
    isAlertSet: Boolean,
    onAlert: (CheapSharkDeal) -> Unit,
) {
    AnimatedContent(
        targetState = page,
        label = "featured deal carousel",
        transitionSpec = {
            val enter = tween<Float>(DealCardTokens.CAROUSEL_ENTER_MS, easing = LinearOutSlowInEasing)
            (fadeIn(enter) + scaleIn(enter, initialScale = DealCardTokens.CAROUSEL_START_SCALE)) togetherWith
                fadeOut(tween(DealCardTokens.CAROUSEL_EXIT_MS))
        },
    ) { selected ->
        if (selected == 0) {
            AbstractFeaturedDropHero(deal, sale, regular, onAlert, isAlertSet = isAlertSet)
        } else {
            HeroAdCard()
        }
    }
}

@Composable
fun HeroAdCard(modifier: Modifier = Modifier) {
    HeroAdContent(modifier)
}
