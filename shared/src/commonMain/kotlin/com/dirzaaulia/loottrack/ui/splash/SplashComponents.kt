package com.dirzaaulia.loottrack.ui.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.logo_vector
import loottrack.shared.generated.resources.splash_loading
import loottrack.shared.generated.resources.splash_tagline
import loottrack.shared.generated.resources.splash_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SplashContent(motion: SplashMotion, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(SplashTokens.padding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SplashLogo(motion)
            Spacer(Modifier.height(SplashTokens.titleSpacing))
            Text(
                stringResource(Res.string.splash_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(SplashTokens.spacing))
            Text(
                stringResource(Res.string.splash_tagline),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(SplashTokens.indicatorSpacing))
            SplashIndicator(motion)
        }
    }
}

@Composable
private fun SplashLogo(motion: SplashMotion, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(SplashTokens.logoSize), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(SplashTokens.glowSize).graphicsLayer {
                scaleX = motion.scale.value * SplashTokens.GLOW_SCALE
                scaleY = scaleX
                alpha = motion.glow.value * SplashTokens.GLOW_STRENGTH
            }.border(SplashTokens.border, MaterialTheme.colorScheme.primary),
        )
        Image(
            painter = painterResource(Res.drawable.logo_vector),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().graphicsLayer {
                rotationZ = motion.rotation.value
                scaleX = motion.scale.value
                scaleY = scaleX
                alpha = motion.alpha.value
            },
        )
    }
}

@Composable
private fun SplashIndicator(motion: SplashMotion, modifier: Modifier = Modifier) {
    val label = stringResource(Res.string.splash_loading)
    Row(
        modifier = modifier.semantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(SplashTokens.dotSpacing),
    ) {
        val colors = MaterialTheme.colorScheme
        Box(
            Modifier.size(SplashTokens.dotSize)
                .graphicsLayer { alpha = motion.alpha.value }.background(colors.primary),
        )
        Box(
            Modifier.size(SplashTokens.dotSize)
                .graphicsLayer { alpha = motion.glow.value }.background(colors.secondary),
        )
        Box(
            Modifier.size(SplashTokens.dotSize)
                .graphicsLayer { alpha = motion.alpha.value }.background(colors.tertiary),
        )
    }
}
