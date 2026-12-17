# Firebase and Oracle status

Updated 2026-10-23. Browsing deals remains account-free.

## Active work: guest alerts and genuine past prices

- Guest alerts no longer need email entry or the sign-in gate in the alert sheet.
- Silent Firebase anonymous sessions are created only when saving an alert or enabling notifications.
- Existing sessions keep their UID; signed JWTs and per-user ownership checks remain required.
- Notification permission/enable controls are available directly in the alert sheet.
- Local-observation chart replaced in game details by an explicit external SteamDB history link.
- Embedded past-price chart remains blocked on a permitted historical-data source/key.
  ITAD has a dated history endpoint but restricts competing apps; Steam sign-in issues no API key.
- Global Google removal was rejected by automatic approval review, including the general Account button.
  User confirmation is pending. Google remains available outside the guest-alert flow; no accounts were deleted.
- Backend tests: 23 passed; typecheck passed. Shared Android/Desktop tests, Wasm compile and root quality pass.
- Firebase anonymous provider activated using the current CLI; the installed CLI did not support Auth deploy.
- Guest backend release20261023-guest-01 is live and healthy; Jarvis services remain running.
- Live guest signup, authenticated alert registration/deletion and temporary-account deletion pass.
  No device token was registered and no push notification was sent.
- Android debug/release/R8/lint, Desktop JAR and production Web builds pass.
- Web client and updated privacy disclosure deployed (40 Hosting files); homepage/API health return200.
- Guest deployment archives removed locally and on Oracle; all temporary Firebase test data was deleted.
- The phone remains disconnected, so guest permission prompts and actual push receipt are unverified.
- Historical-data references: https://docs.isthereanydeal.com/ (history endpoint and use restrictions),
  https://steamdb.info/faq/ (no public API/scraping; external price-history pages),
  https://partner.steamgames.com/doc/webapi_overview/auth (separate Steam Web API keys).

## Steam steps 1–4 and startup loading

Steps 1–4 are implemented in source; the Steam backend and corrected Web build are deployed.
- Public wishlist imports accept profile/wishlist URLs, custom names and SteamID64.
- A resolved profile must be confirmed before import; browsing and public imports remain account-free.
- Optional Steam OpenID uses an expiring one-time session and Firebase custom-token exchange.
- Steam verifies identity only; it does not reveal private wishlists/libraries or grant store purchases.
- Owned-library cache (Room6), owned badges and hide-owned preferences are implemented.
- Google and Steam currently represent separate accounts; existing Google accounts/alerts remain intact.
- Fixed a reproduced startup bug: retained navigation entries captured the initial loading state.
  Entries now read current state/callbacks/layout through Compose snapshot state.
- The UI regression failed before the fix and passes after it without switching tabs.
- Startup stream defaults and a 25-second deadline remain; direct/proxy deadlines are 8/12 seconds.
- Backend typecheck and all 22 tests passed before deployment.
- Root quality checks, shared Android/Desktop tests and Wasm compilation pass.
- Android debug/release/R8/lint, Desktop JAR and production Web builds pass.
- Corrected Web build deployed to Hosting (40 files); homepage, sign-in completion and API health return200.
- Oracle backend was rechecked healthy; Android Studio Gradle sync also passes.
- The phone is disconnected; the latest navigation fix has not been rechecked on Android hardware.
- Real Google/Steam consent and a positive live public wishlist import remain unverified.
- Owned-library import is unavailable live until a private Steam Web API key file is configured.
  Profile XML fallback and public wishlist imports do not require that key.
  Never request the key in chat; use an operator-managed private file and compose.steam.yaml.

## Last completed Google sign-in migration

- Password fields, registration, reset and verification-email actions are removed from the app.
- Android uses Credential Manager; Web/Desktop use Google in the system browser.
- Firebase exchanges the Google credential and verifies account identity before saving a session.
- Android sessions remain encrypted; Web/Desktop sessions stay in memory.
- Google is enabled in Firebase project loottrack-app.
- Debug signing SHA-1 is registered; local Android configuration includes its OAuth client.
- Release signing is not configured locally. Register the release/Play signing SHA before publishing.
- Current saved clients pass root quality checks, Android/Desktop unit tests and debug assembly.
- Release/R8/lint, Firefox tests, Desktop JAR and production Web build all pass.
- Updated Hosting is deployed (40 files); live Google provider is enabled and email/password disabled.
- Provider settings were read back using the Admin API, including the Google client ID match.
- CLI Auth deployment did not disable the old provider despite emailPassword:false.
  The precise signIn.email.enabled field was disabled through the Admin API and verified.
- Live app, Google page/runtime, Firebase SDK and backend health all return200.
  App isolation headers and separate Google popup headers are verified.
- Real Google account consent and opted-in Android notification delivery remain unverified.

## Live services

- Web: https://loottrack-app.web.app.
- API: https://loottrack.168.110.196.30.sslip.io.
- Worker: https://loottrack-worker.dirzaaulia11.workers.dev.
- Firebase project: loottrack-app (615093290588); billing remains disabled.
- Oracle SSH: ubuntu@footballclips-oracle; host jarvis-node, ARM64.
- Backend release: /home/ubuntu/loottrack/releases/20261023-guest-01.
- Image: loottrack-backend:20261023-guest-01 (active alias loottrack-backend:local).
- Compose uses the existing operator environment file in releases/20261023-steam-01/deploy/oracle/.env.
- Existing jarvis-postgres contains the dedicated loottrack database and restricted role.
- Existing network: jarvis_jarvis_net; ingress: jarvis-caddy.
- LootTrack enforces 0.5 CPU, 512 MiB RAM, pids128, non-root and read-only filesystem.
- No new host ports, paid services or additional database container were created.
- Previous live checks passed database health, Firebase lookup/FCM dry-run, HTTPS/CORS,
  ownership isolation, unverified-account rejection and revoked-token rejection.
- Worker public CheapShark/GamerPower/Steam routes pass live checks.
  Legacy unsigned alerts return410; old D1 data is preserved.

## Operations and recovery

Backend identity: loottrack-backend@loottrack-app.iam.gserviceaccount.com.
Custom role projects/loottrack-app/roles/loottrackBackend grants only
firebaseauth.users.get and cloudmessaging.messages.create.

Private files stay outside the checkout under /home/ubuntu/.config/loottrack:
firebase-admin.json and database-password, mode0600, owner1001:1001; directory0700.
Never print credentials, rotate the database password implicitly or rerun provisioning.

Jarvis Compose: /home/ubuntu/jarvis/docker-compose.yml.
Caddy host file: /home/ubuntu/jarvis/Caddyfile.
Backup: /home/ubuntu/jarvis/Caddyfile.loottrack-backup-20261020.
Rollback must stop only LootTrack and remove only its Caddy site, preserving later edits.
Never replace shared Caddy configuration from an old snapshot or remove Jarvis volumes.
See ../deploy/oracle/README.md for the operator runbook.

## Cleanup and remaining checks

Six completed one-off deployment/provisioning scripts were removed.
The temporary Steam deployment archives were removed locally and from the Oracle release directory.
Regression tests, SQLite schemas, runtime browser sign-in assets and operator templates remain.
No source changes were committed, reset or discarded.

Device checks remain for real Google consent, notification receipt/denial, receipt sharing,
widget/tile visuals and a positive live public Steam wishlist import.
Account deletion remains a Play release follow-up.
Existing GCP Uptime Kuma host/access was not provided; no new monitoring VM was created.
See production-elevation.md for the broader feature summary.
The startup fix and guest-alert/history-link clients are deployed to Hosting.
No build or deployment command remains running. Global Google UI removal is blocked by approval review.
Latest Android APKs are built; the phone is disconnected, so the corrected APK has not been installed there.
Browser automation is also unavailable; live Web startup has not been visually verified.
The shared navigation fix has a passing Desktop Compose UI regression test.
No mobile/Play release was published.
