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

## Notes

- The repo is source-only; build artifacts and signing keys are git-ignored.
- Customer login/signup use Google Sign-In only.
- Payments are cash-on-delivery in the current version.
