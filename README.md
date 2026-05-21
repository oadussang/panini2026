# Panini 2026

Kotlin Multiplatform Mobile (Android + iOS) tracker for the FIFA World Cup 2026 Panini sticker album. UI is built with Compose Multiplatform. Live data syncs through Firebase Realtime Database. Each feature follows a per-module clean architecture (`api` / `domain` / `data` / `presentation` / `di`) with MVI for screens and an adapter-pattern boundary between features.

## Status (Phase 5 complete)

- Onboarding gate signs the user in anonymously and shows their 6-character friend code.
- Bottom-bar navigation across **Album** / **Duplicates** / **Friends** / **Compare**.
- Album: catalog grouped by team; tap to toggle owned.
- Duplicates: ± buttons and live count; auto-deletes at 0.
- Friends: shows my code, send-by-code, accept / decline requests, remove friends.
- Compare: pick a friend, see the stickers I'm missing that they have duplicated, in real-time.
- 39 unit tests across feature modules — all green on Android.
- App boots without Firebase configured (catalog falls back to bundled-only; auth/friends/album/duplicates/compare show errors). Once `google-services.json` + `GoogleService-Info.plist` are added, everything goes live.

## Project structure

```
panini2026/
├── composeApp/                  KMP binary + Android entry + iOS framework target
├── core/
│   ├── common/                  Store<S,I,E>, AppResult
│   ├── designsystem/            PaniniTheme
│   ├── di/                      initKoin() + coreModule
│   └── platform/                expect/actual FirebaseBootstrap, generateId()
├── feature/
│   ├── catalog/{api,domain,data,presentation,di}/
│   ├── auth/{api,domain,data,presentation,di}/
│   ├── album/{api,domain,data,presentation,di}/
│   ├── duplicates/{api,domain,data,presentation,di}/
│   ├── friends/{api,domain,data,presentation,di}/
│   └── compare/{api,domain,data,presentation,di}/
├── firebase/rules.json          RTDB security rules to deploy with the Firebase CLI
├── iosApp/                      Xcode project (created manually — see below)
└── e2e/flows/                   Maestro YAML flows: smoke.yaml (tabs) + happy_path.yaml (full)
```

The adapter rule: features can only import each other's `:api` modules. `composeApp` is the only place that wires the full graph.

## One-time Firebase setup

1. Create a Firebase project at <https://console.firebase.google.com>.
2. **Add Android app**: package name `dev.klonima.panini2026`. Download `google-services.json` and place it at `composeApp/google-services.json`. The build script applies the `com.google.gms.google-services` plugin automatically when the file is present.
3. **Add iOS app**: bundle ID `dev.klonima.panini2026`. Download `GoogleService-Info.plist`. After you've created the Xcode project (below), drag the plist into the `iosApp/iosApp` group with "Copy items if needed" checked.
4. In the Firebase Console enable:
   - **Authentication** → Sign-in method → **Anonymous** → Enable.
   - **Realtime Database** → Create database (any region) → Start in locked mode.
5. Deploy the security rules: install the Firebase CLI (`npm i -g firebase-tools`), run `firebase login`, then from this repo root:
   ```bash
   firebase deploy --only database --project <your-project-id>
   ```
   The rules in `firebase/rules.json` allow each user to read/write only their own album/duplicates/friends and read accepted friends' data.

## Build Android (Android Studio)

1. Open the `panini2026/` directory in **Android Studio Ladybug (2024.2.1)** or newer.
2. Let Gradle sync (~5–10 min on first run).
3. With `google-services.json` placed, run configuration: `composeApp` → pick a Pixel emulator (API 26+) → **Run**.
4. Expected: onboarding screen → friend code appears in ~1 second → bottom nav with the 4 tabs.

Without `google-services.json` the app still launches, but anonymous sign-in will fail and you'll see the error in the onboarding screen.

## Build iOS (Xcode)

The Xcode project (`iosApp/iosApp.xcodeproj`) is **not** generated programmatically — hand-crafted `pbxproj` files break easily. Create it once manually:

### One-time Xcode project setup

1. Open Xcode → **File → New → Project → iOS → App**.
2. Product Name `iosApp` · Organization Identifier `dev.klonima.panini2026` · Bundle Identifier becomes `dev.klonima.panini2026.iosApp` (change to **`dev.klonima.panini2026`**) · Interface **SwiftUI** · Language **Swift** · Storage **None**.
3. Save inside `panini2026/iosApp/` (final path `panini2026/iosApp/iosApp.xcodeproj`).
4. Replace Xcode's templates with the files already in `panini2026/iosApp/iosApp/`:
   - Delete the auto-generated `iosAppApp.swift` and `ContentView.swift` (move to trash).
   - Right-click the `iosApp` group → **Add Files to "iosApp"...** → add `iOSApp.swift`, `ContentView.swift`, `Info.plist`, and `GoogleService-Info.plist` from disk.
5. Build Settings → Target `iosApp` → set **Info.plist File** to `iosApp/Info.plist`.

### Wire the Compose framework

6. Target `iosApp` → **Build Phases → +  New Run Script Phase**. Place it **before** *Compile Sources*. Uncheck "Based on dependency analysis":
   ```bash
   cd "$SRCROOT/.."
   ./gradlew :composeApp:embedAndSignAppleFrameworkForXcode
   ```
7. Target `iosApp` → **Build Settings → Framework Search Paths** → add `$(SRCROOT)/../composeApp/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)` (recursive **off**).
8. Target `iosApp` → **Build Settings → Other Linker Flags** → add `$(inherited)` and `-framework ComposeApp`.

### Add Firebase via Swift Package Manager

9. File → **Add Packages...** → `https://github.com/firebase/firebase-ios-sdk` → Add `FirebaseAuth` and `FirebaseDatabase` to the `iosApp` target.
10. Open `iosApp/iosApp/iOSApp.swift` and uncomment the two `// FirebaseApp.configure()` / `import FirebaseCore` lines (already in place).

### Run

11. Pick an iPhone 15 / iOS 17+ simulator. **Product → Run**. First build invokes Gradle and takes a few minutes; subsequent runs are fast.

## Run unit tests

```bash
./gradlew testDebugUnitTest
```

Runs every module's Android debug unit tests (39 tests total across all feature modules). For the iOS targets, full `./gradlew allTests` works on a machine with a complete Xcode install (Command Line Tools alone is not enough — the iOS link step needs `xcrun`).

## Run E2E (Maestro)

Install Maestro (`curl -Ls "https://get.maestro.mobile.dev" | bash`). Boot an Android emulator (the app `dev.klonima.panini2026` must already be installed) or an iOS simulator with `iosApp` installed.

```bash
# Bottom-bar smoke test (assumes app is signed in; useful for CI).
maestro test e2e/flows/smoke.yaml

# Full happy path: onboarding → code → tabs → add-friend field.
maestro test e2e/flows/happy_path.yaml
```

## Tech stack

- **Kotlin** 2.1.10 (K2)
- **Compose Multiplatform** 1.7.3 (UI for Android + iOS)
- **Jetpack Navigation Compose Multiplatform** 2.8.0-alpha10 (type-safe routes via `kotlinx.serialization`)
- **Koin** 4.0.0 (KMP DI)
- **kotlinx.coroutines** 1.9.0 · **kotlinx.serialization** 1.7.3 · **kotlinx.datetime** 0.6.1
- **GitLive Firebase Kotlin SDK** 2.1.0 (auth + database, KMP wrapper over native SDKs)
- **Napier** 2.7.1 (logging)
- **Turbine** 1.2.0 + **kotlin.test** + **kotlinx-coroutines-test** for unit tests
- **Maestro** for cross-platform E2E
- Android: AGP 8.7.3 · `minSdk = 26` · `compileSdk = 35` · Java 11

## Architecture notes

- Each feature is split into `api / domain / data / presentation / di` Gradle modules. Other features depend **only** on `feature:x:api` (port-adapter rule); `feature:x:di` registers the implementation.
- `composeApp` depends on every `feature:x:api`, `feature:x:di`, and `feature:x:presentation` to wire the graph.
- MVI base lives in `core:common` — `Store<S, I, E>` exposes `StateFlow` for state and a `Channel` for one-shot effects.
- Platform-specific work goes through `expect`/`actual` in `core:platform` (Firebase init, `generateId()`).
- DI bootstrap is `initAppKoin { ... }` in `composeApp/commonMain`, called from `PaniniApplication.onCreate` (Android) and `IosKoinKt.doInitKoin()` from Swift's `iOSApp.init` (iOS).
- The `panini.currentUserId` Koin qualifier bridges album/duplicates modules to `AuthApi` without those modules importing `:feature:auth:api` directly. It caches the first non-null user id so repeated lookups are instant.
- The catalog seed JSON lives in `composeApp/src/commonMain/composeResources/files/catalog_seed.json` (~20 stickers). Remote Firebase entries override the seed by `id`. Expand the seed as you finish documenting the real 670-sticker album.

## Known gaps / future work

- Catalog seed is a 20-entry placeholder. Replace with the full World Cup 2026 sticker list.
- UI is intentionally minimal Material 3 — polish pass is deferred to a later phase.
- iOS `allTests` requires a full Xcode toolchain (not just CLT).
- No push notifications when a friend posts a relevant duplicate (future enhancement).
