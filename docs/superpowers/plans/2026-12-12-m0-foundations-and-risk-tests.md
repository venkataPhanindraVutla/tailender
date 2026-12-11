# Milestone 0: Foundations and Risk Tests Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A Tailender repo that builds on Android and iOS, plus four risk tests on real phones, each ending in a written pass or fail with its fallback, before any product feature is built.

**Architecture:** Kotlin Multiplatform from JetBrains' official template. A `shared` module holds the logic both apps use (supabase-kt realtime, the Routes API client, track analysis). `androidApp` (Jetpack Compose) and `iosApp` (SwiftUI) are thin native shells. The risk-test screens live under a `spike` package in each app and are deleted at the end of Milestone 3; the shared code they prove (`PolylineCodec`, `TrackSummary`, `RoutesClient`) is kept.

**Tech Stack:** Kotlin Multiplatform, supabase-kt 3.9.x (`realtime-kt`, `auth-kt`), Ktor (OkHttp on Android, Darwin on iOS), kotlinx.serialization, FusedLocationProvider, CoreLocation `CLLocationUpdate.liveUpdates` and `CLBackgroundActivitySession`, Google Maps SDK for Android (`maps-compose`) and iOS (Swift Package Manager), Google Routes API.

**Spec:** [../../TECH-STACK.md](../../TECH-STACK.md) (Verification and "Still open before building"), [../../DESIGN-SPEC.md](../../DESIGN-SPEC.md), roadmap [2026-12-12-tailender-roadmap.md](2026-12-12-tailender-roadmap.md)

## Global Constraints

- iOS minimum **17.0**; location permission **When-In-Use only**, never "Always".
- Android: location through a foreground service of type `location`; **never request `ACCESS_BACKGROUND_LOCATION`**; minSdk 26, targetSdk 36.
- Google Maps SDK **without a map ID** (keeps map loads free); Night/Day look through JSON styling.
- Routes API requests ask only for `routes.polyline.encodedPolyline,routes.distanceMeters,routes.duration`, so they bill as Compute Routes Essentials.
- API keys and Supabase keys never committed: Android reads them from `local.properties`, iOS from `iosApp/Config/Secrets.xcconfig` (both gitignored).
- Package / bundle id: `app.tailender`.
- Location is shared only during a ride. The risk tests run only while a test is started by hand.
- Real-device tests only for location, background and battery. A simulator result doesn't count.

## Review Focus

1. **Battery killer stops the app** (Xiaomi, Realme, Vivo): the 8-hour test must show the gap, not hide it. `TrackSummary` reports the longest gap and every gap over 30 s.
2. **Signal drops mid-ride, then returns** (tunnel, ghat): realtime must recover without restarting the app. The S1 test turns on airplane mode for 60 s, then checks that messages start flowing again.
3. **Precise location turned off** (iOS "Precise: Off", Android approximate): fixes arrive but are kilometres wide. `TrackSummary` counts fixes with accuracy worse than 100 m, and the test notes how the app behaves.
4. **iOS ends the app in the background, then relaunches it:** the background session must restart. The iOS app delegate re-creates `CLBackgroundActivitySession` on launch, and the 8-hour test log shows whether it did.
5. **Fixes arrive out of order or duplicated** (queued, then flushed): `TrackSummary` sorts by time and drops exact duplicates before measuring gaps.

---

## Owner prerequisites (do before Task 3)

Claude doesn't create accounts or pay. These are the owner's to do:
- [ ] Supabase project on the free plan. Put its URL and anon key in `local.properties` and `Secrets.xcconfig` (Task 1 creates both).
- [ ] Google Cloud project with billing in INR (India pricing). Turn on Maps SDK for Android, Maps SDK for iOS and Routes API. Create two API keys: Android, restricted to package `app.tailender` and the debug SHA-1; iOS, restricted to bundle `app.tailender`. Set a daily quota cap on Routes API (suggested: 500 requests a day).
- [ ] Test phones: one iPhone on iOS 17 or later; one Pixel or Samsung; one Xiaomi, Realme or Vivo.

---

### Task 1: Repo and Kotlin Multiplatform skeleton

**Files:**
- Create: `ride-app/` (whole project from the template), `.gitignore`, `README.md`
- Create: `local.properties.example`, `iosApp/Config/Secrets.xcconfig.example`
- Test: `shared/src/commonTest/kotlin/app/tailender/SmokeTest.kt`

**Interfaces:**
- Produces: modules `:shared`, `:androidApp`, Xcode project `iosApp/iosApp.xcodeproj` linking the `Shared` framework; `BuildConfig.SUPABASE_URL`, `BuildConfig.SUPABASE_ANON_KEY`, `BuildConfig.MAPS_API_KEY` on Android; `Info.plist` keys `SUPABASE_URL`, `SUPABASE_ANON_KEY`, `MAPS_API_KEY` on iOS.

- [ ] **Step 1:** `git init` in `ride-app/`, keeping the existing `docs/` and `mockups/`.
- [ ] **Step 2:** Generate the project with the official Kotlin Multiplatform wizard (kmp.jetbrains.com): Android and iOS targets, **"Share UI" off** (SwiftUI on iOS), package `app.tailender`. Unzip into `ride-app/`. If the wizard names the Android module something other than `androidApp`, rename it to `androidApp`. Make no other changes to the template's build files except the ones below.
- [ ] **Step 3:** Set Android `minSdk = 26`, `targetSdk = 36`; iOS deployment target 17.0.
- [ ] **Step 4:** Add the keys to `BuildConfig`, read from `local.properties`; add the three keys to Info.plist from `Secrets.xcconfig`. Commit the `.example` files with empty values; gitignore the real files.
- [ ] **Step 5:** Write `SmokeTest.kt` with one test, `greetingMentionsPlatform`, asserting the template's greeting contains `"Android"` or `"iOS"`.
- [ ] **Step 6:** Run `./gradlew :shared:allTests :androidApp:assembleDebug`. Expected: BUILD SUCCESSFUL.
- [ ] **Step 7:** Run `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'generic/platform=iOS Simulator' build`. Expected: BUILD SUCCEEDED.
- [ ] **Step 8:** Commit: `chore: kotlin multiplatform skeleton from the official template`.

### Task 2: Track summary (shared, used by tests S2 and S3)

**Files:**
- Create: `shared/src/commonMain/kotlin/app/tailender/track/Fix.kt`, `TrackSummary.kt`
- Test: `shared/src/commonTest/kotlin/app/tailender/track/TrackSummaryTest.kt`

**Interfaces:**
- Produces:
  - `@Serializable data class Fix(val tMillis: Long, val lat: Double, val lng: Double, val accuracyM: Double, val speedMps: Double?, val batteryPct: Int, val screenOn: Boolean)`
  - `data class TrackSummary(val fixCount: Int, val durationMs: Long, val longestGapMs: Long, val gapsOver30s: Int, val coarseFixes: Int, val batteryPctPerHourScreenOff: Double?, val batteryPctPerHourScreenOn: Double?)`
  - `fun summarize(fixes: List<Fix>): TrackSummary`
  - `fun Fix.toCsvLine(): String` and `fun parseCsvLine(line: String): Fix?` (columns in field order, `speedMps` empty when null; returns null for a malformed line)

- [ ] **Step 1: Write the failing tests** in `TrackSummaryTest.kt`:
  - `emptyTrack`: `summarize(emptyList())` returns `TrackSummary(0, 0, 0, 0, 0, null, null)`.
  - `gapsAreMeasuredAfterSortingAndDedup`: fixes at t = 0, 10 000, 10 000 (duplicate), 5 000 (out of order), 50 000 → `fixCount == 4`, `longestGapMs == 40_000`, `gapsOver30s == 1`, `durationMs == 50_000`.
  - `coarseFixesCounted`: accuracies 5.0, 150.0, 99.9, 100.1 → `coarseFixes == 2`.
  - `batteryDrainSplitByScreen`: fixes (t, screen, battery) = (0, off, 100), (3 600 000, off, 94), (3 600 001, on, 94), (7 200 001, on, 80) → `batteryPctPerHourScreenOff == 6.0`, `batteryPctPerHourScreenOn == 14.0`. The mixed pair in the middle counts for neither.
  - `csvRoundTrip`: a `Fix` with `speedMps = null` survives `parseCsvLine(fix.toCsvLine())` unchanged, and `parseCsvLine("garbage")` is null.
- [ ] **Step 2:** Run `./gradlew :shared:allTests`. Expected: FAIL, unresolved references.
- [ ] **Step 3:** Implement in `TrackSummary.kt`. "Coarse" means `accuracyM > 100`. Battery drain per hour for a screen state = drop in percent across consecutive fix pairs where both fixes have that state ÷ hours spanned by those pairs; null when no such pair exists.
- [ ] **Step 4:** Run `./gradlew :shared:allTests`. Expected: PASS.
- [ ] **Step 5:** Commit: `feat(shared): track summary for location and battery tests`.

### Task 3: Risk test S1, live updates on iPhone through supabase-kt

**Files:**
- Create: `shared/src/commonMain/kotlin/app/tailender/spike/RealtimeProbe.kt`, `SupabaseFactory.kt`
- Create: `androidApp/src/main/kotlin/app/tailender/spike/RealtimeSpikeScreen.kt`
- Create: `iosApp/iosApp/Spike/RealtimeSpikeView.swift`
- Create: `docs/spikes/S1-realtime-ios.md`
- Modify: `shared/build.gradle.kts` (supabase-kt BOM 3.9.x with `realtime-kt` and `auth-kt`; `ktor-client-okhttp` for Android, `ktor-client-darwin` for iOS; kotlinx.serialization)

**Interfaces:**
- Consumes: Task 1 keys.
- Produces:
  - `fun createSupabase(url: String, anonKey: String): SupabaseClient`
  - `@Serializable data class ProbePosition(val riderId: String, val lat: Double, val lng: Double, val sentAtMillis: Long)`
  - `class RealtimeProbe(client: SupabaseClient)` with `suspend fun join(rideId: String, riderId: String)`, `suspend fun send(p: ProbePosition)`, `val incoming: Flow<ProbePosition>`, `val peers: StateFlow<Set<String>>`, `suspend fun leave()`, `val status: StateFlow<String>` (the channel status as text)

- [ ] **Step 1:** Implement `RealtimeProbe` using one broadcast channel `ride:{rideId}`: event `pos` for positions, and presence keyed by `riderId`. Sign in anonymously (turn on anonymous sign-ins in the Supabase project). Expose Flows to Swift with the template's existing approach (SKIE or KMP-NativeCoroutines if the template has one; otherwise a callback wrapper `fun watch(onEach: (ProbePosition) -> Unit): Closeable`).
- [ ] **Step 2:** Build both spike screens: a ride id field, Join, a "send my position every 5 s" switch, the list of peers, the last 20 messages with how many ms each took (receive time − `sentAtMillis`), and the channel status.
- [ ] **Step 3:** Run the device test and record it in `S1-realtime-ios.md`. Use one iPhone and one Android phone on mobile data, same ride id, for 20 minutes:
  - Each phone sees the other in peers and receives its messages.
  - Median delay **≤ 2 s**.
  - Airplane mode on the iPhone for 60 s, then off: messages resume within **10 s** without restarting the app. Repeat 3 times.
  - iPhone app in the background for 5 min, then back in front: it rejoins within 10 s.
- [ ] **Step 4:** Write the verdict at the top of `S1-realtime-ios.md`: **PASS**, or **FAIL plus the fallback**. Fallback order: (a) restart the channel ourselves when the status stays not-subscribed for over 10 s; (b) use supabase-swift for realtime on iOS only, behind the same `RealtimeProbe` interface.
- [ ] **Step 5:** Commit: `spike: S1 realtime on iOS via supabase-kt`.

### Task 4: Risk tests S2 and S3, 8-hour background location and battery

**Files:**
- Create: `androidApp/src/main/kotlin/app/tailender/spike/RideLocationService.kt`, `LocationSpikeScreen.kt`
- Modify: `androidApp/src/main/AndroidManifest.xml`
- Create: `iosApp/iosApp/Spike/RideLocationSession.swift`, `LocationSpikeView.swift`, `AppDelegate.swift`
- Modify: `iosApp/iosApp/Info.plist`
- Create: `docs/spikes/S2-background-location.md`, `docs/spikes/S3-battery.md`

**Interfaces:**
- Consumes: Task 2 `Fix`, `toCsvLine`, `parseCsvLine`, `summarize`.
- Produces: each app writes `track-<startMillis>.csv` in its files directory, one `Fix` per line, and shows `summarize()` of the current file on the spike screen.

- [ ] **Step 1 (Android):** Manifest: `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_LOCATION`, `POST_NOTIFICATIONS`; service `RideLocationService` with `android:foregroundServiceType="location"`. **No `ACCESS_BACKGROUND_LOCATION`.**
- [ ] **Step 2 (Android):** `RideLocationService` starts only from the visible spike screen's Start button. It shows an ongoing notification ("Test ride · sharing location") and requests FusedLocationProvider `PRIORITY_HIGH_ACCURACY` every 5 s. It appends each fix with battery % (`BatteryManager.BATTERY_PROPERTY_CAPACITY`) and screen state (`PowerManager.isInteractive`), flushing to disk on each write. Stop ends the service.
- [ ] **Step 3 (iOS):** Info.plist: `NSLocationWhenInUseUsageDescription` ("Tailender shares your location with your ride group only while a ride is on."), `UIBackgroundModes` = `location`. Request `requestWhenInUseAuthorization()` only.
- [ ] **Step 4 (iOS):** `RideLocationSession`: on Start, while the app is in the foreground, create `CLBackgroundActivitySession` and start iterating `CLLocationUpdate.liveUpdates()`; the loop keeps running after the app goes to the background. For each update with a location, append a `Fix` with battery from `UIDevice.current.batteryLevel` (monitoring on) and screen state from `UIApplication.shared.isProtectedDataAvailable` (a proxy: false only once the phone locks). Save "test running" in UserDefaults. `AppDelegate.application(_:didFinishLaunchingWithOptions:)` re-creates the session and restarts the updates when that flag is set. Write a `RELAUNCHED` marker line to the CSV, which `parseCsvLine` skips as malformed.
- [ ] **Step 5:** Build both and check a 10-minute indoor run with the screen locked. Fixes keep arriving.
- [ ] **Step 6:** Run the device tests and record them in `S2-background-location.md` and `S3-battery.md`:
  - **S2:** 8 hours on each phone: iPhone; Pixel or Samsung; Xiaomi, Realme or Vivo with default battery settings, then again after the battery-saver steps the app will show. Phone mounted or in a bag, screen locked, on a real ride or 8 hours of daily movement. Record `TrackSummary`, any `RELAUNCHED` lines, and the iOS version. **Pass: longest gap ≤ 60 s while moving, and the test survives 8 h on the iPhone and the Pixel or Samsung.** The battery-killer phone is allowed to fail with default settings; the result decides which battery-saver steps onboarding shows.
  - **S3:** From the same runs, record `batteryPctPerHourScreenOff`, plus one 1-hour run with the screen on (map visible, brightness at 75 %). There's no pass bar, because this is measurement. Flag if screen-off drain is over **10 % per hour** (the high end of TECH-STACK's estimate).
- [ ] **Step 7:** Write the verdict at the top of each file. S2 fallback if iOS stops delivering: also run `startMonitoringSignificantLocationChanges` as a wake-up net and re-check. If that fails, re-plan the iOS live approach before Milestone 3.
- [ ] **Step 8:** Commit: `spike: S2/S3 8-hour background location and battery`.

### Task 5: Risk test S4, the Google map, our styles, and a dead zone

**Files:**
- Create: `shared/src/commonMain/kotlin/app/tailender/maps/PolylineCodec.kt`, `RoutesClient.kt`
- Test: `shared/src/commonTest/kotlin/app/tailender/maps/PolylineCodecTest.kt`, `RoutesClientTest.kt`
- Create: `androidApp/src/main/kotlin/app/tailender/spike/MapSpikeScreen.kt`, `androidApp/src/main/res/raw/map_night.json`, `map_day.json`
- Create: `iosApp/iosApp/Spike/MapSpikeView.swift`, `iosApp/iosApp/Resources/map_night.json`, `map_day.json`
- Create: `docs/spikes/S4-google-map.md`

**Interfaces:**
- Produces:
  - `data class LatLng(val lat: Double, val lng: Double)`
  - `fun decodePolyline(encoded: String): List<LatLng>`
  - `data class RouteResult(val points: List<LatLng>, val distanceMeters: Int, val durationSeconds: Int)`
  - `class RoutesClient(http: HttpClient, apiKey: String, appIdHeader: Pair<String, String>)` with `suspend fun computeRoute(origin: LatLng, destination: LatLng, stops: List<LatLng>): RouteResult`

- [ ] **Step 1: Write the failing tests.**
  - `PolylineCodecTest.decodesGoogleReferenceExample`: `` decodePolyline("_p~iF~ps|U_ulLnnqC_mqNvxq`@") `` equals `[LatLng(38.5, -120.2), LatLng(40.7, -120.95), LatLng(43.252, -126.453)]`, within 1e-5.
  - `PolylineCodecTest.emptyString`: returns an empty list.
  - `RoutesClientTest.sendsEssentialsFieldMaskAndParses` (Ktor `MockEngine`): the request goes to `https://routes.googleapis.com/directions/v2:computeRoutes` with header `X-Goog-FieldMask: routes.polyline.encodedPolyline,routes.distanceMeters,routes.duration`, header `X-Goog-Api-Key`, and the app-id header. Origin, destination and `intermediates` are in the body. A canned response with `"distanceMeters": 212000, "duration": "14400s"` and the reference polyline parses to `RouteResult(<3 points>, 212000, 14400)`.
  - `RoutesClientTest.httpErrorThrows`: a 403 response throws `RoutesException` with the status code.
- [ ] **Step 2:** Run `./gradlew :shared:allTests`. Expected: FAIL.
- [ ] **Step 3:** Implement `decodePolyline` (Google's encoded polyline format, precision 1e5) and `RoutesClient`. The app-id header is `X-Android-Package` plus `X-Android-Cert` on Android, or `X-Ios-Bundle-Identifier` on iOS, because the keys are app-restricted. Add `class RoutesException(val status: Int, message: String) : Exception(message)`.
- [ ] **Step 4:** Run `./gradlew :shared:allTests`. Expected: PASS.
- [ ] **Step 5:** Build the two JSON styles from DESIGN-SPEC §5.8 map tokens (`map-bg`, `map-road`, `map-major`, `map-water`, `map-contour`, for Night and Day). Hide points of interest except fuel and food.
- [ ] **Step 6:** Build both spike screens with **no map ID**: Android uses `maps-compose` with `MapStyleOptions`; iOS uses `GMSMapView` in a `UIViewRepresentable` with `GMSMapStyle`. Show a Night/Day toggle, the route Hyderabad (17.385, 78.4867) → Srisailam (16.0726, 78.8687) from `computeRoute`, and 8 rider markers in colours r1–r8 moving along it every second.
- [ ] **Step 7:** Run the device test and record it in `S4-google-map.md`:
  - Both styles render and match the canvas closely enough. Add screenshots.
  - **Dead zone:** load the full route online, zoomed to ride level. Then turn on airplane mode and pan along the route at zoom 12 and 15. Record which tiles render, which go blank, and whether markers and the route line still draw (they should, since we draw them).
  - The next day, Cloud Console billing shows Maps SDK loads at **₹0** and Routes calls under the free cap.
- [ ] **Step 8:** Write the verdict at the top. **Pass:** styles work without a map ID, and in a dead zone the route line and rider markers stay visible. Blank tiles are expected and accepted (owner decision). If markers or the route don't draw offline, plan a "no map" offline view for Milestone 3.
- [ ] **Step 9:** Commit: `spike: S4 google map styles, routes client, dead-zone behaviour`.

### Task 6: Results and go/no-go

**Files:**
- Create: `docs/spikes/RESULTS.md`
- Modify: `docs/TECH-STACK.md` (Verification table and "Still open before building")

- [ ] **Step 1:** In `RESULTS.md`, write one line per test: verdict, key number, and fallback taken, if any. Then **GO** or **NO-GO** for Milestone 1. NO-GO means S1 or S2 failed with no working fallback.
- [ ] **Step 2:** Update TECH-STACK.md: move items 2, 3, 4 and 6 of "Still open before building" into the Verification table with their results and dates. Item 5 (on-device Hindi speech) stays open; Milestone 6 tests it.
- [ ] **Step 3:** Commit: `docs: milestone 0 risk test results`.
- [ ] **Step 4:** The owner reviews `RESULTS.md` before the Milestone 1 plan is written.
