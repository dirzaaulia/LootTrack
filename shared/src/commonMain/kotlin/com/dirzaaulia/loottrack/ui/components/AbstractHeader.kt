package com.dirzaaulia.loottrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import com.dirzaaulia.loottrack.model.AppCurrency
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.brand_loot
import loottrack.shared.generated.resources.brand_pro
import loottrack.shared.generated.resources.brand_track
import loottrack.shared.generated.resources.currency_select
import loottrack.shared.generated.resources.toolbar_tagline
import org.jetbrains.compose.resources.stringResource

@Composable
fun AbstractEditorialHeader(
    isDarkTheme: Boolean,
    selectedCurrency: AppCurrency,
    onToggleTheme: () -> Unit,
    onOpenCurrencySheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ToolbarTokens.padding, vertical = ToolbarTokens.verticalPadding),
        horizontalArrangement = Arrangement.spacedBy(ToolbarTokens.spacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HeaderBrand(Modifier.weight(1f))
        CurrencyPill(selectedCurrency, onOpenCurrencySheet)
        ThemeToggle(isDarkTheme, onToggleTheme)
    }
}

@Composable
private fun HeaderBrand(modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(ToolbarTokens.tightSpacing)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ToolbarTokens.compactSpacing),
        ) {
            Text(
                text = buildAnnotatedString {
                    append(stringResource(Res.string.brand_loot))
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                        append(stringResource(Res.string.brand_track))
                    }
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            ProBadge()
        }
        Text(
            text = stringResource(Res.string.toolbar_tagline),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun ProBadge() {
    Surface(
        shape = RoundedCornerShape(ToolbarTokens.proCorner),
        color = ToolbarTokens.proBadgeBg,
        border = BorderStroke(ToolbarTokens.borderWidth, ToolbarTokens.proBadgeBorder),
    ) {
        Text(
            text = stringResource(Res.string.brand_pro),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(
                horizontal = ToolbarTokens.badgeHorizontal,
                vertical = ToolbarTokens.badgeVertical,
            ),
        )
    }
}

@Composable
private fun CurrencyPill(selectedCurrency: AppCurrency, onClick: () -> Unit) {
    val currencyLabel = stringResource(Res.string.currency_select, selectedCurrency.code.uppercase())
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(ToolbarTokens.borderWidth, MaterialTheme.colorScheme.outline),
        modifier = Modifier.minimumInteractiveComponentSize().semantics { contentDescription = currencyLabel },
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = ToolbarTokens.pillHorizontal,
                vertical = ToolbarTokens.pillVertical,
            ),
            horizontalArrangement = Arrangement.spacedBy(ToolbarTokens.compactSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = selectedCurrency.symbol,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = selectedCurrency.code.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
