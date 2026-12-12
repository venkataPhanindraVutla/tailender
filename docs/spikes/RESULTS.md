# M0 risk tests: go / no-go

| Test | What it decides | Status | Verdict |
|---|---|---|---|
| [S1 live updates on iPhone](S1-realtime-ios.md) | supabase-kt realtime is fine on iOS, or we fall back | App built, not run | – |
| [S2 8-hour background location](S2-background-location.md) | the live ride works with the phone locked | App built, not run | – |
| [S3 battery](S3-battery.md) | what drain we quote riders | App built, not run | – |
| [S4 Google map](S4-google-map.md) | styles without a map ID, dead-zone behaviour | App built, not run | – |

**Go to M1** when S1, S2 and S4 pass, or each has a planned fallback.

## What the owner needs to set up first
1. Supabase project with anonymous sign-ins on (S1).
2. Google Cloud project with Maps SDK for Android, Maps SDK for iOS and Routes API, plus two app-restricted keys (S4).
3. Phones: an iPhone, a Pixel or Samsung, and one Xiaomi / Realme / Vivo (S2, S3).

TECH-STACK "Still open" items 2, 3, 4 and 6 get updated from these verdicts.
