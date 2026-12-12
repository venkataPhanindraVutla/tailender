# Tech stack recommendation (v0.1, 2026-12-11)

Constraints from the owner: native apps (Kotlin + Swift); 2–30 riders; clubs first; signal often drops for 20+ min; phone mostly mounted; voice through earphones; AI suggests and the lead approves.

Items marked **(verify)** come from research summaries rather than primary docs. Confirm them before building.

## Owner decisions (2026-12-11) — these override the tables below

| Topic | Decision |
|---|---|
| Backend | **Supabase first** (Postgres + PostGIS, Auth, Realtime). **Migrate to Go + Postgres** as it grows. Realtime and sync sit behind an interface in the shared core so the migration is a swap, not a rewrite |
| Codebase | **Kotlin Multiplatform shared core** (ride state, ETA/estimate maths, offline queue, sync, API client via supabase-kt, which is KMP and so also avoids the Swift SDK reconnect bug) + **native UI**: Jetpack Compose (Android), SwiftUI (iOS) |
| AI v1 | **Rules first.** Proactive alerts and fixed push-to-talk questions run on the device with no LLM, so they work offline. LLM (Claude) only for the ride-planning builder and, later, free-form questions |
| Languages at launch | **English + Hindi** (UI + voice). Telugu and others later |
| Bluetooth relay | Dropped |
| SOS to emergency contacts | **WhatsApp Business API** (2026-12-12): a utility template with the rider's name, the status and a live follow link, sent from an Edge Function. Recipients must opt in first, so adding a contact sends them a one-time "reply YES" message. **(verify: India utility-template rate, template approval time, and provider: Meta Cloud API direct vs Gupshup/Interakt)** |
| Platforms | **Android first; iPhone riders on a web page** (owner, 2026-12-12). The web page uses the same Supabase Realtime channel as the app, browser location (`watchPosition`) and the Screen Wake Lock API, so it shares location only while open and on screen. Accepted risk. The iOS app (SwiftUI) is paused until the Apple Developer Program is paid; the shared core keeps compiling for iOS so it can resume |
| Maps | **Google Maps Platform** for the map, places and routes (owner, 2026-12-12; replaces MapLibre + PMTiles + Ola). Reason: Ola's terms ban AI use and may exclude safety apps. Cost: free at our scale on India pricing. **Trade-off:** Google maps can't be downloaded for offline use, see Offline |

## Summary

| Layer | Pick | Why |
|---|---|---|
| Android | Kotlin, Jetpack Compose, FusedLocationProvider in a `location` foreground service, Room as the local queue | Standard. The foreground service avoids the `ACCESS_BACKGROUND_LOCATION` permission |
| iOS | Swift, SwiftUI, `CLLocationUpdate.liveUpdates` + `CLBackgroundActivitySession`, **When-In-Use only** | No "Always" permission needed, so App Review is easier |
| Map rendering | **Maps SDK for Android / iOS, without a map ID**: unlimited and free. Night/Day styles through the SDK's JSON styling; rider dots as plain markers (Advanced Markers and cloud styling need a map ID, which is billed per map load) | Free, familiar map, best Indian road data |
| Offline map | **None we control.** The SDK keeps its own short-lived tile cache; pre-fetching or storing tiles is not allowed. When signal drops, already-seen tiles may still show and riders keep their last-known and estimated positions | Accepted cost of using Google |
| Places / search | **Places API (New)** through the SDK: Autocomplete with sessions (session requests free), then one Place Details per chosen stop. We may store the **place ID** forever and **coordinates for up to 30 days**; names and other details must be fetched again, not stored. Our own stop label (e.g. "Chai stop") is our data | India free cap: 35,000 Place Details Pro a month (the name field is a Pro field) |
| Routing / ETA | **Routes API** Compute Routes when planning, route saved for the ride (well under 30 days). During the ride, ETA = remaining route distance ÷ recent speed, on the device | India free cap: 70,000 Compute Routes Essentials a month. Works offline once saved |
| Turn-by-turn | Hand off to **Google Maps** with a deep link to the next stop | Non-goal to rebuild navigation |
| Backend | **Supabase**: Postgres + PostGIS, Auth, Realtime broadcast/presence, Edge Functions | Least ops for a small team, with official Kotlin and Swift SDKs |
| Sign-in | **Google sign-in** and a **6-digit code by email**, both built into Supabase Auth (decided 2026-12-12). Google uses the native button (Credential Manager on Android, Google Sign-In on iOS) and hands Supabase the ID token. Email codes go out through our own SMTP provider, because Supabase's built-in mailer is only meant for testing. Phone number is an optional, unverified profile field for the "Call" buttons. **Later:** WhatsApp or SMS codes once riders are using the app | Bootstrap: no DLT registration, no per-SMS cost. **iOS check:** Apple's guideline 4.8 may require Sign in with Apple next to Google |
| Push | FCM + APNs for status, SOS and broadcasts | Arrives even when the app is in the background |
| AI co-rider | On-device speech-to-text and text-to-speech → **Claude Haiku 5.5** (`claude-haiku-5-5`, $0.10 in / $0.50 out per million tokens) with tool use when online → canned on-device alerts when offline. **Sarvam** (Saaras speech-to-text, Bulbul text-to-speech) for Hindi/Telugu | Fast, works on weak signal, and handles Indian languages |

## How live location flows (keeps cost about 10× lower)

```
rider phone ──(batch of points every 5–10 s, queued offline in Room/SQLite)──▶ Supabase RPC
                                                                                │
                                         PostGIS: last position, track, stop arrivals
                                                                                │
                      server job: one snapshot per ride every ~5 s ──▶ Realtime broadcast
                                                                                │
                     every rider in the ride ◀──────────────────────────────────┘
on reconnect: upload the queued points, then fetch the latest snapshot (realtime drops missed messages)
```

We don't rebroadcast every point to every rider. That would be about N×N messages, roughly 32 msg/s for a 15-rider ride, against roughly 3 msg/s with snapshots.

**Cost (estimate):** about $100–150/month at roughly 100 concurrent rides, plus email (free tier at first). **Scaling limit:** around 1–2k concurrent rides goes past Supabase Realtime's message ceiling. At that point we move fan-out to a small Go WebSocket service (about $300–600/month) and keep Supabase for auth and the database. Data never touches a map vendor.

## Offline: what changes from the owner's decision

| Fallback | Verdict |
|---|---|
| **Smart estimate** | ✅ v1. When a rider goes dark, move a faded dot along the planned route at their last speed, labelled "estimated · last seen 14 min ago" |
| **Stop check-in** | ✅ v1. Queued points upload on reconnect, so stop arrivals are filled in after the fact. The organizer sees "reached Chai Point 11:42 (synced late)" |
| **Rider-to-rider Bluetooth relay** | ❌ **Dropped by owner (2026-12-11).** iOS can't relay reliably in the background: its background adverts aren't visible to Android, and iOS↔iOS discovery takes seconds to minutes. Range between moving bikes is about 10–30 m, not 200 m. It only works with both apps open on screen. A mounted phone with the screen on makes that partly possible, but we can't depend on it |

Owner decision: relay dropped from the roadmap.

## Platform gotchas
- **Android OEM battery killers** (Xiaomi, Oppo/Realme, Vivo, OnePlus): during onboarding, show steps per brand (Autostart, "No restrictions" battery setting, lock the app in recents). Write the track to disk every few seconds so a killed app loses nothing. Play Console requires the foreground-service declaration plus a short demo video.
- **iOS:** the blue location pill shows while the app is in the background. That is expected and fine.
- **Battery:** GPS with the screen off costs roughly 5–6% per hour (weak source: OsmAnd docs). A mounted phone with the screen on costs much more; measure it ourselves. Mitigation: high accuracy while moving, lower it at stops (geofence), and slow down uploads when the gap to the group is stable.
- **Crash detection (V2):** Apple's Crash Detection **is** available through SafetyKit with an entitlement Apple grants on request (`com.apple.developer.severe-vehicular-crash-event`), iPhone 14 and later, one app per device. Apply for it. Android has no equivalent, so build our own there (and as the iOS fallback): high-g impact + stillness + speed drop → 45 s countdown the rider can cancel. False positives (dropped phone, potholes) are the main risk.

## Watch list
- **Google Navigation Connect API** (preview, Aug 2026): riders navigate in Google Maps or Waze, and our backend receives their live location, ETA and **off-track alerts** ("Ravi missed the turn"). This fits our hand-off-to-Google-Maps design almost exactly, but it's aimed at fleets, it's server-side only, pricing is unknown, and there's no offline support. Revisit when it's generally available. It could replace our own ETA maths for online riders.
- Google **Isochrones API** (preview): "where can the group reach in 45 min". Could drive "regroup point" suggestions later. Not needed for v1.

## Verification (2026-12-12)

Checked against official docs, pricing pages and GitHub on 2026-12-12. ✅ confirmed · ⚠️ partly · ❓ unconfirmed. Figures from vendor blogs rather than primary sources are marked ⚠️.

| Claim | Result | What we found |
|---|---|---|
| Google Maps: free usage | ✅ | Since 1 Mar 2025 each SKU has its own monthly free cap instead of the $200 credit ([categories](https://developers.google.com/maps/billing-and-pricing/pricing-categories)). Global: Essentials 10,000, Pro 5,000, Enterprise 1,000. **India pricing** (billing and main use in India, billed in INR): Essentials 70,000, Pro 35,000, Enterprise 7,000, Map Tiles 700,000. Maps SDK for Android/iOS without a map ID is free with no cap |
| Google Maps: price after the free cap (India) | ✅ | Compute Routes Essentials $1.50 per 1,000, Place Details Pro $5.10 per 1,000; lower rates past 5M a month ([India pricing](https://developers.google.com/maps/billing-and-pricing/pricing-india)). Autocomplete session requests are free when the session ends in Place Details |
| Google Maps: our usage fits the free tier | ⚠️ | Estimate: ~4 stops and ~2 route calls per ride plan, so roughly 8,000 planned rides a month before Places costs start. Viewing a stop name again costs another Place Details call, because names can't be stored. Measure in the pilot |
| Google Maps: storing results | ✅ | Place IDs can be stored indefinitely; coordinates from Places, Routes and Geocoding for up to 30 days; other content not at all ([service terms](https://cloud.google.com/maps-platform/terms/maps-service-terms), [Places policies](https://developers.google.com/maps/documentation/places/web-service/policies)). Ride plans keep place IDs plus our own labels; past rides use our own GPS tracks |
| Google Maps: used with our AI planner | ⚠️ | The terms ban using Maps content to **train or improve** AI models ([terms](https://cloud.google.com/maps-platform/terms)). Sending stop names to Claude at plan time is not training, and Anthropic doesn't train on API data by default. Much safer than Ola's outright ban, but keep Google content out of logs or datasets used to tune prompts |
| Google Maps: no non-Google maps | ✅ | Google places and routes may not be shown on or near a non-Google map ([terms](https://cloud.google.com/maps-platform/terms) §3(e)). So the offline MapLibre/PMTiles map is out, not an add-on |
| Google Maps: "high risk activities" | ⚠️ | Banned: uses where failure "could reasonably lead to death, serious injury". Google's example is weaponry, so ordinary ride apps are common, but SOS must never depend on the map. SOS sends text and a link even if Maps fails |
| ~~Ola Maps~~ (dropped 2026-12-12): 100k free calls per API per month | ✅ | Confirmed on the [pricing page](https://maps.olakrutrim.com/pricing). After that, per 1,000: Autocomplete ₹56, Directions ₹199 (Basic ₹99), dynamic map loads ₹141. Billing moved to prepaid credits on 1 Sep 2026 ([notice](https://maps.olakrutrim.com/pricing/update-2026)), so re-check rates before launch |
| Ola Maps: we may store place results and show them on our own MapLibre map | ⚠️ | Read the [platform terms](https://maps.olakrutrim.com/legal-docs/terms-conditions-2026.pdf) (effective 4 May 2024) on 2026-12-12. **Showing on our own map is allowed:** §6(a)VIII lets us layer and combine our and third-party content with Ola results "for display" and for "a route or search result", if the source can be told apart and attributed. **Storing is not addressed:** no clause allows or bans caching; Ola content may be used only "as specified" (§4(b)iii). Riders seeing a shared plan is fine, since they are end users of our app; handing Ola data to anyone else is not (§6(a)X) |
| Ola Maps: may be used with our AI planner | ❌ | **No.** §6(a)XV bans using Ola products "in connection with" any AI system, naming natural language processing and generative AI. So Ola places and routes must never go to Claude. Either the AI planner uses a non-Ola source, or the AI only turns words into a list of stop names and the app looks them up separately (still "in connection with", so ask Ola) |
| Ola Maps: allowed for a safety app | ⚠️ | §6(a)XVII bans products "where the use or failure of the service could lead to death, personal injury". Ride planning and SOS could be read that way. Ask Ola in writing |
| Ola Maps: other terms | ✅ | Attribution "Ola Maps" linked to openstreetmap.org/copyright (§15). Must stay on current SDK and API versions (§6(a)XII). A phone mounted on the bike is fine; built-in vehicle systems are not (§6(b)). Ola can end the agreement on 15 days' notice, or close the account after 6 months without use (§11) |
| Ola SDKs are MapLibre-based | ⚠️ | Android SDK 1.8.6 is MapLibre (depends on MapLibre 11.13.1), shipped as a local `.aar`. iOS basis and release dates not found. We only need Ola's REST APIs, not its map SDK |
| MapLibre Native reads PMTiles | ✅ | Since Android 11.8.0 ([release](https://github.com/maplibre/maplibre-native/releases/tag/android-v11.8.0)); iOS support ships in the same line (⚠️). Open 2026 bugs (memory leak #4852, stale header #4786, low-zoom rendering #5017), so test on devices |
| India PMTiles extract size | ❓ | No published figure. Measure with `pmtiles extract … --bbox=68.1,6.7,97.4,35.5 --maxzoom=… --dry-run`. Per-ride corridors keep downloads small. OSM attribution required (ODbL) |
| MapLibre offline regions | ⚠️ | `OfflineManager` exists; default limit 6,000 tiles per app, which can be raised. Reading a downloaded PMTiles file directly avoids offline packs |
| Android: `location` foreground service without `ACCESS_BACKGROUND_LOCATION` | ✅ | Works if started while the app is visible ([docs](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start)). Needs `FOREGROUND_SERVICE_LOCATION` and a Play Console declaration with a demo video; our use case is "user-initiated location sharing" ([Play policy](https://support.google.com/googleplay/android-developer/answer/13392821)) |
| iOS: When-In-Use + `CLBackgroundActivitySession` keeps location for hours | ✅ / ⚠️ | iOS 17+, start the session in the foreground, re-create it on relaunch ([Apple sample](https://developer.apple.com/documentation/corelocation/supporting-live-updates-in-swiftui-and-mac-catalyst-apps)). A forum report says an iOS 27 beta stops deliveries after 2–5 min. **Test a full 8-hour ride on a real device** |
| iOS Live Activity for "ride in progress" | ⚠️ | Push updates supported. An activity lasts up to 8 h active, so long rides must restart it |
| On-device Hindi speech recognition | ❓ | Android: no primary source shows hi-IN on-device on typical phones; ML Kit GenAI speech (beta) lists hi-IN but its advanced mode is Gemini Nano phones only. iOS: no authoritative list. **Test on real devices.** If it fails, voice questions need signal (Sarvam), and offline riders use the buttons |
| GPS battery 5–10% per hour | ⚠️ | Only weak figures (~5–6%/h, screen off). Run our own 200 km test, screen on and off |
| SafetyKit crash events unavailable | ❌ | Wrong: available with an Apple entitlement on request ([SafetyKit](https://developer.apple.com/documentation/safetykit)) |
| supabase-kt is mature enough | ⚠️ | 3.9.0 (3 Nov 2026), frequent releases. Auth on iOS confirmed; **Realtime on the iOS KMP target not confirmed**, so spike it first |
| Supabase Swift SDK reconnect bug (2.36.0) | ✅ moot | We use supabase-kt. The Swift SDK's reconnect issues are closed in 2.55.x |
| DLT registration (deferred: sign-in is Google + email) | ⚠️ | Register entity, then sender header, then templates. About ₹5,900 one-time (sources disagree which operator charges), 3–7 working days. Check fees on the operator portal |
| OTP SMS cost (deferred) | ✅ | MSG91 ₹0.25 → ₹0.18 by volume + 18% GST ([pricing](https://www.msg91.com/in/pricing/otp)). Twilio India is $0.0832 per SMS, far more |
| WhatsApp pricing | ⚠️ | Per delivered message since 1 Jul 2025 ([Meta](https://developers.facebook.com/docs/whatsapp/pricing)). India utility and authentication ₹0.115, marketing ₹0.86 (press figures). Create the WhatsApp Business account in INR |
| SOS alert counts as a "utility" template | ⚠️ | Likely, not guaranteed: Meta can recategorise it as marketing (₹0.86). Submit early and check the category |
| Emergency contacts must opt in | ✅ | The recipient must agree, naming the business ([Meta](https://developers.facebook.com/docs/whatsapp/overview/getting-opt-in)). Our "reply YES" design fits; a rider agreeing on the contact's behalf is not enough |
| Template review time | ✅ | Up to 24 hours |
| Claude Haiku pricing | ✅ | Claude Haiku 5.5: $0.10 in / $0.50 out per million tokens (prompts up to 100K). A planner turn of ~3K tokens in and ~1K out costs about $0.001. Thinking is on by default; set effort to `low` for the planner |
| Claude Haiku latency for short tool-use turns | ❓ | Not measured. Measure once the planner prompt exists |

### Still open before building

1. **Google Maps setup:** a billing account with India pricing (INR), API keys restricted to our app IDs, and a per-day quota cap so a bug can't run up a bill.
2. **Realtime on iOS through supabase-kt.** A one-day spike: broadcast and presence on a real iPhone.
3. **An 8-hour background location test** on iOS 17+ and two Android brands (one with an aggressive battery killer).
4. **Battery on a real ride**, mounted with the screen on.
5. **On-device Hindi speech recognition** on a mid-range Android and an iPhone.
6. **How the live map behaves in a dead zone** with only Google's own cache: test on a ghat road.
7. **WhatsApp template category** for the SOS alert, and Meta business verification.
8. **Sign-in setup:** an SMTP provider for email codes, the Google OAuth client, and whether App Review needs Sign in with Apple.
9. **Apply for Apple's crash-event entitlement** early; approval criteria aren't published.
