# Backend (Supabase)

The database lives in `supabase/`: one migration per change in `supabase/migrations/`, pgTAP tests in `supabase/tests/`.

## Run it on this Mac

Needs Docker running and the Supabase CLI (`brew install supabase/tap/supabase`).

```bash
supabase start          # first run pulls the Docker images (1–2 GB)
supabase db reset       # rebuild the local database from the migrations
supabase test db        # run the database tests
supabase stop           # when done
```

`supabase start` prints a local API URL and keys. They are throwaway demo values for this Mac only. Sign-in emails go to Mailpit at http://127.0.0.1:54324, not to real inboxes.

To point a debug build at the local stack from an emulator, put `SUPABASE_URL=http://10.0.2.2:54321` and the printed anon key in `local.properties`.

## Push to your project (owner)

Pushing changes your live database, so it's your call each time.

```bash
supabase login
supabase link --project-ref <your-project-ref>   # once
supabase db push                                  # applies new migrations
```

Then, in the Supabase dashboard:

1. **Authentication → Emails → Templates:** set both "Magic link" and "Confirm signup" to the contents of `supabase/templates/sign_in_code.html`, subject "Your Tailender code". Without this, riders get a link instead of the 6-digit code.
2. **Authentication → Emails → SMTP:** add an email provider (Resend, Postmark, Amazon SES…). Supabase's built-in sender is for testing only and sends a few emails an hour.
3. **Authentication → Rate Limits:** set the minimum interval between emails to the same address to **30 seconds** or less. The app lets riders ask for a new code after 30 s; the hosted default (60 s) would refuse that with "Too many tries".
4. **Authentication → Sign in / Providers → Google:** turn on, paste the **web** OAuth client ID and secret from Google Cloud, and add the Android client ID to "Authorized client IDs". The Android client needs the app's SHA-1 (`./gradlew :androidApp:signingReport`).
5. Put the project URL, anon key and the web client ID in `local.properties` (`SUPABASE_URL`, `SUPABASE_ANON_KEY`, `GOOGLE_WEB_CLIENT_ID`).
