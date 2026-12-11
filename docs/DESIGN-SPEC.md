# Tailender — Design spec (v1.0, 2026-12-12)

The source of truth for how Tailender looks, moves and behaves. Builders work from this document and the design canvas together.

- **Canvas:** https://claude.ai/artifact/UC5kjG78WBdXeBBwa4qw61. The Foundations page holds tokens, motion and components; the Mobile flows page holds 34 screens on 12 boards.
- **Related:** [PRODUCT-PROPOSAL.md](PRODUCT-PROPOSAL.md) (what and why) and [TECH-STACK.md](TECH-STACK.md) (how it's built). Where this spec and §6 "Design direction" of the proposal disagree, this spec wins. Its values were tested on the screens.
- **Platforms:** native UI on Jetpack Compose (Android) and SwiftUI (iOS) over a shared KMP core. Tokens below are platform-neutral. CSS names are used because the canvas is built in HTML.

---

## 1. Intent

Riders on a group ride need to know **where everyone is against today's plan**, in a one-second glance from a handlebar mount, with gloves on, in sun or before dawn, often without signal.

The interface should feel like a good motorcycle dashboard: calm, precise, and quiet until something needs a decision. The amber dot in the logo is the tail-ender, the rider nobody leaves behind.

### Design goals
1. Every riding screen answers one question: where is everyone, against the plan.
2. Riders never type or unlock the phone while riding. Voice and big buttons cover everything.
3. The interface is honest. An estimate says it's an estimate, and silence is never shown as safety.
4. It works in both Indian afternoon sun and 04:30 starts, so there are two equal themes.

### Anti-goals (a failure even if it works)
- A busy, map-app look with layers, toolbars and badges.
- Decorative motion, or anything that pulls a rider's eyes for longer than a glance.
- Colour-only status that colour-blind riders or riders in glare can't read.
- An SOS that a bump can fire, or a bump can cancel.

---

## 2. Principles

| Principle | What it means on screen |
|---|---|
| **One glance, one answer** | Each riding screen answers one question. Glance mode reduces it to one number. |
| **Map first, plan on top** | The live screen is a map. A strip over it carries the plan: next stop, how many are there, the gap. |
| **Glove-proof** | Riding controls are 60–72 px and sit in the thumb zone. No swipe-only actions while riding. |
| **Amber means act** | The signal colour appears only when something needs a decision or attention. |
| **Quiet until it matters** | Things that change all the time move gently. Rare, important moments get the motion. |

### Laws of UX, and where each applies

| Law | Rule in Tailender | Where it shows |
|---|---|---|
| Fitts's law | Big targets near the thumb. Quick status buttons are 72 px at the bottom edge, and SOS is the widest red target. | Live controls, glance mode |
| Bigger hit areas | Taps land in the gaps too. Rider dots are 30 px but answer taps in a 48 px circle. Rows are tappable across their full width. | Map dots, all lists |
| Hick's law | While riding: four statuses (Fuel, Puncture, Break, Police) plus SOS, and nothing else. One primary button per view. | Live controls, every screen |
| Miller's law | Three numbers on the strip. Stop sheets split riders into "Here" and "Arriving". Lobby shows one count, then short rows. | Strip, stop sheet, lobby |
| Doherty threshold | Feedback in under 100 ms. A status tap presses in at once and shows "Sent to 17 riders" before the server answers. | Status taps, check-in |
| Postel's law | Messy in, clean out. "chai twice, tiffin early, fuel before ghat" becomes ordered stops with times. Sign-in is one tap with Google, or a code sent to any email. | Plan a ride, join |
| Jakob's law | Works like Maps. Pinch, drag and bottom sheets behave as riders expect. Navigate opens Google Maps. | All map screens |
| Frequency of use | Common things barely move. Dots glide with no bounce; only arrivals, alerts and SOS animate with character. | Live map |

---

## 3. Tokens

Two equal themes. **Components use semantic tokens only**: switching theme is `data-theme="day"` on the screen root (a theme scope in Compose and SwiftUI) and nothing else.

### 3.1 Colour: Night (default; dawn starts and night)

| Token | Value | Use |
|---|---|---|
| `bg` | `#0B0C0E` | Screen background |
| `surface` | `#141619` | Cards, sheets, strip |
| `surface-raised` | `#1C1F23` | Buttons, tiles, chips, the selected segment |
| `surface-inset` | `#0F1113` | Segmented control track, inset fields |
| `surface-hover` / `surface-active` | `#22262B` / `#2B3036` | Pressed state, progress track, sheet handle |
| `border` / `border-strong` | `rgba(255,255,255,.08)` / `.18` | Hairlines / map pins, unfinished route |
| `border-focus` | `#FFB020` | Focus ring, the active OTP box |
| `text` / `text-secondary` / `text-muted` / `text-subtle` | `#F2F2EE` / `#C5C8CD` / `#959AA1` / `#60656C` | Text levels |
| `ink` / `on-ink` | `#F2F2EE` / `#0B0C0E` | Primary button and text on it |
| `signal` / `signal-text` / `signal-soft` / `on-signal` | `#FFB020` / `#FFC24D` / `rgba(255,176,32,.14)` / `#1A1203` | Act now |
| `success` / `success-soft` | `#3DD9A0` / `rgba(61,217,160,.14)` | Arrived, done, live |
| `danger` / `danger-soft` / `danger-fill` | `#FF6159` / `rgba(255,97,89,.13)` / `#E5352B` | SOS, needs help |
| `route` / `route-done` | `rgba(242,242,238,.42)` / `#F2F2EE` | Route still to ride / route ridden |
| `shadow-dot` / `shadow-lg` | `0 2px 6px rgba(0,0,0,.55)` / `0 18px 40px -12px rgba(0,0,0,.7)` | Dots and pins / things floating over the map |

### 3.2 Colour: Day (afternoon sun)

| Token | Value |
|---|---|
| `bg` | `#F2F1EC` |
| `surface` / `surface-raised` / `surface-inset` | `#FBFAF7` / `#FFFFFF` / `#E8E6E0` |
| `surface-hover` / `surface-active` | `#ECEAE4` / `#E2DFD8` |
| `border` / `border-strong` / `border-focus` | `rgba(16,17,19,.10)` / `.22` / `#B87300` |
| `text` / `text-secondary` / `text-muted` / `text-subtle` | `#101113` / `#383B40` / `#5B5F66` / `#8D9097` |
| `ink` / `on-ink` | `#101113` / `#FBFAF7` |
| `signal` / `signal-text` / `signal-soft` | `#FFB020` / `#8A5600` / `rgba(232,154,0,.16)` |
| `success` / `success-soft` | `#0B7F57` / `rgba(11,127,87,.12)` |
| `danger` / `danger-soft` / `danger-fill` | `#C8261C` / `rgba(200,38,28,.10)` / `#D92D20` |
| `route` / `route-done` | `rgba(16,17,19,.34)` / `#101113` |
| `shadow-dot` / `shadow-lg` | `0 2px 5px rgba(16,17,19,.28)` / `0 18px 40px -14px rgba(16,17,19,.35)` |

Day cards add a 1 px inner top highlight and a small soft shadow, because borders alone wash out in sun.

**Amber text on Day.** `#FFB020` fails contrast on paper, so amber *text* on Day always uses `signal-text` (`#8A5600`). Amber fills such as buttons and the spread band stay `#FFB020` with `on-signal` text.

### 3.3 Rider identity colours (same in both themes)

`r1 #5AA9FF` · `r2 #FF8A66` · `r3 #3DD9A0` · `r4 #B98CFF` · `r5 #FF7AB8` · `r6 #4FD6E8` · `r7 #B8E05A` · `r8 #E8C39E`. Initials on them are `#0B0C0E`.

- Colours mark **who**, never **state**. State always comes from the dot style and a word (§5.3).
- A rider keeps their colour for the whole ride; it's assigned at join. Past eight riders, colours repeat and the initials tell them apart.

### 3.4 Status rule

Status is always **a word plus a mark**, never colour alone: "Here" with a tick, "No signal" with a struck bar, "~11 min" for an estimate, "To do" next to an amber icon.

### 3.5 Type

| Style | Size / line / weight | Font | Use |
|---|---|---|---|
| Ride number | 44–58 / tight / 500, tracking −0.04em | Geist Mono | The hero number: "9" min, "1 h 40" |
| Glance number | up to ~120 / 500 | Geist Mono | Glance mode only |
| Title (h1) | 28 / 34 / 600, −0.025em | Geist | Screen titles |
| Section (h2) | 20 / 26 / 600, −0.015em | Geist | Sheet titles |
| Body | 15 / 22 / 400 | Geist | Default |
| Row name | 15.5 / 21 / 500 | Geist | List rows |
| Caption | 12.5 / 18 | Geist | Secondary row text |
| Eyebrow | 11 / 16 / 600, uppercase, +0.1em | Geist | Labels above numbers |

- **Geist Mono for every number that changes** (ETAs, km, gaps, times) with tabular figures, so digits don't jitter.
- **Nothing smaller than 11 px.** Riding screens use nothing smaller than 12.5 px.
- Sentence case everywhere.
- Hindi uses Noto Sans Devanagari at the same sizes, with line height +2 px. *(Builder's call: Geist has no Devanagari.)*

### 3.6 Space, shape, depth

- **4 px grid.** Screen gutters 20, card padding 16–20, sections 24–28 apart.
- **Radii:** chip 6 (pill chips use full), tile 10–14, button 14, card 20, sheet 28.
- **Depth comes from borders first.** Shadows only lift things that float over the map: the strip, sheets, floating buttons, dots and pins.

### 3.7 Motion tokens

| Token | Value | Use |
|---|---|---|
| `dur-press` | 90 ms | Button and status press scale |
| `dur-fast` | 150 ms | Colour and border changes |
| `dur-base` | 220 ms | Banners, chips, small reveals |
| `dur-max` | 280 ms | Sheets, the alert dropping in. **No UI move runs past 300 ms.** |
| `ease-out` | `cubic-bezier(.16,1,.3,1)` | Entrances |
| `ease-inout` | `cubic-bezier(.65,0,.35,1)` | Travel (dots along the road) |
| `ease-back` | `cubic-bezier(.34,1.56,.64,1)` | Arrival overshoot and the tick only |

The 300 ms cap covers interface moves. Dot travel between GPS updates and the 1.5 s SOS hold are durations of the event, not of UI chrome.

---

## 4. Motion

Every motion follows a Disney principle and has a **still rest state that still reads**. With the OS reduce-motion setting on, every animation jumps to that rest state.

| Moment | Principles | Spec |
|---|---|---|
| **Rider moves on the map** | Pose to pose, slow in and out, arcs | Each GPS fix is a key pose. The dot eases along the route polyline (never a straight line) with `ease-inout`, over the interval to the next expected fix. No bounce. |
| **Arrival at a stop** | Squash and stretch, follow-through, exaggeration | 420 ms: scale 0.4 → 1.18 × 0.86 (squash) → 0.94 × 1.06 → 1, origin at the bottom. One success-coloured ring ripples out over 700 ms. |
| **Estimated dot** (no signal) | Slow in and out | Same travel as a live dot, but advancing at the rider's last known speed. Dashed outline, no fill. |
| **Status alert drops in** | Anticipation, secondary action | 280 ms: lifts 6 px first, drops, overshoots 3 px, settles. The status icon (wrench) wiggles once over 360 ms, starting 260 ms in. |
| **Sheet / decision rises** | Staging | 280 ms `ease-out` from +36 px with fade. The map behind dims to a 52% black scrim. |
| **Hold for SOS** | Anticipation, staging | On press the button scales in; a ring fills over **1.5 s** (linear); everything else dims. Releasing early cancels. Haptic tick at start and a strong haptic on fire. |
| **Approve / done** | Follow-through | A tick draws in 260 ms with `ease-back`, starting after the sheet has closed. |
| **Listening** | Secondary action | Four amber bars breathe while voice is listening. The only looping motion in the app, and only while something is actively happening. |
| **Button press** | Timing | Scale 0.97 (status buttons 0.95) at 90 ms. No bounce: these happen often. |
| **Drag to reorder** | Solid drawing | The lifted row scales 1.02, tilts −0.6°, gains a deep shadow. Times recompute on drop. |

---

## 5. Components

Names match the canvas CSS classes (`t-*`) so builders can find them.

### 5.1 Buttons (`t-btn`)
- 56 px tall, radius 14, 16/600 label, full width by default.
- **Primary** (`ink` fill): **one per view**. Ghost (`surface-raised` with border): secondary. Signal (amber fill): only for an amber decision.
- **Labels say the outcome:** "Start ride", "Continue to Tiffin", "Approve · notify all", "I'll help", "Verify and join". Never "OK" or "Submit".
- Focus ring: 2 px `border-focus`, 2 px offset.

### 5.2 Riding controls
- **Quick status** (`t-qs`): a 4-column grid of 72 px tiles (Fuel, Puncture, Break, Police), icon above a 12.5 px label.
- **SOS** (`t-sos`): 60 px, danger outline and soft fill, label "Hold · SOS". It sits in a row with **Hold to ask** (`t-ask`, 60 px, ink fill, mic icon). SOS takes the 1 fr column and Ask the 1.25 fr column.
- **Controls panel** (`t-controls`): pinned to the bottom, radius 30 at the top, 32 px bottom padding for the home indicator.

### 5.3 Rider dot (`t-av dot`)
30 px disc with initials (10.5/700), a 3 px `bg` ring, `shadow-dot`, and an inner top highlight so it reads as a token sitting on the map. A 48 px invisible hit circle. A 26 px small variant for crowded clusters.

| State | Look | Word |
|---|---|---|
| Live (fix in the last 30 s) | Solid colour | — |
| Estimated (no signal) | Dashed outline in the rider's colour, see-through | "Estimated · last seen 06:30" |
| Needs help | Danger ring and a status badge | The status: "Puncture" |
| Arrived | Success ring | "Here" with a tick |
| Me | Solid, with a heading cone | "You" |

Clusters: when more than about four dots overlap, show the front dot and a `+7` count chip. Tapping it opens the stop or the group list.

### 5.4 The strip (`t-strip`)
Floats 52 px from the top, 12 px side margins, radius 20, 90% surface with an 18 px backdrop blur.
- Row 1: "LIVE" marker, ride name and role badge.
- Mini ribbon (`t-rib`): route line, stop nodes (past filled, current ringed, end square), rider dots on it; an estimated rider is dashed.
- **Three stats** (`t-stats`, columns 1.4 / 0.8 / 0.9 fr): next stop · how many are there · the third number.
  - Lead: **the gap**, front to back.
  - Rider: **their own ETA** ("You 9 min").

### 5.5 Sheets (`t-sheet`)
Bottom sheet, radius 28, 40 × 5 handle, behaves like the platform's map sheets (Jakob). Over a live map it adds the scrim only when it holds a decision.

### 5.6 Other parts
- **Card** (`t-card`): surface, 1 px border, radius 20.
- **Tile** (`t-tile`): a 40 px icon square.
- **Chip** (`t-chip`): 30 px pill. Selected chip = ink fill.
- **Segmented control:** inset track and raised selected segment, 36 px segments. Used for roles (Rider, Marshal, Sweep, Co-lead) and the Going, Maybe and Invited tabs.
- **Avatar stack** (`t-stack`): 30 px, overlapped by 9 px, with an outline in the surface colour.
- **Readiness bar** (`t-seg`): 18 segments, one per rider, success when ready.
- **Field:** 52 px, radius 14, surface fill. The email code is 6 boxes of 56 px, Geist Mono 24, with the active box in a 2 px focus border.
- **Map pin:** 32 px rounded square with a stop-type icon. Route pins are numbered 26 px circles; the destination pin is a flag.
- **Arrival zone:** dashed success circle with a soft fill, about 150 m radius at the stop.
- **Live banner** (Home): 64 px, ink fill, green live dot, "Srisailam Run · live", next stop and ETA, "Map" with a chevron.
- **Bottom nav:** Rides, Clubs, Profile. 84 px with a top hairline. The Rides tab carries a green dot while a ride is live.

### 5.7 Icons
Stroke icons on a 24 grid, 1.8 stroke, round caps and joins, drawn at 22 px. Every icon-only button has an accessibility label ("Back to the plan", "Navigate to the meetup", "Play replay").

### 5.8 Map style
- Google Maps JSON style (no map ID, so map loads stay free) with two variants that follow the theme tokens: `map-bg`, `map-road`, `map-major`, `map-water`, `map-contour`.
- The route is drawn by the app, not the tiles: `route-done` for the part ridden, `route` for the rest, 3.5 px wide.
- Town labels are quiet. Highway shields (NH765) stay visible because riders navigate by them.

---

## 6. Screens

34 screens in flow order. Each one names its theme on the canvas, but every screen must work in both themes.

### 1 · Before the ride

| Screen | Must do |
|---|---|
| **Home: next ride** | The next ride fills most of the screen, with the plan previewed as a ribbon. One primary button. |
| **Plan a ride** | Free-text in ("chai twice, tiffin early, fuel before ghat"), clean ordered stops out with times (Postel). Rules-first parsing; the LLM planner is v2 (TECH-STACK). The lead assigns co-lead, sweep and marshals. |
| **Lobby and check-in** | Who's at the meetup and who's on the way, one count then short rows (Miller), and one button to roll out. |
| **Route on the map** | All stops numbered on one overview map, with distance, ride time and stay time for each leg. Drag to reorder; times recompute on drop. |
| **Add a stop** | Search **along the route only**, between the two neighbouring stops. Filters: Along route, Tea, Tiffin, Fuel. Each result shows km off the route, arrival time, and **which side of the road** it's on. Primary: "Add as stop N". |
| **Invite and roles** | Share one link plus a ride code. Club members join straight away; the lead approves outsiders. Tabs: Going, Maybe, Invited. Tap a rider to pick a role in a segmented control. |
| **Join from the invite** | The link opens the ride summary. Then one tap with Google, or a 6-digit code sent to your email; nothing else is asked until it's needed. One privacy line: riders see your location only while the ride is on. |
| **Get ready to ride** | Shown the day before. Checklist: location while riding, battery saver off, emergency contacts, voice in earphones (optional). Status is a word plus a mark. The primary button names the next undone item. Rechecked on ride morning. |

### 2 · On the road

| Screen | Must do |
|---|---|
| **Lead view** | Map first, strip on top with three numbers. Plus: who's last ("Last: Meera (sweep), 9 km back · 1 no signal") and a "Message everyone" action. |
| **Rider view** | Same map. The third number is the rider's own ETA. After a status tap: pressed at 90 ms, "Sent to 17 riders" shown at once (Doherty), synced afterwards. |
| **Co-rider suggests, lead approves** | The map dims, one decision rises (280 ms), and it's spoken in the lead's earphones. Amber because it needs a decision. "Approve · notify all" tells everyone; "Not now" is quiet. |
| **Glance mode** | Comes on by itself when the phone is mounted and moving *(builder: detect with motion and a speed threshold; offer a manual toggle)*. One huge number (your ETA to the next stop), the group front to back, three glove-sized buttons. |
| **Tap a rider** | Rider sheet. For a rider with no signal it says it's a guess, shows the size of the guess (a dashed circle on the map), and offers the next step: "Ask Meera to check" (the sweep). |
| **Ask by voice** | Hold, ask, let go. Works in English and Hindi. Answered in the earphones and on screen. The map moves to what the answer is about and everything else dims. v1 answers a fixed set of questions on the device (TECH-STACK). |

### 3 · Stops and trouble

| Screen | Must do |
|---|---|
| **At a stop** | Riders split into "Here" and "Arriving" with ETAs. Entering the arrival zone checks you in automatically. Arrival plays the squash-and-ring motion. |
| **Someone needs help** | The alert drops in from the top for everyone. The sweep gets the job. Actions: "I'll help", call, navigate (icon-only, labelled). |
| **Hold for SOS** | Everything else goes dark. The ring fills over 1.5 s. Letting go early cancels. |
| **Help on the way** (the rider in trouble) | Who's coming, how far away, live. One button ends the alert for everyone ("Fixed, I'm moving"). |
| **Leaving the stop** (lead) | The lead starts a countdown. Riders tap Ready or ask for 2 more minutes (shown as "+2 min"). A readiness bar and a "not ready" list show before rolling out. Primary: "Roll out now". |
| **Check in with no signal** | GPS still works without network. The phone checks in on entering the zone and queues it. The state reads **"Check-in pending · Waiting to send"**, never "sent". Offers "Try sending now". |
| **After SOS is sent** | One message, the responders with distance, and each emergency contact with **Delivered** or **Sending…** (never just "sent"). "Call 108 · ambulance" is the biggest button. **Cancelling also needs a hold** ("I'm OK · hold to cancel"). |

### 3c · Safety setup and errors

| Screen | Must do |
|---|---|
| **Emergency contacts** | Adding a contact sends them one WhatsApp message asking them to reply YES (WhatsApp requires the recipient to agree). Each row shows **Agreed** with a tick or **Waiting for reply**. Only agreed contacts count on Get ready. Shows the exact message they got. Primary: "Remind [name]" when someone hasn't replied. States plainly that contacts only see location after an SOS. |
| **Follow link** (web, for family) | Opened from the WhatsApp message in any phone browser: no app, no login. What happened and when, a live map of the rider with responders, the nearest landmark and how fresh the location is, who's coming and how far. Primary: "Call [rider]"; secondary: "Call [lead] · ride lead". Stops showing location once the rider marks themself OK or the ride ends. Day theme by default (it's a web page). |
| **Location is off** | Says what's lost ("The group can't see you… can't check you in at stops"), then numbered steps for this platform: iOS Settings → While using the app → Precise; Android names its own. Primary: "Open Settings". Secondary: "Ride without sharing", after which the group sees the rider as **Not sharing**, never as a live-looking dot. |
| **You're offline** | The phone's own position and ETA keep working. "OFFLINE SINCE 06:16" replaces LIVE on the strip, the Here count shows its time, and every other rider turns dashed (estimated) with an "as of" label. A note says your position is saved and the group sees you as estimated. Status taps queue: the tile reads **Queued** and a toast says "Fuel stop queued · sends when online". If the network works but the server doesn't, the same screen reads "Can't reach Tailender". |

### 4 · After the ride

| Screen | Must do |
|---|---|
| **Recap** | Leads with the outcome ("All 18 arrived"). Stop by stop, where the group spread and came back together. |
| **Share card** | Sized 9:16 for Instagram stories and WhatsApp status. Route line plus the amber tail-end dot. The growth loop. |
| **Replay on the map** | Play, time, ×60 speed, and a spread-over-time chart with a scrubber. The amber band on the map is the spread. Jump to moments: lost signal, puncture, hold. |
| **Plan vs actual** (lead) | Planned vs arrived vs late by. Per stop: arrival against plan, stay against plan, the difference (amber if it cost time, green if it saved time). One co-rider tip. Primary: "Copy plan with new times". |

### 5 · Home states

| Screen | Must do |
|---|---|
| **First run** | Join with a code, or "Plan your first ride". No dead end. An invite link skips this screen. |
| **Ride morning** | One card: "Roll out in 1 h 40", the meetup distance with Navigate, the phone-ready status, and weather at three points along the route. Primary: "Go to lobby". |
| **Ride in progress** | A bell on Home opens Alerts, with a dot for unread. A persistent banner at the top of Home with the next stop and your ETA. One tap returns to the map. The same line appears in the ongoing notification (Android) and the Live Activity (iOS). |

### 6 · Account and club

| Screen | Must do |
|---|---|
| **Clubs** (lead's view) | Ride ops only: club name, rider count and your role; upcoming rides (draft rides marked "Draft"); a count of each role (leads, co-leads, sweeps, marshals); members with "All 42". Join requests are the only amber element, with a "Review" button, because they need the lead. Primary: "Plan a ride". A rider sees the same page without requests or Plan a ride. |
| **Profile and garage** | Avatar in your colour, name, masked phone. Three stats: rides, km, who you ride with most. Garage: the bike and its fuel range, which the co-rider uses for fuel reminders. A preferred colour picker (8 swatches); if someone on the ride already has that colour, the rider gets the next free one. Links to emergency contacts (with agreed count) and clubs. A Settings button in the header. |
| **Settings and privacy** | Riding: Theme (Automatic, Day, Night; Automatic follows sunrise and sunset, even mid-ride), Glance mode switch, Voice in earphones switch, Voice language. Privacy: **Location sharing is shown as a fact, not a switch** ("Only during a ride. Stops when the ride ends.", with a lock); who can see past rides; Download my data. "Delete account" as a quiet danger text button at the bottom. |
| **Alerts** | Opened from the bell on Home. Grouped by ride and day, newest first: time (mono), a tile in the status colour, the event, one detail line. Every line keeps its status word ("Sai's SOS · Resolved"). Unread lines carry a dot; "Mark all read" in the header. |

---

## 7. Behaviour rules

1. **Honest states.** A rider without a fresh fix is "Estimated", with the time of the last fix. A queued action is "Pending". Never show silence as "on the way" or "safe".
2. **Optimistic but truthful.** Status taps and check-ins confirm locally at once ("Sent to 17 riders") and reconcile with the server. If sending fails for good, the confirmation changes to "Not sent · Try again".
3. **SOS is hard to fire and hard to cancel.** Both are 1.5 s holds. No single tap starts or stops an SOS.
4. **AI suggests, a human approves.** The co-rider never changes the plan or messages the group on its own. Every suggestion needs one tap from the lead or a co-lead.
5. **Location is shared only during a ride.** It starts at roll-out and stops when the ride ends. This is stated on the join screen.
6. **Riding mode limits input.** While moving: no text fields, no swipe-only actions, no menus deeper than one sheet.
7. **SOS without signal.** An SOS raised offline is queued and sent the moment any network returns, and the screen says "SOS waiting for signal" instead of "SOS sent". "Call 108" stays the biggest button, because emergency calls can connect when data can't. *(Not drawn on the canvas.)*

---

## 8. Voice and language

- **Talk like a ride captain.** Short, calm, second person. "Kiran's at chai. You're 9 min out." No exclamation marks, no emoji in the interface.
- **Buttons say the outcome**, in sentence case.
- **Be honest about guesses:** "Estimated · last seen 06:30", "~11 min".
- **Places by their riding names:** "Chai · Kadthal", "Fuel · Achampet". Stop type first, then the town.
- **English and Hindi at launch** (UI and voice). Voice questions and answers work in either language; the UI follows the phone's language. Hindi strings need a native speaker's review; the canvas Hindi is a placeholder.

---

## 9. Accessibility

- Text and essential icons meet WCAG AA contrast in both themes. Amber text on Day uses `signal-text`.
- Status is never colour alone (§3.4). Rider colours never carry state.
- Riding targets are at least 60 px; everything else is at least 44 px.
- Every icon-only control has a label. The SOS hold and the countdown announce progress to screen readers.
- Reduce motion: all animation jumps to its rest state (§4).
- Dynamic type: body and list text scale with the OS setting. Riding screens cap scaling so the strip and controls keep their layout. *(Builder's call on the cap.)*

---

## 10. Open items and known gaps

| Item | Status |
|---|---|
| **Location permission wording** | **Resolved 2026-12-12.** The Get ready item now reads "Location while riding". The check behind it is platform-specific: iOS asks for When-In-Use and runs a background activity session; Android runs a foreground location service (TECH-STACK). |
| **Multi-day rides** (day tabs, night halts, overnight stays) | **Deferred** by the owner on 2026-12-12. Not designed. This replaces "night halts in v1" in the proposal's decisions table. |
| **How an SOS reaches emergency contacts** | **Decided and designed 2026-12-12:** WhatsApp message + live follow link (Business API). Screens on board 3c: contact opt-in, follow link. Delivery status per contact is on "After SOS is sent". |
| **108 is India-only** | **Decided 2026-12-12: India only at launch**, so 108 stays. Numbers by country come with expansion. |
| **Placeholders on the canvas** | Hindi wording on the voice screen, the stop names in Add a stop, the ride code, the weather values, "Gandipet Loop", and the stylised maps. Real places come from Ola Maps and weather from a forecast service (not chosen yet). |
| **Glance mode trigger** | The exact rule (mount detection, speed, a manual toggle) is the builder's call. Test it on real rides. |
| **Weather source** | Not in TECH-STACK yet. Needed for Ride morning. |
| **Tablet and landscape** | Not designed. Phones in portrait only for v1. |
| **Not yet designed** | Club settings, the members list, reviewing join requests, and editing the bike. Build them from the tokens and components above; each is a list or a form. |

---

## 11. Changes from the proposal's design direction (§6)

| Proposal | This spec | Why |
|---|---|---|
| Ribbon first, map second | **Map first, plan on top** (ribbon shrinks into the strip) | Owner decision, 2026-12-11 |
| Night `#0C0D0F`, Day paper `#F7F6F2` | Night `#0B0C0E`, Day `#F2F1EC` | Tuned on the screens; warmer Day bg reduces glare |
| SOS red `#FF3B30` | Night `#FF6159`, Day `#C8261C`, fill `#E5352B` / `#D92D20` | Contrast in both themes |
| Glove targets ≥ 64 px | Riding controls 60–72 px, status tiles 72 px | The SOS and Ask row is 60 px; it is wide, so it stays easy to hit |
| Theme switches automatically by time of day | Both themes are equal; automatic switching stays, with a manual override | Riders on dawn starts move from night to day mid-ride |
