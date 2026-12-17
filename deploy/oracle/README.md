# LootTrack alongside Jarvis

This stack adds one Node backend to the existing jarvis_net and PostgreSQL 16
container. It publishes no host ports, creates no second database container,
and does not restart Jarvis services. CPU/memory limits apply to LootTrack only.

## Observed deployment state (2026-10-23)

Firebase project loottrack-app has registered Android/Web apps, anonymous Auth and existing Google sign-in.
Guest alerts create a silent identity only on save/notification enable; signed JWT ownership is still checked.
Google is enabled and email/password is disabled; the updated Web client is deployed.
Verification details are tracked in ../../docs/cloud-stack.md.
Billing remains disabled. The dedicated backend identity has only user lookup and FCM send
permissions from ../firebase/backend-role.yaml. Admin credentials stay outside the checkout.

Live API: https://loottrack.168.110.196.30.sslip.io.
The backend is healthy on ARM64 under /home/ubuntu/loottrack/releases/20261023-guest-01.
Image: loottrack-backend:20261023-guest-01 (active alias loottrack-backend:local). Dedicated loottrack DB/role use existing jarvis-postgres.
Never rerun provisioning against this existing database or rotate its password implicitly.
The current Compose deployment reuses the private operator environment file at
/home/ubuntu/loottrack/releases/20261023-steam-01/deploy/oracle/.env.

Verified SSH: ubuntu@footballclips-oracle; Jarvis Compose is /home/ubuntu/jarvis/docker-compose.yml.
Actual network is jarvis_jarvis_net; set JARVIS_NETWORK_NAME accordingly.
LOOTTRACK_UID/GID are1001. Private mode0600 file secrets match that ownership.
Enforced limits: CPU0.5, memory512MiB, pids128, read-only filesystem, no published host port.

Existing jarvis-caddy serves the additive site in loottrack.Caddyfile on its HTTPS listener.
Candidate validation/reload passed; existing sites and other services remain running.
Backup: /home/ubuntu/jarvis/Caddyfile.loottrack-backup-20261020.
There is no cloudflared container; the tunnel section below is an alternative template.
No new firewall ports or paid resources were created.

Live checks pass: PostgreSQL health, Firebase lookup, FCM dry-run, TLS, auth/CORS,
verified ownership isolation and revoked-token rejection. All Auth test fixtures were removed.
Web Hosting and Worker retirement are deployed; live public proxy checks pass.
Shared proxy code rejects redirects using Cloudflare-supported manual handling.
Device push receipt is still unverified. See ../../docs/cloud-stack.md for verification boundaries.

## Required configuration

- Firebase project is confirmed: loottrack-app.
- Oracle SSH alias, existing Jarvis Compose directory and Caddy configuration path.
- A dedicated Firebase service-account credential JSON outside the checkout.
  Grant only the permissions needed for Firebase Auth user lookup/revocation checks
  and FCM message delivery; never use the Jarvis or personal account credential.
- The validated HTTPS API hostname on the existing Caddy listener.
- A dedicated database password outside the checkout, readable by the configured container UID.

Do not enable billing, create paid services or open public firewall ports.

## Inspect before changes

On the Oracle VM, inspect without printing container environment/secrets:

```sh
docker ps --format 'table {{.Names}}\t{{.Status}}\t{{.Ports}}'
docker network inspect jarvis_jarvis_net --format '{{json .Containers}}'
docker inspect jarvis-postgres --format '{{.State.Health.Status}}'
docker inspect jarvis-caddy --format '{{json .Mounts}}'
docker exec jarvis-postgres psql -U postgres -d postgres -c "SELECT datname FROM pg_database"
docker exec jarvis-postgres psql -U postgres -d postgres -c "SELECT rolname, rolsuper FROM pg_roles"
```

Confirm jarvis-postgres, network and Caddy names match this deployment.
If loottrack already exists, confirm its owner and backup requirements before
running bootstrap. Do not alter or recreate any existing Jarvis database.

## Bootstrap the dedicated database

Review bootstrap.sql first. It creates the loottrack role/database if absent,
prompts for the role password and narrows privileges on the new database only.
If the role already exists with elevated privileges, stop and review its users.
Use the same dedicated password in the secret file; never reuse postgres's password.

```sh
docker cp deploy/oracle/bootstrap.sql jarvis-postgres:/tmp/loottrack-bootstrap.sql
docker exec -it jarvis-postgres psql -U postgres -d postgres -f /tmp/loottrack-bootstrap.sql
```

This intentionally uses the running database container. Initializers under
/docker-entrypoint-initdb.d do not run for an existing populated PostgreSQL volume.

## Configure and validate

Copy .env.example to a private operator-managed .env. Set the confirmed project,
exact allowed web origins, and absolute secret file paths.
Compose grants files as read-only mounts; host ownership must match LOOTTRACK_UID
(1001 on this VM). Keep secret files mode0600 and their host directory mode0700;
do not make them world-readable. The Compose user override preserves this ownership.

```sh
docker compose --env-file deploy/oracle/.env -f deploy/oracle/compose.yaml config --quiet
docker compose --env-file deploy/oracle/.env -f deploy/oracle/compose.yaml build
```

Build from the repository root so the shared fixed-upstream proxy code is included.
The image uses Node 24.19.0 on ARM64/AMD64, a non-root user and a 320 MB JS heap.
The container has a read-only filesystem, 0.5 CPU / 512 MB memory cap and bounded logs.
The application refuses migrations if PGDATABASE is not exactly loottrack.
Database schema creation is additive and protected by an advisory transaction lock.

Run backend tests/typecheck before shipping:

```sh
npm --prefix backend ci
npm --prefix backend test
npm --prefix backend run typecheck
```

A real PostgreSQL integration check and Docker build remain required if they
could not run in the development environment.

## Start and check before ingress

```sh
docker compose --env-file deploy/oracle/.env -f deploy/oracle/compose.yaml up -d --no-deps loottrack-backend
docker inspect loottrack-backend --format '{{.State.Health.Status}}'
docker exec loottrack-backend node -e "fetch('http://127.0.0.1:8088/healthz').then(async r=>{console.log(r.status);process.exit(r.ok?0:1)})"
docker stats --no-stream loottrack-backend jarvis-postgres
```

Check Jarvis health and workload again. Stop only loottrack-backend if resource
pressure or incompatibility appears. Do not run docker compose down against Jarvis.

## Existing Cloudflare Tunnel (alternative topology)

Merge the example ingress rule into the existing tunnel's configuration before
its catch-all. Replace the example hostname with the API hostname you control.
Retain every existing Jarvis rule and catch-all, validate the complete ingress,
then reload only the tunnel using its established operator workflow.
For dashboard-managed tunnels, add the equivalent public hostname/service there.
The cloudflared container must share jarvis_net to resolve loottrack-backend.

Configure the matching Cloudflare DNS/tunnel route without publishing port 8088.
Verify HTTPS /healthz from outside the VM before pointing clients at the API.

## Firebase and client rollout

Enable anonymous Auth for guest alerts and keep email/password disabled in firebase.json.
Deploy Auth configuration with the current Firebase CLI; older installed versions may not support it.
Existing Google accounts remain intact while global Google UI removal is awaiting approval review.
Read back the provider settings after deployment: CLI Auth deployment can leave a previously
active email provider enabled. Disable only signIn.email.enabled through the Admin API when needed.
Register Android debug and release/Play signing SHA certificates using Firebase CLI.
Download the updated Android SDK configuration with apps:sdkconfig.
The Android build applies Google Services only when google-services.json exists.
FCM auto-initialization must remain off until the user grants consent.

Populate shared/src/commonMain/composeResources/files/cloud-config.json with the
public Firebase web API key, Google Web OAuth client ID and validated HTTPS backend origin.
These public client
identifiers are not service-account secrets. No credential JSON belongs in app assets.

Deploy the new authenticated clients and disable the old unauthenticated Worker
email registration/cron path in the same rollout. Preserve old D1 data for audit;
do not automatically claim existing email alerts as a Firebase UID.
Legacy local entries remain visible and can be saved again after verification.

Validate with two test accounts: verified creation, unverified rejection,
cross-account deletion isolation, logout token cleanup, foreground/background push,
and Android notification denial. Do not send test pushes to real users.

## Optional Steam library import

Public profile lookup and wishlist import require no Steam API key or LootTrack account.
Owned-game import requires a Steam Web API key and public Game Details on the selected profile.
Steam OpenID verifies identity; it does not unlock private profile data.
Without the key, the library endpoint returns503 and clients preserve their cached owned games.

Keep the key outside the checkout in a mode0600 file owned by the container UID/GID.
Set LOOTTRACK_STEAM_API_KEY_FILE to that private file in the operator-managed environment.
Validate and enable the optional overlay without restarting Jarvis:

```sh
docker compose --env-file deploy/oracle/.env -f deploy/oracle/compose.yaml -f deploy/oracle/compose.steam.yaml config --quiet
docker compose --env-file deploy/oracle/.env -f deploy/oracle/compose.yaml -f deploy/oracle/compose.steam.yaml up -d --no-deps loottrack-backend
```

PUBLIC_API_ORIGIN must match the public HTTPS backend origin for Steam's callback.
The OpenID state expires after three minutes and completed results can be consumed once.
No Steam password or private API key belongs in clients, logs, chat or source control.

## Monitoring and recovery

On the already provisioned GCP monitoring host, configure Uptime Kuma HTTP monitors:
- Public HTTPS API /healthz (expects 200; checks PostgreSQL availability).
- Existing public LootTrack web origin (expects 200).
- CheapShark stores endpoint with the identifying LootTrack User-Agent.
- Existing Jarvis/tunnel health monitors, preserving their current configuration.

Use a conservative 5-minute interval and alerts through an existing free channel.
Keep Kuma's administration UI private using existing tunnel/VPN access.
Do not create a paid VM or expose a new administration port.
Backend logs redact tokens, passwords and user identity. Review failed-check counts
and database size; delivery is at-least-once if a process dies after FCM accepted
a message but before the delivery ledger commits. Client event IDs allow stable
notification replacement. A price target update creates a new delivery revision.

Rollback stops only LootTrack and removes only its ingress site/rule.
On this VM preserve all other Caddy sites and any later edits; validate before reload.
Keep the loottrack database and secrets so rollback cannot erase user alerts.
Never remove jarvis_net, shared PostgreSQL volumes, or existing tunnel credentials.
