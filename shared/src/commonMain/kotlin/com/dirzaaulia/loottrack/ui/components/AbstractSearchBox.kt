package com.dirzaaulia.loottrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.search_hint
import loottrack.shared.generated.resources.toolbar_filters
import loottrack.shared.generated.resources.toolbar_filters_active
import org.jetbrains.compose.resources.stringResource

@Composable
fun AbstractSearchBox(
    query: String,
    isFiltered: Boolean,
    onQueryChange: (String) -> Unit,
    onOpenFilterSheet: () -> Unit,
    modifier: Modifier = Modifier,
    showFilterButton: Boolean = true,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = ToolbarTokens.padding),
        horizontalArrangement = Arrangement.spacedBy(ToolbarTokens.spacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text(stringResource(Res.string.search_hint), style = MaterialTheme.typography.bodyMedium) },
            singleLine = true,
            shape = RoundedCornerShape(ToolbarTokens.searchCorner),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier.weight(1f),
        )
        if (showFilterButton) FilterToggle(isFiltered, onOpenFilterSheet)
    }
}

@Composable
private fun FilterToggle(selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(ToolbarTokens.searchCorner),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                ToolbarTokens.borderWidth,
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
            Text(
                text = stringResource(if (selected) Res.string.toolbar_filters_active else Res.string.toolbar_filters),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(
                    horizontal = ToolbarTokens.padding,
                    vertical = ToolbarTokens.verticalPadding,
                ),
            )
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .size(ToolbarTokens.filterDotSize)
                    .align(Alignment.TopEnd)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
            )
        }
    }
}
