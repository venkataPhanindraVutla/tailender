# S1: live updates on iPhone through supabase-kt

**Verdict: NOT RUN YET.** Needs a Supabase project (anonymous sign-ins on) and one iPhone plus one Android phone.

## Setup
1. Supabase project → Authentication → Sign In / Providers → turn on **Anonymous sign-ins**.
2. Put the project URL and anon key in `local.properties` and `iosApp/Configuration/Secrets.xcconfig`.
3. Install the debug build on both phones. Both on mobile data, same ride id.

## Checks
| Check | Pass if | Result |
|---|---|---|
| Each phone sees the other in Peers and gets its messages | yes | |
| Median delay over 20 min: average the two phones' medians (their clocks differ; averaging cancels it) | ≤ 2 s | |
| iPhone airplane mode 60 s, then off (×3) | messages resume within 10 s, no app restart | |
| iPhone app in background 5 min, then front | rejoins within 10 s | |

## If it fails
1. Restart the channel ourselves when the status stays not-subscribed for over 10 s.
2. Use supabase-swift for realtime on iOS only, behind the same `RealtimeProbe` interface.

## Notes
