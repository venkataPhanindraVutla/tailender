# M1 real-phone check: accounts and clubs

Branch `m1-accounts-clubs`. Record each line as **pass** or **fail** with a short note. Debug build only.

## Before you start (owner)

1. Push the database to your Supabase project and set up email and Google sign-in: see [backend.md](../backend.md).
2. Fill `local.properties`: `SUPABASE_URL`, `SUPABASE_ANON_KEY`, `GOOGLE_WEB_CLIENT_ID` (and `MAPS_API_KEY` for the risk tests).
3. Build and install without wiping anything on the phone:
   ```bash
   ./gradlew :androidApp:assembleDebug
   adb install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
   ```
   Never uninstall the app or clear its data on your phone.

## Sign-in

| # | Do | Expect | Result |
|---|---|---|---|
| 1 | Open the app | Sign in: "Continue with Google" first, then "or", your email, "Email me a code", the privacy line | |
| 2 | Continue with Google | Google's sheet; after picking an account, "What do riders call you?" with your Google name filled in | |
| 3 | Continue | Rides tab: "Join a club with a code", "Plan your first ride" | |
| 4 | Profile → Settings → Sign out | Back to Sign in | |
| 5 | Type your email with a capital letter and a space, Email me a code | "Check your email"; the email shows a 6-digit code, not a link | |
| 6 | Type a wrong code | "That code didn't work…"; the email is still shown; boxes clear | |
| 7 | Wait for "Send a new code" to count down from 0:30, tap it | A second email arrives | |
| 8 | Type the right code | Signed in (Home, or name step on a new account) | |
| 9 | Airplane mode on, close the app fully, open it | Home with your profile, not Sign in | |

## Profile and settings

| # | Do | Expect | Result |
|---|---|---|---|
| 10 | Profile | Avatar in your colour with initials, name, "0 rides", "0 km", "—" | |
| 11 | Add your bike: name, range 0 | "Enter the range on a full tank, in km." | |
| 12 | Range 380, Save bike | Garage shows "Range on a full tank · 380 km" | |
| 13 | Pick colour 3 | Avatar turns green; TalkBack reads "Colour 3, green, selected" | |
| 14 | Settings → Theme Day, then Night, then Automatic | Changes at once; Automatic matches the time of day | |
| 15 | Developer options → Animator duration scale off | Buttons no longer scale on press | |
| 16 | Settings → Location row | A fact with a lock, no switch | |

## Clubs (needs a second account: a second phone, or a second email on the same phone after signing out)

| # | Do | Expect | Result |
|---|---|---|---|
| 17 | Clubs → Start a club → "Hyderabad Riders" → Create club | Club page: "1 rider · you're Lead", a 6-letter code, "Plan a ride" | |
| 18 | Share the code | Android share sheet with "Join Hyderabad Riders on Tailender with code …" | |
| 19 | Second account: Clubs → code (lower case is fine) → Ask to join | "Request sent. A lead will let you in." | |
| 20 | Second account: Ask to join again | "Your request is waiting for a lead." | |
| 21 | Lead: open the club | Amber "1 join request" with Review; Review → Let in | |
| 22 | Second account: Clubs | The club shows; its page has no Review and no Plan a ride | |
| 23 | Lead: All 2 → tap the rider → Marshal | Roles shows "1 marshal" | |
| 24 | Lead: Leave club | "Make someone else a lead first." | |

## Notes

- Hindi strings are drafts (`values-hi`); switch the phone to Hindi only to check nothing breaks, not for wording.
- The risk tests (M0) are under Profile → Settings → Risk tests in debug builds.
