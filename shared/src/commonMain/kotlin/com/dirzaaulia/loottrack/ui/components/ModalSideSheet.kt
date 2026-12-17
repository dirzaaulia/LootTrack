package com.dirzaaulia.loottrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.dialog_close_panel
import org.jetbrains.compose.resources.stringResource

@Composable
fun ModalSideSheet(onDismissRequest: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val closeLabel = stringResource(Res.string.dialog_close_panel)
    Dialog(onDismissRequest = onDismissRequest, properties = sideSheetDialogProperties()) {
        BoxWithConstraints(modifier.fillMaxSize()) {
            val width = if (maxWidth > SideSheetTokens.wideBreakpoint) {
                SideSheetTokens.wideWidth
            } else {
                maxWidth * SideSheetTokens.NARROW_WIDTH_FRACTION
            }
            Box(
                Modifier.fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = SideSheetTokens.SCRIM_ALPHA))
                    .semantics { contentDescription = closeLabel }
                    .clickable(role = Role.Button, onClickLabel = closeLabel, onClick = onDismissRequest),
            )
            SideSheetSurface(Modifier.align(Alignment.CenterEnd).width(width), content)
        }
    }
}

@Composable
private fun SideSheetSurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxHeight(),
        color = colors.surface,
        shape = RectangleShape,
        border = BorderStroke(
            SideSheetTokens.border,
            Brush.verticalGradient(listOf(colors.primary, colors.secondary, colors.tertiary)),
        ),
    ) {
        Box(Modifier.fillMaxSize().safeDrawingPadding()) { content() }
    }
}

internal expect fun sideSheetDialogProperties(): DialogProperties
