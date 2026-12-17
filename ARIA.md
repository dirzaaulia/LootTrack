# ARIA.md — LootTrack Project Rules

## Stack & Architecture
- **Kotlin Multiplatform (KMP)** + **Jetpack Compose** (`composeApp`, `androidApp`, `iosApp`)
- Clean Architecture: `presentation` -> `domain` -> `data`
- Dependency Injection: **Koin**
- Async & State: `StateFlow`, `viewModelScope`, structured concurrency (no `GlobalScope`, no `runBlocking` in UI)
- Navigation: Compose Navigation / Voyager / Navigation 3 conventions already in repo

## Coding Standards
- Keep Composables small, stateless where possible, and hoist state to ViewModels.
- Use `MaterialTheme` tokens (`colorScheme`, `typography`) instead of hardcoded colors/sizes.
- Always run `./gradlew :composeApp:compileKotlinMetadata` or `./gradlew :androidApp:compileDebugKotlin` to verify builds after code edits.
- Never commit secrets, `google-services.json`, or `.jks` keystore files.
