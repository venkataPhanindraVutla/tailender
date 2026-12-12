# M0 risk tests: go / no-go

| Test | What it decides | Status | Verdict |
|---|---|---|---|
| [S1 live updates on iPhone](S1-realtime-ios.md) | supabase-kt realtime is fine on iOS, or we fall back | App built, not run | – |
| [S2 8-hour background location](S2-background-location.md) | the live ride works with the phone locked | App built, not run | – |
| [S3 battery](S3-battery.md) | what drain we quote riders | App built, not run | – |
| [S4 Google map](S4-google-map.md) | styles without a map ID, dead-zone behaviour | App built, not run | – |
| [S5 iPhone rider on the web](S5-web-rider.md) | the Android-first plan works for iPhone riders | Page built, not run | – |

**Go to M1** when S1, S2, S4 and S5 pass, or each has a planned fallback. iPhone runs of S1–S3 are optional now that the iOS app is paused (owner, 2026-12-12).

## What the owner needs to set up first
1. Supabase project with anonymous sign-ins on (S1).
2. Google Cloud project with Maps SDK for Android, Maps SDK for iOS and Routes API, plus two app-restricted keys (S4).
3. Phones: a Pixel or Samsung and one Xiaomi / Realme / Vivo (S1–S4), and an iPhone for the web page (S5).
4. A free static host for `web/spike/` (S5 needs HTTPS).

TECH-STACK "Still open" items 2, 3, 4 and 6 get updated from these verdicts.
