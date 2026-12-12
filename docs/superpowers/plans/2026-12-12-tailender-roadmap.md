# Tailender build roadmap (v2, 2026-12-12: Android first)

This is the order we build the first release in. It is split into milestones, and each milestone ends in software that runs on real phones. **Only Milestone 0 has a step-by-step plan so far** ([2026-12-12-m0-foundations-and-risk-tests.md](2026-12-12-m0-foundations-and-risk-tests.md)). Each later milestone gets its own detailed plan when the previous one is done, so it can use what we learned along the way.

**Sources:** [DESIGN-SPEC.md](../../DESIGN-SPEC.md) (what to build, screen by screen), [TECH-STACK.md](../../TECH-STACK.md) (how), [PRODUCT-PROPOSAL.md](../../PRODUCT-PROPOSAL.md) §0 (owner decisions, which override the rest).

## Change in v2: Android first, iPhone riders on the web (owner, 2026-12-12)

- **The Android app is the product** for the first release.
- **iPhone riders use a web page** opened from the same invite link. They see the live map and can **share their location only while the page stays open**. The page keeps the screen awake, but when the phone locks or they switch apps, their dot stops. The owner accepts this risk.
- **Everyone sees it honestly:** a web rider shows as "On web · live while open" with "last seen" once they go quiet. The app never presents a web rider's old position as live.
- **The iOS app is paused, not dropped.** The shared Kotlin core keeps building for iOS, so resuming costs only the SwiftUI screens. Resume when the owner pays the Apple Developer Program and iPhone riders ask for it.
- **The web page also serves family.** The same page in read-only mode is the follow link that SOS and "share my ride" send.

## What the first release is

The first release covers the design spec's screens on Android, plus the web rider page, with these limits from the owner decisions:
- The co-rider is **rules-first**. Alerts and the fixed voice questions run on the phone. No LLM in this release; the AI ride planner is V2.
- **Multi-day tours are deferred.**
- **Club scope is ride operations only.** Sign-ups and payments stay on WhatsApp and Forms.
- **India only.** English and Hindi.
- **Not in this release:** expenses and UPI, photos, crash detection, templates, changing stops during a ride, and the native iOS app.

## Milestones

Rough sizes assume one developer working with agents. They are estimates, not commitments.

| # | Milestone | Ends with (shown on real phones) | Size |
|---|---|---|---|
| **0** | **Foundations and risk tests** | Done in code: skeleton, Android test app (live updates, 8-hour background location, battery, Google map). Still to do: a **web rider test page (S5)**, then the phone runs. S1 becomes Android ↔ Android and Android ↔ web. S5: on an iPhone in Safari, how long sharing keeps going with the page open and the screen awake, what happens on lock and app switch, battery per hour | 1 week |
| 1 | Accounts and clubs | Sign in with Google or an email code; profile and garage with colour; clubs (lead and rider views); settings; Night, Day and Automatic themes from the tokens | 1.5 weeks |
| 2 | Plan and invite | Create a ride: stops from Google Places, route from the Routes API, free-text stops parsed by rules, reorder with times recomputed; roles; invite link and ride code; joining as a guest; the get-ready checklist. **The invite link opens a small web landing page:** Android → install the app, iPhone → continue on the web | 2.5 weeks |
| 3 | Live ride core | Roll out; the location foreground service; batched uploads, offline queue and server snapshots; the map with riders and the strip; rider sheet; honest "Estimated" states; offline and location-off screens; ongoing notification | 3 weeks |
| 4 | **Web rider page** (new) | Open the invite on an iPhone, sign in (Google or email code), join the ride; live map with every rider (Maps JavaScript API, same Night/Day styles); "Share my location while this page is open" with the screen kept awake; quick status taps; the honest web-rider state everyone sees; the read-only follow view for family. Starts by designing these 3–4 screens on the canvas | 2.5 weeks |
| 5 | Stops and status | Automatic check-in by geofence, including with no signal; at a stop; leaving the stop countdown; quick status and "Someone needs help"; regroup alert; message everyone; glance mode. Web riders get check-in and status while the page is open | 2.5 weeks |
| 6 | Safety | Emergency contacts with WhatsApp opt-in; hold for SOS; sending SOS online and offline; help on the way; Alerts. Web riders can send SOS while the page is open | 2.5 weeks |
| 7 | Co-rider v1 (rules-first, Android) | Proactive alerts (spread, late, sunset, low battery); suggest-then-approve; fixed voice questions in English and Hindi; spoken answers in earphones | 2 weeks |
| 8 | After the ride | Recap, replay with the spread chart, plan vs actual with "Copy plan with new times", share card. The recap also opens on the web | 1.5 weeks |
| 9 | Pilot release | Builds to friends through Firebase App Distribution (free), or Play internal testing; Play foreground-service declaration with demo video; web page live on tailender.app; privacy policy, Download my data, Delete account; crash reporting; Hindi review; one real club ride | 1.5 weeks |

About 21 weeks in total.

## Order of dependencies

```
0 ──▶ 1 ──▶ 2 ──▶ 3 ──▶ 4 ──▶ 5 ──▶ 6 ──▶ 9
                         └──▶ 7 ──▶ 8 ──────┘
```

## Accepted risks (owner, 2026-12-12)

| Risk | What riders see | Mitigation |
|---|---|---|
| A web rider's location stops when their screen locks or they switch apps | Their dot turns to "last seen 4 min ago" | The page keeps the screen awake (Screen Wake Lock), asks them to mount the phone with the page open, and shows a banner when sharing has stopped |
| Screen on for the whole ride drains the iPhone fast | — | S5 measures it; the page suggests a power bank |
| Web riders miss alerts when the page isn't open | No regroup or "leaving the stop" alert | The lead and the Android riders still see them; the web rider sees them on return |
| Maps JavaScript API bills every web map load (unlike the mobile SDK) | — | A few web riders per ride stay far under the free monthly cap; set a daily quota cap |

## Decisions this roadmap makes (owner can override)

- **One repo for everything.** `ride-app/` holds `shared/` (Kotlin Multiplatform core), `androidApp/`, `iosApp/` (paused), `supabase/` (migrations and Edge Functions) and `web/` (the web rider page, follow view and invite landing page).
- **The web page talks to the same backend as the app:** same Supabase Realtime channel (`ride:{id}`, event `pos`), same tables and security rules. Its stack (plain TypeScript + supabase-js, or Kotlin/JS reusing the shared core) is compared and chosen in Milestone 4's plan.
- **The web page is static, on our own domain** (tailender.app), on a free static host.
- **Google API calls run in the shared core** through Ktor, with API keys restricted to our app IDs and the web domain.
- **Every milestone has a real-device test** on at least one Android phone with an aggressive battery killer (Xiaomi, Realme or Vivo); from M4, also an iPhone in Safari.

## Owner tasks (not code; Claude won't create accounts or pay)

| When | Task | Cost |
|---|---|---|
| Before M0 runs | Create a Supabase project (free plan), turn on anonymous sign-ins | Free |
| Before M0 runs | Google Cloud project with billing in INR; turn on Maps SDK for Android, Maps JavaScript API, Routes API and Places API (New); set a daily quota cap | Free within caps |
| Before sharing builds | Firebase project for App Distribution (free), or send the APK directly | Free |
| Before M1 | Google OAuth client for sign-in; an email provider (SMTP) for sign-in codes | Free tier |
| Before M4 | Register tailender.app | About ₹900–1,700 a year |
| Before M6 | Meta business verification and WhatsApp Business account in INR; submit the opt-in and SOS templates | Per message |
| Before M9 (optional) | Google Play Console | $25 once |
| When iPhone riders need the app | Apple Developer Program; resume the iOS app | $99 a year |
| Ongoing | Find a pilot club ([PILOT-OUTREACH.md](../../PILOT-OUTREACH.md)) | — |
