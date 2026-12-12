# Milestone 1: Accounts and clubs — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** On an Android phone, a rider signs in with Google or an emailed 6-digit code, sets up a profile and bike, picks a theme, creates or joins a club by code, and a lead approves join requests.

**Architecture:** Supabase holds profiles, bikes and clubs behind row-level security, with the multi-step writes (create a club, request to join, review a request) as SQL functions. The shared Kotlin core owns the data access (supabase-kt Postgrest and Auth) and one plain state model per screen, so screen logic is tested on the JVM and can be reused by iOS later. The Android app draws the screens in Compose from the design tokens, which also live in the shared core.

**Tech Stack:** Supabase (Postgres, Auth, pgTAP tests through the Supabase CLI in Docker), supabase-kt 3.9 (auth-kt, postgrest-kt), Kotlin Multiplatform, Jetpack Compose with navigation-compose, AndroidX Credential Manager + googleid, DataStore Preferences, Robolectric + Compose UI test for JVM screen tests.

**Spec:** [DESIGN-SPEC.md](../../DESIGN-SPEC.md) §3 Tokens, §5 Components, §6 screens "Join from the invite", "First run", "Clubs", "Profile and garage", "Settings and privacy", §7–9. [TECH-STACK.md](../../TECH-STACK.md) Sign-in row. Roadmap v2, Milestone 1 ([roadmap](2026-12-12-tailender-roadmap.md)).

## Global Constraints

- Android only for screens (owner, 2026-12-12). Shared code stays in `commonMain` and must still compile for iOS (`:shared:compileKotlinIosSimulatorArm64`).
- Package `app.tailender`; minSdk 26; Java/JVM target 17.
- Keys only in `local.properties` (gitignored): `SUPABASE_URL`, `SUPABASE_ANON_KEY`, `MAPS_API_KEY`, plus new `GOOGLE_WEB_CLIENT_ID`.
- "Components use semantic tokens only": no raw colour in a screen.
- Nothing smaller than 11 sp; every changing number in Geist Mono with tabular figures; sentence case everywhere; no exclamation marks or emoji.
- Touch targets at least 44 dp; buttons 56 dp tall, radius 14; one primary (`ink`) button per view.
- Every icon-only control has a content description.
- All copy in `strings.xml`; `values-hi/strings.xml` holds Hindi drafts marked `<!-- needs native review -->`.
- Location sharing is never a switch; it's stated as "Only during a ride. Stops when the ride ends."
- Reduce motion: animations jump to their rest state when the system animator scale is 0.

## Review Focus

1. Email typed with capitals or spaces → it's trimmed and lowercased before the code is sent and verified, so the code still works. Test: `SignInModelTest.emailIsTrimmedAndLowercased`.
2. Wrong or expired code → "That code didn't work. Check it or send a new one." The email stays filled in, and Resend stays locked for 30 s after each send. Test: `SignInModelTest.wrongCodeKeepsEmailAndShowsError`, `resendLockedFor30s`.
3. App reopened with no signal after signing in → shows the cached profile, not the sign-in screen. Test: `SessionGateTest.storedSessionSkipsSignInWhileOffline`.
4. Club code entered by someone already a member, or with a request pending → no second request; says "You're already in Hyderabad Riders" or "Your request is waiting for a lead". Test: pgTAP `request_join is idempotent` + `ClubsModelTest.joinByCodeWhenAlreadyMember`.
5. Last lead tries to leave a club → refused with "Make someone else a lead first"; a club is never left without a lead. Test: pgTAP `last lead cannot leave`.
6. Theme set to Automatic without location permission → uses 06:00–18:30 local time, no crash; it flips at sunset while the app is open. Test: `ThemeResolverTest.automaticWithoutLocationUsesFixedHours`, `ThemeResolverTest.flipsAtSunset`.

---

### Task 1: Database: profiles, bikes, clubs, with row rules

**Files:**
- Create: `supabase/config.toml` (from `supabase init`), `supabase/migrations/20261213000000_accounts_and_clubs.sql`, `supabase/tests/accounts_and_clubs.test.sql`
- Create: `docs/backend.md` (how to run the database locally and push to the owner's project)

**Interfaces:**
- Produces tables, all with row-level security on:
  - `profiles(id uuid pk = auth.users.id, display_name text not null default '', phone text null, preferred_colour smallint not null default 1 check 1..8, past_rides_visible_to text not null default 'club' check in ('club','riders','only_me'), created_at timestamptz)`
  - `bikes(id uuid pk, owner_id uuid → profiles, name text not null, fuel_range_km int not null check > 0)`; one row per owner for now (unique `owner_id`)
  - `clubs(id uuid pk, name text not null check length 2..40, code text unique not null, created_by uuid, created_at)`; `code` is 6 characters from `ABCDEFGHJKMNPQRSTUVWXYZ23456789` (no 0/O/1/I/L)
  - `club_members(club_id, user_id, role text check in ('lead','co_lead','sweep','marshal','rider'), joined_at, pk(club_id,user_id))`
  - `club_join_requests(id uuid pk, club_id, user_id, status text check in ('pending','approved','declined'), created_at, unique (club_id, user_id) where status = 'pending')`
- Produces SQL functions (all `security definer`, `search_path = public`), called by the app with `rpc`:
  - `create_club(p_name text) returns clubs`: makes the caller its `lead`
  - `request_join(p_code text) returns text`: one of `'requested' | 'already_member' | 'already_pending' | 'not_found'`
  - `review_join_request(p_request_id uuid, p_approve boolean) returns void`: only a `lead` or `co_lead` of that club; approving adds a `rider` member
  - `leave_club(p_club_id uuid) returns void`: raises `last_lead` if the caller is the only lead
- Produces a trigger that creates a `profiles` row for every new `auth.users` row, with `display_name` taken from the Google name if present.

- [ ] **Step 1:** Install the Supabase CLI (`brew install supabase/tap/supabase`; **this is a download, so ask the owner first**), then run `supabase init` in `ride-app/`.
- [ ] **Step 2: Write the failing pgTAP tests** in `supabase/tests/accounts_and_clubs.test.sql`. Use `tests.create_supabase_user` / `tests.authenticate_as` helpers written at the top of the file (insert into `auth.users`, then `set local role authenticated` and `set local request.jwt.claims`). Cases:
  - `new user gets a profile`: inserting a user creates `profiles` with `preferred_colour = 1`.
  - `create_club makes the caller lead`: returns a club whose `code` matches `^[A-HJ-KM-NP-Z2-9]{6}$`; `club_members` has the caller as `lead`.
  - `request_join is idempotent`: first call `'requested'`, second `'already_pending'`; a member gets `'already_member'`; an unknown code gets `'not_found'`.
  - `only leads review`: a `rider` calling `review_join_request` throws; a `co_lead` approving adds the requester as `rider` and sets status `approved`.
  - `last lead cannot leave`: `leave_club` by the only lead throws `last_lead`; after making a second lead, it succeeds.
  - `non-members cannot read a club`: as an outsider, `select count(*) from club_members where club_id = X` is 0 and `clubs` returns no row.
  - `members can read each other's profile`: a club member can read a fellow member's `display_name`; an outsider can't.
  - `users edit only their own profile and bike`: updating another user's profile changes 0 rows.
- [ ] **Step 3:** Run `supabase start && supabase test db`. Expected: FAIL (tables missing).
- [ ] **Step 4:** Write the migration. Club codes come from a loop that retries on a unique-key clash. Read rules: `profiles` readable by self and by anyone sharing a club; `clubs`, `club_members` readable by members; `club_join_requests` readable by the requester and by that club's leads and co-leads. Write rules: own `profiles` and `bikes` only; every club write goes through the functions (no direct insert/update/delete rules on `clubs`, `club_members`, `club_join_requests`).
- [ ] **Step 5:** Run `supabase test db`. Expected: PASS, all cases.
- [ ] **Step 6:** Write `docs/backend.md`: `supabase start`, `supabase test db`, and how the owner links and pushes (`supabase link --project-ref …`, `supabase db push`). Pushing to the owner's project is the owner's call; don't run it.
- [ ] **Step 7:** Commit: `feat(db): profiles, bikes and clubs with row rules`.

### Task 2: Shared tokens and pure rules

**Files:**
- Create: `shared/src/commonMain/kotlin/app/tailender/design/Tokens.kt`, `Contrast.kt`
- Create: `shared/src/commonMain/kotlin/app/tailender/account/Rules.kt`, `shared/src/commonMain/kotlin/app/tailender/theme/Sun.kt`, `ThemeResolver.kt`
- Test: `shared/src/commonTest/kotlin/app/tailender/design/TokensTest.kt`, `account/RulesTest.kt`, `theme/SunTest.kt`, `theme/ThemeResolverTest.kt`

**Interfaces:**
- Produces:
  - `data class Palette(val bg: Long, val surface: Long, val surfaceRaised: Long, val surfaceInset: Long, val surfaceHover: Long, val surfaceActive: Long, val border: Long, val borderStrong: Long, val borderFocus: Long, val text: Long, val textSecondary: Long, val textMuted: Long, val textSubtle: Long, val ink: Long, val onInk: Long, val signal: Long, val signalText: Long, val signalSoft: Long, val onSignal: Long, val success: Long, val successSoft: Long, val danger: Long, val dangerSoft: Long, val dangerFill: Long, val route: Long, val routeDone: Long)` with ARGB values; `object Tokens { val night: Palette; val day: Palette; val riderColours: List<Long> }`, values copied exactly from DESIGN-SPEC §3.1–3.3. Rgba values become ARGB (`rgba(255,255,255,.08)` → `0x14FFFFFF`). Night has no `on-signal` change, so Day uses the same `#1A1203`.
  - `fun contrastRatio(fg: Long, bg: Long): Double` (WCAG relative luminance; alpha is composited over `bg` first).
  - `fun normaliseEmail(raw: String): String`, `fun isValidEmail(email: String): Boolean`, `fun isValidCode(code: String): Boolean` (exactly 6 digits), `fun maskPhone(phone: String?): String?`, `fun normaliseClubCode(raw: String): String` (uppercase, strip spaces and dashes).
  - `data class SunTimes(val sunriseMinutes: Int, val sunsetMinutes: Int)` (local minutes after midnight); `fun sunTimes(lat: Double, lng: Double, year: Int, month: Int, day: Int, utcOffsetMinutes: Int): SunTimes` using the NOAA sunrise equation.
  - `enum class ThemeSetting { AUTOMATIC, DAY, NIGHT }`, `enum class Theme { DAY, NIGHT }`, `fun resolveTheme(setting: ThemeSetting, minutesNow: Int, sun: SunTimes?): Theme`. A null `sun` means 06:00–18:30 counts as day.

- [ ] **Step 1: Write the failing tests:**
  - `TokensTest.nightValuesMatchSpec`: `Tokens.night.bg == 0xFF0B0C0E`, `Tokens.night.border == 0x14FFFFFF`, `Tokens.day.signalText == 0xFF8A5600`, `Tokens.riderColours.first() == 0xFF5AA9FF`, `riderColours.size == 8`.
  - `TokensTest.textMeetsAaInBothThemes`: for each palette, `contrastRatio(text, bg)`, `(textSecondary, surface)`, `(textMuted, bg)`, `(onInk, ink)` are all ≥ 4.5; `contrastRatio(Tokens.day.signalText, Tokens.day.bg) >= 4.5`.
  - `RulesTest`: `normaliseEmail("  Rahul.M@Gmail.com ") == "rahul.m@gmail.com"`; `isValidEmail("rahul@") == false`; `isValidCode("12345") == false`; `isValidCode("12a456") == false`; `maskPhone("+919876543210") == "+91 ••••• 43210"`; `maskPhone(null) == null`; `normaliseClubCode(" hk7-q2m ") == "HK7Q2M"`.
  - `SunTest.hyderabadMidsummer`: `sunTimes(17.385, 78.4867, 2026, 6, 21, 330)` gives sunrise 05:42 ± 3 min and sunset 18:52 ± 3 min.
  - `ThemeResolverTest.automaticWithoutLocationUsesFixedHours`: `resolveTheme(AUTOMATIC, 5*60+59, null) == NIGHT`, `(AUTOMATIC, 6*60, null) == DAY`, `(AUTOMATIC, 18*60+30, null) == NIGHT`.
  - `ThemeResolverTest.flipsAtSunset`: with `SunTimes(342, 1132)`, minute 1131 → DAY and minute 1132 → NIGHT; `resolveTheme(DAY, 0, null) == DAY`.
- [ ] **Step 2:** Run `./gradlew :shared:jvmTest`. Expected: FAIL (unresolved references).
- [ ] **Step 3:** Implement the four files.
- [ ] **Step 4:** Run `./gradlew :shared:jvmTest :shared:compileKotlinIosSimulatorArm64`. Expected: PASS. If a token pair fails AA, stop and note it in the ledger: the spec values are the owner's, so don't change them silently.
- [ ] **Step 5:** Commit: `feat(shared): design tokens, sign-in rules, sun times and theme resolver`.

### Task 3: Shared data access

**Files:**
- Modify: `gradle/libs.versions.toml`, `shared/build.gradle.kts` (add `postgrest-kt` from the supabase BOM)
- Create: `shared/src/commonMain/kotlin/app/tailender/account/Models.kt`, `AccountRepository.kt`, `SupabaseAccountRepository.kt`
- Create: `shared/src/commonMain/kotlin/app/tailender/club/Models.kt`, `ClubRepository.kt`, `SupabaseClubRepository.kt`
- Modify: `shared/src/commonMain/kotlin/app/tailender/spike/SupabaseFactory.kt` → move to `app/tailender/backend/Supabase.kt` and install `Postgrest`
- Test: `shared/src/commonTest/kotlin/app/tailender/account/SupabaseAccountRepositoryTest.kt`, `club/SupabaseClubRepositoryTest.kt`

**Interfaces:**
- Consumes: Task 1 tables and functions; Task 2 `normaliseEmail`, `normaliseClubCode`.
- Produces:
  - `@Serializable data class Profile(val id: String, @SerialName("display_name") val displayName: String, val phone: String?, @SerialName("preferred_colour") val preferredColour: Int, @SerialName("past_rides_visible_to") val pastRidesVisibleTo: String)`
  - `@Serializable data class Bike(val id: String? = null, @SerialName("owner_id") val ownerId: String, val name: String, @SerialName("fuel_range_km") val fuelRangeKm: Int)`
  - `interface AccountRepository { val signedInUserId: StateFlow<String?>; suspend fun sendEmailCode(email: String); suspend fun verifyEmailCode(email: String, code: String); suspend fun signInWithGoogleIdToken(idToken: String, rawNonce: String); suspend fun signOut(); suspend fun myProfile(): Profile; suspend fun updateProfile(p: Profile); suspend fun myBike(): Bike?; suspend fun saveBike(b: Bike) }`
  - `@Serializable data class Club(val id: String, val name: String, val code: String)`; `@Serializable data class Member(@SerialName("user_id") val userId: String, @SerialName("display_name") val displayName: String, val role: Role)`; `enum class Role { lead, co_lead, sweep, marshal, rider }` (serial names match SQL); `@Serializable data class JoinRequest(val id: String, @SerialName("user_id") val userId: String, @SerialName("display_name") val displayName: String)`
  - `enum class JoinResult { REQUESTED, ALREADY_MEMBER, ALREADY_PENDING, NOT_FOUND }`
  - `interface ClubRepository { suspend fun myClubs(): List<Pair<Club, Role>>; suspend fun members(clubId: String): List<Member>; suspend fun pendingRequests(clubId: String): List<JoinRequest>; suspend fun createClub(name: String): Club; suspend fun requestJoin(code: String): JoinResult; suspend fun review(requestId: String, approve: Boolean); suspend fun leave(clubId: String) }`
  - `class AuthFailure(val reason: Reason) : Exception()` with `enum Reason { WRONG_OR_EXPIRED_CODE, RATE_LIMITED, NETWORK, OTHER }`, and `class LastLeadException : Exception()` mapped from the `last_lead` SQL error.
  - `fun createSupabase(url: String, anonKey: String, engine: HttpClientEngine? = null): SupabaseClient` (the engine is for tests).

- [ ] **Step 1: Write the failing tests** with Ktor `MockEngine` passed to `createSupabase`:
  - `SupabaseAccountRepositoryTest.sendEmailCodeNormalisesEmail`: `sendEmailCode(" Rahul@Gmail.com")` posts to `/auth/v1/otp` with body email `rahul@gmail.com` and `create_user: true`.
  - `SupabaseAccountRepositoryTest.wrongCodeMapsToAuthFailure`: a 403 `{"error_code":"otp_expired"}` from `/auth/v1/verify` throws `AuthFailure(WRONG_OR_EXPIRED_CODE)`; a 429 throws `AuthFailure(RATE_LIMITED)`.
  - `SupabaseClubRepositoryTest.requestJoinMapsResults`: `/rest/v1/rpc/request_join` returning `"already_member"` gives `JoinResult.ALREADY_MEMBER`, and the body carries `p_code = "HK7Q2M"` for input `"hk7-q2m"`.
  - `SupabaseClubRepositoryTest.leaveMapsLastLead`: an error body with `"message":"last_lead"` throws `LastLeadException`.
  - `SupabaseClubRepositoryTest.membersDecodesRoles`: a canned `club_members` response with an embedded profile decodes to `Member(…, Role.co_lead)`.
- [ ] **Step 2:** Run `./gradlew :shared:jvmTest`. Expected: FAIL.
- [ ] **Step 3:** Implement with supabase-kt Auth (`signInWith(OTP)`, `verifyEmailOtp(OtpType.Email.EMAIL, …)`, `signInWith(IDToken) { provider = Google; nonce = rawNonce }`) and Postgrest (`from(...).select(...)`, `postgrest.rpc(...)`). Members are read with an embedded select `club_members(select=user_id,role,profiles(display_name))`. Update the S1 spike import to the moved factory.
- [ ] **Step 4:** Run `./gradlew :shared:jvmTest :shared:compileKotlinIosSimulatorArm64`. Expected: PASS.
- [ ] **Step 5:** Commit: `feat(shared): account and club data access over Supabase`.

### Task 4: Shared screen state models

**Files:**
- Create: `shared/src/commonMain/kotlin/app/tailender/account/SignInModel.kt`, `SessionGate.kt`, `ProfileModel.kt`
- Create: `shared/src/commonMain/kotlin/app/tailender/club/ClubsModel.kt`
- Create: `shared/src/commonMain/kotlin/app/tailender/settings/Settings.kt`
- Test: matching `*Test.kt` files in `commonTest`, with in-memory fakes `FakeAccountRepository`, `FakeClubRepository` in `commonTest/.../fakes/`

**Interfaces:**
- Consumes: Task 2 rules and `resolveTheme`; Task 3 repositories and models.
- Produces (every model takes a `CoroutineScope` and a `clock: () -> Long` so tests can drive time):
  - `class SignInModel(repo: AccountRepository, scope, clock)` with `val state: StateFlow<SignInState>`, `fun sendCode(email: String)`, `fun verify(code: String)`, `fun resend()`, `fun googleToken(idToken: String, rawNonce: String)`. `sealed interface SignInState { EnterEmail(error: String?); CodeSent(email: String, resendAvailableAtMillis: Long, error: String?, verifying: Boolean); SignedIn }`.
  - `class SessionGate(repo: AccountRepository)` with `val destination: StateFlow<Destination>`; `enum class Destination { LOADING, SIGN_IN, FIRST_RUN, HOME }`. FIRST_RUN when signed in with an empty `display_name`.
  - `class ProfileModel(repo: AccountRepository, scope)` with `state: StateFlow<ProfileState>` (profile, bike, masked phone, saving, error), `fun rename(name: String)`, `fun setColour(index: Int)`, `fun saveBike(name: String, fuelRangeKm: Int)`.
  - `class ClubsModel(repo: ClubRepository, scope)` with `state: StateFlow<ClubsState>`, `fun open(clubId: String)`, `fun create(name: String)`, `fun joinByCode(code: String)`, `fun review(requestId: String, approve: Boolean)`, `fun leave(clubId: String)`. `ClubsState` includes `message: String?` for the copy below and, for an open club, `roleCounts: Map<Role, Int>`, `memberCount: Int`, `isLeadOrCoLead: Boolean`, `requests: List<JoinRequest>` (empty for riders).
  - `class Settings(store: KeyValueStore)` with `themeSetting`, `glanceMode`, `voiceInEarphones`, `voiceLanguage` (`"en"`/`"hi"`) as `StateFlow`s with setters; `interface KeyValueStore { fun get(key: String): String?; fun put(key: String, value: String) }` (Android backs it with DataStore in Task 5).
- Copy (exact; the source strings live in Android `strings.xml`, the models carry keys or these English defaults for tests):
  - wrong code: "That code didn't work. Check it or send a new one."
  - rate limited: "Too many tries. Wait a minute and send a new code."
  - already member: "You're already in {club}." · already pending: "Your request is waiting for a lead." · not found: "No club with that code. Check it with your lead." · requested: "Request sent. A lead will let you in."
  - last lead: "Make someone else a lead first."

- [ ] **Step 1: Write the failing tests:**
  - `SignInModelTest.emailIsTrimmedAndLowercased`: `sendCode(" Rahul@Gmail.com")` → fake receives `"rahul@gmail.com"`, state `CodeSent(email = "rahul@gmail.com")`.
  - `SignInModelTest.invalidEmailStaysOnEnterEmail`: `sendCode("rahul@")` → `EnterEmail(error = "Enter a full email address.")`, no repo call.
  - `SignInModelTest.wrongCodeKeepsEmailAndShowsError`: fake throws `AuthFailure(WRONG_OR_EXPIRED_CODE)` → `CodeSent(email = "rahul@gmail.com", error = "That code didn't work. Check it or send a new one.", verifying = false)`.
  - `SignInModelTest.resendLockedFor30s`: with clock at 1_000, after sending, `resendAvailableAtMillis == 31_000`; `resend()` at 30_999 makes no repo call; at 31_000 it does.
  - `SignInModelTest.verifyIgnoresIncompleteCode`: `verify("12345")` makes no repo call.
  - `SessionGateTest.storedSessionSkipsSignInWhileOffline`: fake has a user id and `myProfile()` throws `AuthFailure(NETWORK)` but a cached profile with a name exists → `HOME`.
  - `SessionGateTest.newUserGoesToFirstRun`: signed in with `displayName = ""` → `FIRST_RUN`.
  - `ProfileModelTest.colourIsOneToEight`: `setColour(9)` is ignored; `setColour(3)` saves `preferredColour = 3`.
  - `ProfileModelTest.bikeNeedsPositiveRange`: `saveBike("Himalayan 450", 0)` sets error "Enter the range on a full tank, in km." and saves nothing.
  - `ClubsModelTest.joinByCodeWhenAlreadyMember`: fake returns `ALREADY_MEMBER` for club "Hyderabad Riders" → message "You're already in Hyderabad Riders."
  - `ClubsModelTest.riderSeesNoRequests`: opening a club where I'm `rider` → `requests` empty and `isLeadOrCoLead == false`, and `pendingRequests` was never called.
  - `ClubsModelTest.roleCounts`: members [lead, co_lead, sweep, marshal, marshal, rider] → `roleCounts[marshal] == 2`, `memberCount == 6`.
  - `ClubsModelTest.lastLeadLeaving`: fake throws `LastLeadException` → message "Make someone else a lead first."
  - `SettingsTest.defaults`: empty store → `AUTOMATIC`, glance off, voice on, language `"en"`; values persist through a new `Settings` on the same store.
- [ ] **Step 2:** Run `./gradlew :shared:jvmTest`. Expected: FAIL.
- [ ] **Step 3:** Implement. `SessionGate` caches the last good profile through `KeyValueStore` (`profile.cache` as JSON) so it works offline.
- [ ] **Step 4:** Run `./gradlew :shared:jvmTest :shared:compileKotlinIosSimulatorArm64`. Expected: PASS.
- [ ] **Step 5:** Commit: `feat(shared): sign-in, session, profile, clubs and settings state`.

### Task 5: Android theme, components and app shell

**Files:**
- Create: `androidApp/src/main/kotlin/app/tailender/ui/theme/TailenderTheme.kt` (palette from `Tokens`, `LocalPalette`, typography), `ui/components/` (`TButton.kt`, `TCard.kt`, `TField.kt`, `CodeBoxes.kt`, `TChip.kt`, `Segmented.kt`, `BottomNav.kt`)
- Create: `androidApp/src/main/res/font/` (Geist and Geist Mono, OFL; **downloading the font files needs the owner's OK**), `androidApp/src/main/kotlin/app/tailender/App.kt` (NavHost), `data/DataStoreKeyValueStore.kt`
- Modify: `MainActivity.kt` (hosts `App()`); move the spike tabs behind a debug-only "Risk tests" row in Settings
- Modify: `androidApp/build.gradle.kts` (navigation-compose, datastore-preferences, robolectric, compose ui-test-junit4, credentials, googleid)
- Test: `androidApp/src/test/kotlin/app/tailender/ui/CodeBoxesTest.kt`, `ThemeTest.kt` (Robolectric)

**Interfaces:**
- Consumes: Task 2 `Tokens`, `resolveTheme`; Task 4 `Settings`, `SessionGate`.
- Produces: `@Composable fun TailenderTheme(theme: Theme, content: @Composable () -> Unit)`; `object T { val palette: Palette @Composable get; val type: TType @Composable get }` for screens; `@Composable fun CodeBoxes(value: String, onValueChange: (String) -> Unit, error: Boolean)`; routes `"signin"`, `"first-run"`, `"rides"`, `"clubs"`, `"clubs/{id}"`, `"profile"`, `"settings"`. Rides is a placeholder until M2 ("Your rides show up here").

- [ ] **Step 1: Write the failing Robolectric tests:**
  - `CodeBoxesTest.pastingSixDigitsFillsAllBoxes`: setting text `"482915"` calls `onValueChange("482915")`; text `"48a9"` calls it with `"489"`; more than 6 digits are cut to 6.
  - `CodeBoxesTest.boxesAreAnnounced`: the field's content description is "Sign-in code, 6 digits".
  - `ThemeTest.dayPaletteAppliesInDayTheme`: inside `TailenderTheme(Theme.DAY)`, `T.palette.bg == Tokens.day.bg`.
- [ ] **Step 2:** Run `./gradlew :androidApp:testDebugUnitTest`. Expected: FAIL.
- [ ] **Step 3:** Implement the theme, components (sizes from DESIGN-SPEC §5) and the shell: bottom nav Rides, Clubs, Profile (84 dp, top hairline). The theme re-resolves every minute and on resume. With location permission already granted, `sunTimes` uses the last known location; this milestone never asks for location.
- [ ] **Step 4:** Run `./gradlew :androidApp:testDebugUnitTest :androidApp:assembleDebug`. Expected: PASS.
- [ ] **Step 5:** Commit: `feat(android): theme from tokens, core components and app shell`.

### Task 6: Android sign-in and first run

**Files:**
- Create: `androidApp/src/main/kotlin/app/tailender/account/SignInScreen.kt`, `FirstRunScreen.kt`, `GoogleSignIn.kt`
- Modify: `androidApp/build.gradle.kts` (`GOOGLE_WEB_CLIENT_ID` BuildConfig field), `local.properties.example`
- Test: `androidApp/src/test/kotlin/app/tailender/account/SignInScreenTest.kt`

**Interfaces:**
- Consumes: Task 4 `SignInModel`, `SessionGate`, `ProfileModel`; Task 5 components.
- Produces: `suspend fun googleIdToken(activity: Activity, webClientId: String): Pair<String, String>?` (token + raw nonce; null if the user cancels), using Credential Manager `GetSignInWithGoogleOption` with a SHA-256-hashed nonce.

- [ ] **Step 1: Write the failing Robolectric test** `SignInScreenTest`:
  - `continueWithGoogleIsFirst`: the first button reads "Continue with Google"; then an "or" divider; the field labelled "Your email"; the primary button "Email me a code".
  - `codeStepShowsEmailAndResendCountdown`: in state `CodeSent("rahul.m@gmail.com", resendAt = now + 30_000)`, the screen shows "We sent a code to rahul.m@gmail.com" and a disabled "Send a new code in 0:30".
  - `privacyLineShown`: "Riders see your location only while a ride is on." is on the first step.
- [ ] **Step 2:** Run `./gradlew :androidApp:testDebugUnitTest`. Expected: FAIL.
- [ ] **Step 3:** Implement both screens from the canvas "Join" screen (P4). First run asks only for the name (prefilled from Google), then offers "Join a club with a code" and "Plan your first ride" (Plan opens the Rides placeholder until M2). No dead end.
- [ ] **Step 4:** Run `./gradlew :androidApp:testDebugUnitTest :androidApp:assembleDebug`. Expected: PASS.
- [ ] **Step 5:** Commit: `feat(android): sign in with Google or an email code, first run`.

### Task 7: Android profile, garage and settings

**Files:**
- Create: `androidApp/src/main/kotlin/app/tailender/account/ProfileScreen.kt`, `EditBikeSheet.kt`, `settings/SettingsScreen.kt`
- Test: `androidApp/src/test/kotlin/app/tailender/account/ProfileScreenTest.kt`, `settings/SettingsScreenTest.kt`

**Interfaces:**
- Consumes: Task 4 `ProfileModel`, `Settings`; Task 5 components.

- [ ] **Step 1: Write the failing tests:**
  - `ProfileScreenTest.showsMaskedPhoneAndStats`: profile with phone `+919876543210` shows `+91 ••••• 43210`; stats show "0 rides", "0 km" and "—" for who you ride with most (no rides until M3).
  - `ProfileScreenTest.colourSwatchesAreLabelled`: 8 swatches with descriptions "Colour 1, blue" … "Colour 8, sand"; the selected one is announced as selected.
  - `SettingsScreenTest.locationIsAFactNotASwitch`: the text "Only during a ride. Stops when the ride ends." is shown, and there is no toggle in that row.
  - `SettingsScreenTest.themeChangeAppliesAtOnce`: tapping "Day" in the theme control sets `Settings.themeSetting` to `DAY`.
  - `SettingsScreenTest.deleteAccountIsQuiet`: "Delete account" is a text button in the danger colour, at the bottom.
- [ ] **Step 2:** Run `./gradlew :androidApp:testDebugUnitTest`. Expected: FAIL.
- [ ] **Step 3:** Implement. Emergency contacts row shows "Set up before your first ride" (built in M6). "Download my data" and "Delete account" open a sheet saying "Coming before launch" (built in M9). Who can see past rides: Club, Riders I've ridden with, Only me.
- [ ] **Step 4:** Run `./gradlew :androidApp:testDebugUnitTest :androidApp:assembleDebug`. Expected: PASS.
- [ ] **Step 5:** Commit: `feat(android): profile, garage and settings`.

### Task 8: Android clubs

**Files:**
- Create: `androidApp/src/main/kotlin/app/tailender/club/ClubsScreen.kt` (my clubs + create + join by code), `ClubScreen.kt` (lead and rider views), `MembersScreen.kt`, `RequestsSheet.kt`
- Test: `androidApp/src/test/kotlin/app/tailender/club/ClubScreenTest.kt`

**Interfaces:**
- Consumes: Task 4 `ClubsModel`; Task 5 components.

- [ ] **Step 1: Write the failing tests:**
  - `ClubScreenTest.leadSeesRequestsAsTheOnlyAmberElement`: lead view with 2 requests shows "2 join requests" with a "Review" button in the signal style, plus the primary "Plan a ride".
  - `ClubScreenTest.riderViewHasNoRequestsOrPlan`: rider view shows neither "Review" nor "Plan a ride".
  - `ClubScreenTest.membersLinkShowsCount`: 42 members shows "All 42".
  - `ClubScreenTest.roleCountsUseWords`: shows "1 lead", "1 co-lead", "1 sweep", "2 marshals".
- [ ] **Step 2:** Run `./gradlew :androidApp:testDebugUnitTest`. Expected: FAIL.
- [ ] **Step 3:** Implement. Upcoming rides show "No rides planned yet" until M2. The club code shows with a Share button (Android share sheet: "Join Hyderabad Riders on Tailender with code HK7Q2M"). A lead can change a member's role from the members list (segmented control: Rider, Marshal, Sweep, Co-lead, Lead). That needs one more SQL function, `set_member_role(p_club_id, p_user_id, p_role)`, with a pgTAP case "only leads set roles", added to Task 1's files.
- [ ] **Step 4:** Run `supabase test db && ./gradlew :androidApp:testDebugUnitTest :androidApp:assembleDebug`. Expected: PASS.
- [ ] **Step 5:** Commit: `feat(android): clubs, members and join requests`.

### Task 9: Real-phone check

**Files:**
- Create: `docs/milestones/M1-check.md`

- [ ] **Step 1:** The owner pushes the migration to their Supabase project (`docs/backend.md`), turns on Google sign-in (web client ID + Android client with the debug SHA-1) and an SMTP provider. In the email template, the code shows as `{{ .Token }}`.
- [ ] **Step 2:** Install the debug build on an Android phone with `adb install -r`. **Never uninstall or clear data on the owner's phone.**
- [ ] **Step 3:** Run and record each, as pass or fail with a note:
  - Sign in with Google; sign out; sign in with an email code; enter a wrong code once.
  - First run asks only for a name. Set profile colour and bike; reopen the app in airplane mode and see the profile, not sign-in.
  - Theme: Automatic, Day, Night, and reduce motion on.
  - Create a club; share its code; on a second account (second phone or the web Supabase dashboard user), join by code; approve as lead; set a role; try to leave as the last lead.
- [ ] **Step 4:** Commit: `docs: M1 real-phone check`.
