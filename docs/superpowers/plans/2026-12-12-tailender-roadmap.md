# Tailender build roadmap (v1, 2026-12-12)

This is the order we build the first release in. It is split into milestones, and each milestone ends in software that runs on real phones. **Only Milestone 0 has a step-by-step plan so far** ([2026-12-12-m0-foundations-and-risk-tests.md](2026-12-12-m0-foundations-and-risk-tests.md)). Each later milestone gets its own detailed plan when the previous one is done, so it can use what we learned along the way.

**Sources:** [DESIGN-SPEC.md](../../DESIGN-SPEC.md) (what to build, screen by screen), [TECH-STACK.md](../../TECH-STACK.md) (how), [PRODUCT-PROPOSAL.md](../../PRODUCT-PROPOSAL.md) §0 (owner decisions, which override the rest).

## What the first release is

The first release covers the design spec's 34 screens, with these limits taken from the owner decisions:
- The co-rider is **rules-first**. Alerts and the fixed voice questions run on the phone. There's no LLM in this release, and the AI ride planner is V2.
- **Multi-day tours are deferred**, so there are no night halts.
- **Club scope is ride operations only.** Sign-ups and payments stay on WhatsApp and Forms.
- **India only.** English and Hindi.
- **Not in this release:** expenses and UPI, photos, crash detection, templates, and changing stops during a ride. These are V2 in the proposal.

## Milestones

Rough sizes assume one developer working with agents. They are estimates, not commitments.

| # | Milestone | Ends with (shown on real phones) | Design spec screens | Size |
|---|---|---|---|---|
| **0** | **Foundations and risk tests** | The repo builds on both platforms. Four risk tests have a written pass or fail, each with its fallback: live updates on iPhone, 8-hour background location, battery, and the Google map in a dead zone | none | 2 weeks |
| 1 | Accounts and clubs | Sign in with Google or an email code; profile and garage with colour; clubs (lead and rider views); settings; the theme system (Night, Day, Automatic) built from the tokens | Profile and garage, Settings and privacy, Clubs, Join from the invite (sign-in part), First run | 2 weeks |
| 2 | Plan and invite | Create a ride: stops from Google Places, route from the Routes API, free-text stops parsed by rules, reorder with times recomputed; roles; invite link and ride code; joining as a guest; the get-ready checklist | Plan a ride, Route on the map, Add a stop, Invite and roles, Join from the invite, Get ready to ride, Ride morning | 3 weeks |
| 3 | Live ride core | Roll out; the location service on both platforms; batched uploads, offline queue and server snapshots; the map with riders and the strip; rider sheet; honest "Estimated" states; offline and location-off screens; ongoing notification and Live Activity | Lead view, Rider view, Tap a rider, You're offline, Location is off, Ride in progress | 4 weeks |
| 4 | Stops and status | Automatic check-in by geofence, including with no signal; at a stop; leaving the stop countdown; quick status taps and "Someone needs help"; regroup alert; message everyone; glance mode | At a stop, Check in with no signal, Leaving the stop, Someone needs help, Glance mode, Lobby and check-in | 3 weeks |
| 5 | Safety | Emergency contacts with WhatsApp opt-in; hold for SOS; sending SOS online and offline; the follow link web page; help on the way; Alerts | Emergency contacts, Hold for SOS, After SOS is sent, Help on the way, Follow link, Alerts | 3 weeks |
| 6 | Co-rider v1 (rules-first) | Proactive alerts on the phone (spread, late, sunset, low battery); the suggest-then-approve flow; fixed voice questions in English and Hindi, using on-device speech where available and buttons otherwise; spoken answers in earphones | Co-rider suggests, lead approves, Ask by voice | 2 weeks |
| 7 | After the ride | Recap, replay with the spread chart, plan vs actual with "Copy plan with new times", share card | Recap, Replay on the map, Plan vs actual, Share card | 2 weeks |
| 8 | Pilot release | Play internal testing and TestFlight; Play foreground-service declaration with demo video; privacy policy, Download my data, Delete account; crash reporting; Hindi review; one real club ride | none | 2 weeks |

About 23 weeks in total. Milestones 5 and 6 depend only on 3 and 4, so they can run in parallel if a second developer joins.

## Order of dependencies

```
0 ──▶ 1 ──▶ 2 ──▶ 3 ──▶ 4 ──▶ 5 ──▶ 8
                         └──▶ 6 ──▶ 7 ──┘
```

## Decisions this roadmap makes (owner can override)

- **One repo for everything.** `ride-app/` holds `shared/` (Kotlin Multiplatform core), `androidApp/`, `iosApp/`, `supabase/` (migrations and Edge Functions) and `web/follow/` (the follow link page). It starts from JetBrains' official Kotlin Multiplatform template, keeping native UI on each platform.
- **The follow link is a static page on our own domain** (tailender.app). It reads one ride's data from Supabase with a token that expires. We don't serve it from an Edge Function, because hosting a web page is not what Edge Functions are for.
- **Google API calls run in the shared core** through Ktor, with API keys restricted to our app IDs. If keys get abused, they move behind an Edge Function.
- **Every milestone has a real-device test.** Location, background and offline behaviour can't be proven in a simulator, so each milestone's plan ends with a written check on at least one Android phone with an aggressive battery killer (Xiaomi, Realme or Vivo) and one iPhone.

## Owner tasks (not code; Claude won't create accounts or pay)

| When | Task | Cost |
|---|---|---|
| Before M0 | Create a Supabase project (free plan) | Free |
| Before M0 | Create a Google Cloud project with billing in INR and India pricing; turn on Maps SDK for Android and iOS, Routes API and Places API (New); set a daily quota cap | Free within caps |
| Before M0 | Apple Developer Program, needed for TestFlight and for installs that don't expire after 7 days | $99 a year |
| Before M1 | Google OAuth client for sign-in; an email provider (SMTP) for sign-in codes | Free tier |
| Before M5 | Meta business verification and WhatsApp Business account in INR; submit the opt-in and SOS templates | Per message |
| Before M5 | Register tailender.app (follow link domain) | About ₹900–1,700 a year |
| Before M8 | Google Play Console | $25 once |
| Ongoing | Find a pilot club ([PILOT-OUTREACH.md](../../PILOT-OUTREACH.md)) | — |
| Early | Apply for Apple's crash-detection entitlement (for V2) | Free |
