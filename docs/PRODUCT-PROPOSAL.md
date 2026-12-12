# Tailender — Product Proposal (v0.1, 2026-12-11)

> Name: **Tailender** (chosen 2026-12-11; tailender.app + tailender.in looked free, so confirm at a registrar and run a trademark search). Some mentions of "Convoy" below are from the earlier draft.

## 0. Owner decisions (2026-12-11) — these override the rest of the doc where they disagree

| Topic | Decision |
|---|---|
| Phone on ride | Mostly mounted, plus voice alerts |
| Pains to solve | All four: waiting blind, plan changes lost, safety worry, planning & money |
| Group size | 2 to 30 riders |
| Platforms | **Native apps**: Kotlin (Android) and Swift (iOS). Backend and maps SDK still to be researched |
| Audio | Earphones or nothing (few intercoms). Voice goes through earphones, with a loud on-screen fallback |
| Signal | Often lose signal for 20+ min. Build: **smart estimate** and **check-in at stops**. Bluetooth relay **dropped** after research. No SMS |
| Plan edits | **Lead + co-leads** (the lead grants edit rights). Everyone else can suggest |
| Ride types | Day rides **and** multi-day tours, so night halts are in v1 |
| Live screen | **Map first**. The ribbon becomes a compact gap/next-stop strip on top of the map |
| AI co-rider | **Suggests; lead or co-lead approves** with one tap |
| First users | **Clubs & organizers**, 20–30 rider rides |
| Club v1 scope | **Ride ops only**: rider list, roles (lead, co-leads, sweep, marshals), check-in at the start, broadcast, live map, stops. Sign-ups and payments stay on WhatsApp/Forms for now |
| Who pays | **Organizer per event.** Small rides are free. Larger events (e.g. more than 10 riders) are paid |
| Pilot club | None yet. Finding one is a priority before building. Outreach plan: [PILOT-OUTREACH.md](PILOT-OUTREACH.md) (2026-12-12) |
| Platforms for the first release | **Android app first; iPhone riders use a web page** (2026-12-12). Bootstrap: no $99 Apple fee yet. The web page lets iPhone riders follow the ride and share their location **only while the page stays open** (screen kept awake). Owner accepts the risk: their dot stops when the screen locks or they switch apps, and everyone sees that honestly. The iOS app is paused, not dropped; the shared core keeps building for iOS |
| Sign-in | **Google + 6-digit email code** (2026-12-12). Bootstrap: no SMS cost or DLT. WhatsApp or SMS codes later |
| SOS to emergency contacts | **WhatsApp message + live follow link** through the WhatsApp Business API (2026-12-12). No SMS |
| Launch market | **India only.** SOS calls 108; numbers by country come with expansion (2026-12-12) |
| Multi-day tours | **Deferred** (2026-12-12). Overrides "night halts in v1" below |
| Name | **Tailender**. tailender.app and tailender.in confirmed unregistered on 2026-12-12; tailender.com is taken (since 2020). No exact trademark found in a web search; a formal search is still needed |

## 1. The problem

Friends ride to a place together on bikes that go at different speeds. Within an hour the group has split up:

- Fast riders get to the tea stop 25 minutes early and wait without knowing how far back the others are.
- Slow riders don't know which dhaba was picked, or whether the group already left it.
- Nobody knows if someone stopped because they got a puncture, ran out of fuel, got stopped by police, or just took a photo.
- The plan (start → tea → breakfast → fuel → lunch → destination) lives in a WhatsApp message and changes on the road by phone call, which riders can't take while riding.
- WhatsApp or Google Maps live location shows dots on a map. It doesn't show the dots against **the plan**.

**The core insight:** riders don't need a better map. They need to know **where everyone is on today's plan**: who has reached which stop, how far apart the group is, and when everyone will meet up at the next stop.

## 2. Vision

**"Ride apart, arrive together."**

Convoy turns a ride into a shared, live plan. Every rider is shown as a dot moving along the route between planned stops. A quiet AI co-rider keeps an eye on the group and only speaks when it matters ("Ravi is 18 min behind. Wait at Chai Point instead of pushing on to lunch.").

Success = a crew that used to make five phone calls per ride makes zero.

### Goals
- See every rider's position and gap at a glance, against the planned stops.
- Make stops the main unit: who is there, who is coming, how long until everyone arrives.
- Riders never need to type or unlock the phone while riding.
- Friends can join with one link in under 30 seconds, without filling a sign-up form.

### Non-goals (for now)
- Turn-by-turn navigation. Google Maps does it better. We hand off to it.
- Building a social network or feed.
- Planning routes around twisty roads (Calimoto/Kurviger already do this).

### Anti-goals (failure even if it "works")
- Draining the battery so badly that nobody uses it on a 300 km ride.
- Showing anyone's location outside a ride. Sharing turns off automatically when the ride ends.
- Ads or notifications that distract someone while they are riding.
- Selling location data. Never.

## 3. Market scan

| App | What it is | Gap for us |
|---|---|---|
| WhatsApp / Google Maps live location | Free and everyone already has it | Only shows dots on a map: no stops, no gaps, no plan, and it times out |
| [Asteride](https://play.google.com/store/apps/details?id=com.asteride) (India) | Rider community + live group map + tours | Community- and tour-heavy. The live map is one feature among many |
| [WingManX](https://apps.apple.com/in/app/wingmanx/id6479581088) (India) | Group rides, live tracking, rider verification | Generic feature list, no stop-centric view |
| [RideCrew](https://play.google.com/store/apps/details?id=com.ridecrew), [Packt Moto](https://apps.apple.com/app/id6758781386), [Group Ride](https://apps.apple.com/app/id6756597994) | Live group map, SOS, voice chat | Built around the map. Busy screens |
| [REVER](https://apps.apple.com/app/id975571447), [Cardo Ride](https://apps.apple.com/app/id1087005682?mt=8), [EatSleepRIDE](https://apps.apple.com/us/app/id541036952) | Navigation + route apps with paid live sharing | Built for solo navigation. Group features are paid add-ons |
| Royal Enfield app | Bike-connected nav + trip stats | Tied to one brand, not built around the group |

**What we take from this:** live group tracking is now common. No app makes *the plan and the stops* the main thing, gives the group an AI that watches the gaps, or looks calm and premium. We win on **clarity and coordination**, not on having more features.

## 4. Feature set

Tags: **[MVP]** first release · **[V2]** next · **[V3]** later

### A. Plan a ride
- **[MVP]** Create a ride: name, start point, destination, date and time.
- **[MVP]** Add stops in order, each with a type (☕ tea · 🍳 breakfast · ⛽ fuel · 🍛 lunch · 📸 viewpoint · 🛏 night halt) and a planned arrival time.
- **[MVP]** Invite by link or QR code. Invitees join as guests (name + bike only) and can sign up later.
- **[MVP]** Roles: **Lead** and **Sweep** (last rider). The ribbon highlights both.
- **[V2]** AI plan builder: type "Hyderabad → Srisailam Saturday 5am, two chai stops, lunch before the ghat" and get a draft plan with real places.
- **[V2]** Save rides as templates you can repeat ("Sunday breakfast loop").
- **[V3]** Multi-day tours with night halts.

### B. Live ride (the core)
- **[MVP]** **Ribbon view** (signature screen): the route drawn as a single line from start to destination, stops as nodes, riders as coloured dots on it, with the time gap between the first and last rider.
- **[MVP]** Map view: the same data on a map.
- **[MVP]** Rider card: speed, distance and ETA to the next stop, battery %, last seen. Tap to call.
- **[MVP]** **Quick status** (one tap, large buttons that work with gloves): ⛽ Fuel · 🔧 Puncture/Breakdown · 🚓 Stopped · ☕ Break · 🆘 SOS. Everyone gets an alert straight away.
- **[MVP]** **Auto stop detection**: a rider is marked "arrived" when they come within about 150 m of a stop and stay there. The stop shows how many have arrived (e.g. "4/6 here").
- **[MVP]** **Regroup alert**: when the gap gets bigger than a set limit (e.g. 15 min), the lead gets a suggestion to wait.
- **[MVP]** "Open in Google Maps" for navigation to the next stop.
- **[MVP]** Works with poor signal: the last known position is shown faded with "2 min ago", and positions are queued and sent when the rider is back online.
- **[V2]** Change a stop during the ride ("Lunch moved to Hotel X") and push the change to everyone.
- **[V2]** Crash detection (phone sensors: a hard stop followed by no movement) → countdown → alert to the crew and an emergency contact.
- **[V2]** Follow link for family: a web page that needs no app or login and expires when the ride ends.

### C. AI co-rider (voice first, quiet by default)
- **[V2]** Push to talk with a big on-screen button or the headset/intercom button: "How far is Ravi?", "Where's the next fuel?", "Will we make lunch by 1?".
- **[V2]** Proactive, spoken only for things that matter:
  - The group is spreading out → suggests where to regroup.
  - Running late → offers to re-plan ("40 min behind, swap lunch to Dhaba Y, 12 km closer?").
  - Sunset or weather risk ("Sunset 6:12 pm, 90 km to go").
  - Someone's battery is below 15%.
- **[V2]** Finds stops on the go ("good chai in the next 20 km").
- **[V3]** Writes the ride story for the recap.

### D. Stops and money
- **[V2]** Add an expense at a stop (fuel, food, toll). It is split automatically within the ride, with settle-up through UPI links.
- **[V2]** Photos tagged to each stop.

### E. After the ride
- **[MVP]** Ride recap: route, distance, time, stops, who arrived where and when.
- **[V2]** A shareable recap card or reel (Instagram-ready). This is the main growth loop.
- **[V3]** Crew stats: rides together, km together, "always first to chai".

### F. Crew and profile
- **[MVP]** Crews (saved friend groups), profile, garage (bike, rider colour).
- **[MVP]** Privacy: location is shared **only during an active ride** and stops automatically.

## 5. Screens

1. **Welcome / join**: Google sign-in or an email code, or "Join ride" from a link as a guest.
2. **Home**: next ride (large card), crews, past rides.
3. **Create ride**: destination → stops (drag to reorder) → time → invite.
4. **Lobby (before the start)**: who has joined, ready check, meetup point, countdown.
5. **Live — Ribbon** (default during the ride).
6. **Live — Map**.
7. **Rider sheet** (bottom sheet).
8. **Stop sheet**: who is here, who is coming and their ETAs, expenses, photos.
9. **Quick status / SOS** overlay.
10. **AI co-rider**: voice orb plus a transcript of what was said.
11. **Alerts / ride feed**: a timeline of events ("Kiran reached Chai Point · 7:42").
12. **Ride recap** plus a share card.
13. **Crew**, **Profile & Garage**, **Settings & Privacy**.
14. **Follow link** (web, for family).

Ribbon view sketch:

```
 Srisailam Run                         ⟳ live   ▣ map
 ───────────────────────────────────────────────────
  START ●━━━━━━━━━━━━●━━━━━━━━━━━━━━━━●━━━━━━━━━◎ SRISAILAM
       Hyd        ☕ Chai Pt        🍛 Lunch       142 km
                  4/6 here          ETA 12:40
          ◉R            ◉◉◉◉   ◉K
        Ravi  ↑ 18 min gap ↑  Kiran (lead)
 ───────────────────────────────────────────────────
  Next: Chai Point · everyone in ~18 min
  [ ⛽ ] [ 🔧 ] [ ☕ ] [ 🚓 ]            [ 🆘 ]
               ( 🎙 hold to ask )
```

## 6. Design direction — "Instrument cluster"

The app should feel like a premium bike's TFT dashboard: calm, dark, precise, readable in one glance at 60 km/h.

**Principles**
1. **One glance, one answer.** Each screen during the ride answers one question in under a second.
2. **The plan is the interface.** The ribbon comes first and the map second.
3. **Glove-proof.** Touch targets of at least 64 px during the ride, no small text, no swipe-only actions.
4. **Quiet until it matters.** Colour and motion are saved for status changes.
5. **Sunlight first.** A high-contrast Day theme for afternoon sun and a Night theme for dawn starts. During a ride the theme switches on its own based on time of day.

**Visual language (proposed)**
- **Colour:** Night uses graphite `#0C0D0F` and soft white `#F2F2EE`. Day uses paper `#F7F6F2` and ink `#111`. One signal accent, **Indicator Amber** `#FFB020` (the turn-signal colour), only for "act now". SOS red `#FF3B30`. Each rider gets one colour from a set of 8 that are easy to tell apart, including for colour-blind riders.
- **Type:** Geist for UI text and Geist Mono for numbers (ETAs, km, gaps) so digits don't jump around as they change. Large numbers are the hero element, like a speedometer.
- **Shape:** soft 20 px cards, thin 1 px hairlines, no heavy shadows. The ribbon line is the main graphic element across the brand (logo, recap cards, loading states).
- **Motion:** rider dots glide smoothly between updates, a stop pulses once when someone arrives, the AI orb breathes while listening. Nothing loops just for decoration. Motion respects the OS "reduce motion" setting.
- **Voice/tone:** short and calm, like a good ride captain. "Kiran's at chai. You're 9 min out." No exclamation marks, no emoji spam.

## 7. Monetization (later, but designed in from day one)

**Rule:** the core (plan, live ribbon, stops, status, SOS) is **free forever for small crews**. If it isn't, friends go back to WhatsApp.

1. **Convoy Pro** (per rider, ~₹99/mo or ₹799/yr): AI co-rider, crash detection, offline maps, multi-day tours, recap reels, unlimited history.
2. **Ride Pass** (~₹49 per ride): one person unlocks Pro for the whole crew for that ride. Works well with Indian group payment habits ("I'll pay this time").
3. **Clubs and organizers** (B2B SaaS): riding clubs and tour operators running 20–200 rider events get registration, fee collection, marshal roles, a check-in list, and a broadcast channel. We take a small cut of tickets.
4. **Partner stops** (clearly labelled): rider-friendly dhabas, cafés, fuel pumps and service centres along popular routes pay to be suggested as stops or to offer crew deals ("10% off for Convoy crews"). This only shows up while planning or when the AI is asked, never as a pop-up while riding.
5. **Brand sponsorships**: gear, helmet and intercom makers, tyre brands, OEMs, insurers. Ideas: sponsored ride challenges ("Ghat Season by <brand>"), per-trip ride insurance, roadside assistance as an affiliate add-on.

## 8. Open questions for the owner

See the chat. They cover how the phone is used during the ride, crew size and phone mix, intercoms, scope (just friends or clubs too), and the name.

## 9. Name shortlist (checked 2026-12-11, light check only)

`.com` is taken for every candidate, so plan around `.app` and `.in`. Before committing: confirm at a registrar and run a proper trademark search (India + USPTO).

| Name | .app | .in | Store conflicts | Notes |
|---|---|---|---|---|
| **Tailender** | free | free | none | Cricket slang for the last batters, so "nobody left behind". Indians get it straight away; it's less obvious abroad |
| **Jatha** | free | free | none | Punjabi for a group travelling together. Short. Niche outside North India |
| **Kafila** | taken | taken | small | Hindi/Urdu for caravan. Would need `getkafila.app` |
| **Regroup** | taken | taken | calendar app + notification software | Says exactly what the app does. `regroupride.app` looks free |
| Convoy, Tether, Chalo, Rallypoint, Huddle | — | — | real conflicts | Out |
