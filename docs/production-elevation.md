# LootTrack progress

Updated 2026-10-22. Current cloud rollout and verification: [cloud-stack.md](cloud-stack.md).

## Implemented

- Deals, filters and game details use focused state, ViewModel, screen and component files.
  Shared repositories supply data; business rules use concrete Kotlin functions/use cases.
- Room/SQLite caches deals, stores, watchlists, preferences, Steam IDs and price observations.
  Refresh failures preserve cached content. Legacy preferences migrate without clearing user data.
- Android, Web/Wasm and Desktop targets build from the shared Compose UI.
  Desktop includes persistent storage, system tray and local price-drop checks.
- Freebies radar shows cached PC giveaways and direct claim links.
- Steam wishlist import compares actual store prices; Deck badges support filtering.
- Price history charts show actual observations and reported historical lows.
- Price alerts support free games, any discount and target prices with precise currency conversion.
- Optional Firebase accounts own alerts by verified user ID. Google sign-in replaces passwords;
  the Google-only provider and updated Web client are deployed.
- Android push requires user consent and notification permission.
  Backend delivery checks account identity, target price and device-token ownership.
- Home widget, Quick Settings tile and shareable savings receipt are implemented.
- Strings, semantic colors, touch targets and system insets use shared resources/theme tokens.
- Restricted Worker/backend proxies replace AllOrigins and reject upstream redirects.
- Release signing uses environment variables; R8, resource shrinking and release lint are enabled.
- Spotless/ktlint, Detekt/Compose rules and file-size checks run through the root check task.

## Deployment

Firebase Hosting, the restricted Worker and Oracle backend are deployed.
Oracle reuses Jarvis PostgreSQL, networking and Caddy with bounded LootTrack resources.
Legacy email delivery/unsigned registration is retired; old data is preserved.
Billing remains disabled. No mobile or Play release has been published.

## Validation and practical limits

Root quality checks, Android/Desktop unit tests and debug assembly pass after the Google changes.
Release/R8/lint, Firefox, Desktop JAR and production Web checks also pass.
Google-only login settings and the updated live site are verified in cloud-stack.md.
Earlier live backend checks passed ownership isolation, token revocation, HTTPS/CORS and FCM dry-run.
A dry-run does not prove notification delivery to a device.

Remaining hands-on checks:
- Google account consent and Android foreground/background notification receipt/denial.
- Receipt export/share sheet and widget/tile appearance.
- Positive live import of an existing public Steam wishlist.
- Release/Play signing certificate registration and account deletion before Play publication.
- Uptime Kuma configuration once the existing monitoring host/access is available.

## Development and recovery

Preserve modified, untracked and staged user work; never clear app data to fix migrations.
Use Android Studio file tools for edits so unsaved buffers stay intact.
Keep meaningful regression tests, schemas and deployment templates.
Completed one-off deployment scripts have been removed.

For browser tests set FIREFOX_BIN to:
.cache/browser-tests/firefox/win64-stable_158.0/core/firefox.exe
and LOOTTRACK_TEST_BROWSER=firefox.
Browser database/Koin ownership lasts for the document lifetime.
Do not add synchronous shutdown during active SQLite writes.
Signed releases require the signing environment variables; secrets never belong in source.
