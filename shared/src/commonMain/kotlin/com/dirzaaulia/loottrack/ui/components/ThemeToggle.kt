package com.dirzaaulia.loottrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.toolbar_dark
import loottrack.shared.generated.resources.toolbar_light
import loottrack.shared.generated.resources.toolbar_switch_dark
import loottrack.shared.generated.resources.toolbar_switch_light
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ThemeToggle(isDarkTheme: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val description = stringResource(
        if (isDarkTheme) Res.string.toolbar_switch_light else Res.string.toolbar_switch_dark,
    )
    Surface(
        onClick = onToggle,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(ToolbarTokens.borderWidth, MaterialTheme.colorScheme.outline),
        modifier = modifier.minimumInteractiveComponentSize().semantics { contentDescription = description },
    ) {
        Text(
            text = stringResource(if (isDarkTheme) Res.string.toolbar_light else Res.string.toolbar_dark),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(
                horizontal = ToolbarTokens.pillHorizontal,
                vertical = ToolbarTokens.pillVertical,
            ),
        )
    }
}
