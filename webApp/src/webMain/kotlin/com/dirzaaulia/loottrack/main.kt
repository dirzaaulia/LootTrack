// Keep the conventional Kotlin web entry-point filename.
@file:Suppress("ktlint:standard:filename")

package com.dirzaaulia.loottrack

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.dirzaaulia.loottrack.di.initKoin

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    initKoin()
    ComposeViewport {
        App()
    }
}
