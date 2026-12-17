import com.diffplug.spotless.LineEnding
import dev.detekt.gradle.Detekt

plugins {
    base
    id("com.diffplug.spotless") version "8.10.4"
    id("dev.detekt") version "2.0.0-alpha.6"
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinSerialization) apply false
}

spotless {
    lineEndings = LineEnding.PRESERVE
    kotlin {
        target("androidApp/src/**/*.kt", "shared/src/**/*.kt", "webApp/src/**/*.kt", "desktopApp/src/**/*.kt")
        targetExclude("**/build/**", "**/node_modules/**")
        ktlint("1.8.0")
            .setEditorConfigPath(rootProject.file(".editorconfig").path)
            .editorConfigOverride(mapOf("ktlint_function_naming_ignore_when_annotated_with" to "Composable"))
    }
    kotlinGradle {
        target("*.gradle.kts", "*/build.gradle.kts")
        ktlint("1.8.0")
            .setEditorConfigPath(rootProject.file(".editorconfig").path)
            .editorConfigOverride(mapOf("ktlint_function_naming_ignore_when_annotated_with" to "Composable"))
    }
}

dependencies {
    detektPlugins("io.nlopez.compose.rules:detekt:0.6.8")
}

detekt {
    source.setFrom(files("androidApp/src", "shared/src", "webApp/src", "desktopApp/src"))
    config.setFrom(files("config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
    parallel = true
}

tasks.withType<Detekt>().configureEach {
    exclude("**/build/**")
}

tasks.named("check") {
    dependsOn("spotlessCheck", "detekt", "checkLineBudgets")
}

tasks.register("checkLineBudgets") {
    val projectDirectory = rootDir
    val sources = fileTree(projectDirectory) {
        include("androidApp/src/**/*.kt", "shared/src/**/*.kt", "webApp/src/**/*.kt", "desktopApp/src/**/*.kt")
        include("*.gradle.kts", "*/build.gradle.kts")
        exclude("**/build/**", "**/node_modules/**")
    }
    inputs.files(sources)
    doLast {
        val violations = sources.files.sortedBy { it.path }.mapNotNull { source ->
            val limit = when {
                source.name.endsWith("ViewModel.kt") -> 150
                source.name.endsWith("Screen.kt") -> 120
                source.name.endsWith("Components.kt") -> 150
                else -> 250
            }
            val lines = source.useLines { it.count() }
            if (lines > limit) "${source.relativeTo(projectDirectory)}: $lines lines; limit $limit" else null
        }
        check(violations.isEmpty()) { violations.joinToString("\n") }
    }
}
