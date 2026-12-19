# RUBINA KITCHEN

A small home-kitchen food ordering system with two Android apps and a Cloudflare Worker backend.

## Apps

- `android/app-customer` — customer ordering app (`com.rubinakitchen.customer`)
  - Warm Ghar Compose UI, Google Sign-In, menu/cart/checkout, live order tracking.
- `android/app-kitchen` — kitchen / delivery partner app (`com.rubinakitchen.kitchen`)
  - Order board, status updates, rider GPS sharing.
- `backend` — Cloudflare Worker + D1 API (`backend/src`), admin dashboard at `/admin`.
- `android/core` — shared design system and network client.

## Live order tracking

The customer tracking screen uses a real OpenStreetMap map through osmdroid.
It needs **no Google Maps API key, billing account or payment method**.

- Tiles: OpenStreetMap (`TileSourceFactory.MAPNIK`), with a warm light grade and
  a soft dark-mode inversion.
- Route: OSRM public routing API with a straight-line fallback.
- Rider marker: snaps to the road route, glides between live GPS updates,
  rotates to the direction of travel, and the camera follows new fixes until
  the customer pans the map.

## Build the Android apps

Requirements: JDK 17, Android SDK 35, Gradle wrapper (included).

```bash
cd android
./gradlew :app-customer:assembleDebug
./gradlew :app-kitchen:assembleDebug
```

APKs are written to:

```text
android/app-customer/build/outputs/apk/debug/app-customer-debug.apk
android/app-kitchen/build/outputs/apk/debug/app-kitchen-debug.apk
```

`android/local.properties` and the per-app `google-services.json` files are
machine/project specific and are intentionally not committed. Add them locally
before building:

```properties
# android/local.properties
sdk.dir=/path/to/Android/Sdk
```

Google Sign-In also needs a Web client ID in `android/gradle.properties`:

```properties
GOOGLE_WEB_CLIENT_ID=your-web-client-id.apps.googleusercontent.com
```

## Backend

The backend is a Bun + Cloudflare Workers project.

```bash
cd backend
bun install
bun run dev      # local
bun run deploy   # deploy with Wrangler
```

Secrets (Google client ID, FCM credentials, etc.) belong in Wrangler secrets or
a local `.dev.vars` file. `.dev.vars` is git-ignored.

## Release signing & in-app self-update

Release APKs must be signed with a persistent keystore so updates install cleanly
over older versions. Both `android/keystore/` and `keystore.properties` are
git-ignored.

A registered signing keystore already exists at
`android/keystore/rubina-release.jks` (configured by `android/keystore.properties`).
Back both files up and do not regenerate or replace them: Google Sign-In requires
the registered SHA-1 (`19:18:9D:CF:07:42:13:DE:B1:E2:C7:44:D2:D6:2C:70:8D:7A:B8:DB`),
and future in-app updates require the same signing key.

Only run the keystore creation steps below for a brand-new project:

```bash
mkdir -p android/keystore
keytool -genkeypair -v \
  -keystore android/keystore/rubina-release.jks \
  -alias rubina \
  -keyalg RSA -keysize 2048 -validity 10000
```

Create `android/keystore.properties` with your signing credentials:

```properties
storeFile=keystore/rubina-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=rubina
keyPassword=YOUR_KEY_PASSWORD
```

To cut a release (example `v1.1.0`):

1. Bump `versionCode` and `versionName` in `android/app-customer/build.gradle.kts`
   and `android/app-kitchen/build.gradle.kts`.
2. Build APKs and print SHA-256 checksums / byte sizes:
   ```bash
   ./scripts/release.sh v1.1.0
   ```
   (Pass `--upload` to upload immediately via `gh release create`, or answer the prompt.)
3. Update `backend/src/releases.ts` with the new `versionCode`, `versionName`,
   `apkUrl`, `sha256`, and `sizeBytes`.
4. Verify and deploy the backend so `GET /app/version` serves the new release:
   ```bash
   bun run --cwd backend typecheck && bun run --cwd backend deploy
   ```

## Notes

- The repo is source-only; build artifacts and signing keys are git-ignored.
- Customer login/signup use Google Sign-In only.
- Payments are cash-on-delivery in the current version.
