# S2: 8-hour background location

**Verdict: NOT RUN YET.** Needs the phones below and 8 hours each.

## How to run
Location tab → Start → allow location (While Using on iPhone). Lock the phone, put it in a bag or on the mount, and ride or carry it for 8 hours. Then open the app: the tab shows the summary of the current `track-<start>.csv`.

## Reading the summary
- **While moving** is the pass number: gaps where you were stopped (iOS pauses updates when the phone is still) don't count.
- **Stops** is 1 if you pressed Stop. If you didn't press Stop and **last fix** is old, the phone killed the app.

## Phones
| Phone | OS | Settings | Fixes | Longest gap while moving | Gaps > 30 s | Relaunches | Stops | Last fix age | Survived 8 h? |
|---|---|---|---|---|---|---|---|---|---|
| iPhone | | default | | | | | |
| Pixel or Samsung | | default | | | | | |
| Xiaomi / Realme / Vivo | | default | | | | | |
| Same phone | | after battery-saver steps | | | | | |

**Pass:** longest gap ≤ 60 s while moving, and the test survives 8 h on the iPhone and the Pixel or Samsung. The battery-killer phone may fail on default settings; its result decides which battery-saver steps onboarding shows.

## If iOS stops delivering
Also run `startMonitoringSignificantLocationChanges` as a wake-up net and re-check. If that fails, re-plan the iOS live approach before Milestone 3.

## Quick check (Step 5)
10 minutes indoors, screen locked, fixes keep arriving: Android ☐ iPhone ☐
