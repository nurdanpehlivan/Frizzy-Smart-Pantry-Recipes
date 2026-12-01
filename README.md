# Frizzy — Smart Pantry & Recipes

🇬🇧 English · 🇹🇷 [Türkçe](README.tr.md)

Frizzy is an Android app that helps you eat what you buy instead of throwing it away. Snap your
fridge, a shelf or a receipt and the items are added with their use-by dates; Frizzy, the fridge
mascot, reminds you before food spoils and turns what's about to go off into quick, real recipes.

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=com.nurdanpehlivan.shelfie"><img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" height="80" alt="Get it on Google Play"></a>
</p>

<p align="center">
  <img src="store-assets/en/feature-graphic-1024x500-v2.png" width="720" alt="Frizzy: track your pantry, waste less">
</p>

<p align="center">
  <img src="store-assets/en/screenshot-1.png" width="200" alt="Pantry at a glance">
  <img src="store-assets/en/screenshot-2.png" width="200" alt="Add with a photo">
  <img src="store-assets/en/screenshot-3.png" width="200" alt="Family sharing">
  <img src="store-assets/en/screenshot-4.png" width="200" alt="Rescue recipes">
</p>
<p align="center">
  <img src="store-assets/en/screenshot-5.png" width="200" alt="Shopping list">
  <img src="store-assets/en/screenshot-6.png" width="200" alt="Statistics and streak">
  <img src="store-assets/en/screenshot-7.png" width="200" alt="Dark theme">
</p>

> The repository and code packages are still named *Shelfie*, the app's working title. The
> Play listing is `com.nurdanpehlivan.shelfie`; users only ever see **Frizzy**.

## Features

- **Add by photo, barcode or hand.** Gemini lists the food in a photo of a fridge, shelf or
  receipt with estimated shelf life and flags items that look spoiled or expired. Printed dates
  are read on the device (ML Kit); barcodes are looked up on Open Food Facts.
- **Freshness at a glance.** A freshness ring around every item, a green/amber/red summary bar,
  filters by fridge, freezer and pantry, a daily reminder for food on its last day and a
  home-screen widget.
- **Freeze, thaw, "I opened it", use half.** Dates follow what you do, with undo. Swipe a row
  to mark it eaten or thrown away.
- **Rescue recipes.** Quick recipes from what's about to spoil or from products you pick,
  step-by-step cooking mode with timers, links to videos and recipe sites, leftovers back to
  the pantry, recipe history and favourites.
- **Weekly meal plan and shopping list** sorted by aisle; bought items go straight to the pantry.
- **Family sharing.** One pantry, list, plan and recipe history per household, joined with an
  invite link that carries the code through the Play install.
- **Statistics.** Eaten vs. thrown away, kilos rescued, CO₂ avoided and estimated savings in
  your currency (picked from the phone's country). A waste-free streak grows the sprout on
  Frizzy's head from seedling to flower.
- **Five languages** (EN, TR, DE, ES, FR) with an in-app picker; item names and saved recipes
  are translated to the chosen language and cached.
- **Optional account** with sync to other phones and a web panel. Without one, data stays on
  the phone.
- **Frizzy Premium** (Google Play Billing): 50 AI scans and recipes a day instead of 3 and
  households of up to 6 instead of 2, verified on the server.

## Design

Frizzy does not use the stock Material look. `core:ui` holds its own small design system:
spacing and radius tokens, list rows, buttons, tabs, swipe actions with a first-run hint, and
light and dark palettes checked for contrast. Food is shown with 3D Fluent Emoji (MIT), and the
fridge mascot is drawn in code. The rules every screen follows are in [DESIGN.md](DESIGN.md).

## Architecture

MVVM with clean layers, split into Gradle modules: `core:domain` (pure Kotlin), `core:data`,
`core:ui`, one module per feature and the `app` shell, with shared build setup in
`build-logic`. See [ARCHITECTURE.md](ARCHITECTURE.md).

**Stack:** Kotlin, Jetpack Compose (own design system on Material 3), Hilt, Room, DataStore, WorkManager, Retrofit +
kotlinx.serialization, Coil, Glance, ML Kit, Play Billing, Play Install Referrer.

**Backend:** a Cloudflare Worker with a D1 database in [`backend/`](backend/README.md). It
proxies Gemini (the API key never ships in the app), handles accounts, sync, households,
daily AI allowances and Play subscription checks, and serves the web panel, privacy policy and
invite pages.

## Building

Requirements: Android Studio with JDK 21, Android SDK 36.

1. Create `local.properties` in the project root (it is git-ignored):

   ```properties
   sdk.dir=C\:\\Users\\you\\AppData\\Local\\Android\\Sdk
   SHELFIE_PROXY_URL=https://your-worker.workers.dev/
   SHELFIE_PROXY_TOKEN=the APP_TOKEN secret of your Worker
   # Optional: GEMINI_MODEL=..., GEMINI_FALLBACK_MODELS=...
   ```

2. Put the Firebase config in `app/google-services.json` (Firebase console → Project settings →
   Your apps → Android; also git-ignored). It is needed for the household push messages.

3. Run the `app` configuration, or `./gradlew :app:assembleDebug`.

Debug builds can be filled with demo data from adb:

```sh
adb shell am broadcast -n com.nurdanpehlivan.shelfie/com.shelfie.app.debug.SeedDemoDataReceiver
adb shell am broadcast -n com.nurdanpehlivan.shelfie/com.shelfie.app.debug.SeedDemoDataReceiver --es lang tr
```

### Release

Release builds are signed when a git-ignored `keystore.properties` exists in the project root:

```properties
storeFile=C:/path/to/upload-key.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Otherwise use *Build → Generate Signed App Bundle*. Raise `versionCode` in
`app/build.gradle.kts` for every upload to Play.

## Tests

```sh
./gradlew testDebugUnitTest :core:domain:test      # unit tests
./gradlew :core:data:connectedDebugAndroidTest      # Room migrations and sync, on an emulator
```

## Store listing

`store-assets/` holds the Play Store icon, feature graphics and the seven screenshots (`tr/`,
`en/`; files ending in `-v2` are the newest icon and feature graphic) and
[`listing-texts.md`](store-assets/listing-texts.md) with the name and descriptions in five
languages.

## Privacy

Privacy policy: <https://shelfie-gemini-proxy.shelfie-app.workers.dev/privacy>

## License

All rights reserved; this is not open source. See [LICENSE](LICENSE).
