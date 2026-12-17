package com.dirzaaulia.loottrack.ui.filters

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.dirzaaulia.loottrack.model.FilterOptions
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.filter_any
import loottrack.shared.generated.resources.filter_metacritic
import loottrack.shared.generated.resources.filter_on_sale
import loottrack.shared.generated.resources.filter_score
import loottrack.shared.generated.resources.filter_steam_rating
import org.jetbrains.compose.resources.stringResource

private val steamRatingChoices = listOf(null, 70, 80, 90)
private val metacriticRatingChoices = listOf(null, 60, 75, 85)

@Composable
internal fun FilterRatings(filter: FilterOptions, onChange: (FilterOptions) -> Unit) {
    Column {
        RatingChoices(
            stringResource(Res.string.filter_steam_rating),
            steamRatingChoices,
            filter.minSteamRating,
        ) { onChange(filter.copy(minSteamRating = it)) }
        RatingChoices(
            stringResource(Res.string.filter_metacritic),
            metacriticRatingChoices,
            filter.minMetacritic,
        ) { onChange(filter.copy(minMetacritic = it)) }
    }
}

@Composable
private fun RatingChoices(title: String, values: List<Int?>, selected: Int?, onSelect: (Int?) -> Unit) {
    val choices = values.map { value ->
        value to if (value == null) {
            stringResource(Res.string.filter_any)
        } else {
            stringResource(Res.string.filter_score, value)
        }
    }
    FilterChoices(title, choices, selected, onSelect)
}

@Composable
internal fun FilterSaleToggle(selected: Boolean, onSelect: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = onSelect),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(Res.string.filter_on_sale), modifier = Modifier.weight(1f))
        Checkbox(checked = selected, onCheckedChange = null)
    }
}
