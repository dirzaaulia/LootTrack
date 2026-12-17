package com.dirzaaulia.loottrack.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import com.dirzaaulia.loottrack.data.GiveawaysRepository
import com.dirzaaulia.loottrack.model.Giveaway
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import org.koin.core.context.GlobalContext

class FreeGameWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            FreeGameWidgetTokens.sizeCompact,
            FreeGameWidgetTokens.sizeWide,
            FreeGameWidgetTokens.sizeLarge,
        ),
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = GlobalContext.get().get<GiveawaysRepository>()
        val initial = repository.giveaways.catch { emit(emptyList()) }.first()
        provideContent { FreeGameWidgetRoute(repository, initial) }
    }
}

@Composable
private fun FreeGameWidgetRoute(repository: GiveawaysRepository, initial: List<Giveaway>) {
    val context = LocalContext.current
    val games by remember(repository) {
        repository.giveaways.catch { emit(emptyList()) }
    }.collectAsState(initial = initial)
    val game = remember(games) { games.maxByOrNull { it.worthUsd ?: 0.0 } }
    var state by remember(game) { mutableStateOf(FreeGameWidgetState(game = game)) }
    LaunchedEffect(game) {
        state = state.copy(cover = game?.let { loadWidgetCover(context, it.imageUrl) })
    }
    GlanceTheme {
        FreeGameWidgetLayout(state)
    }
}
