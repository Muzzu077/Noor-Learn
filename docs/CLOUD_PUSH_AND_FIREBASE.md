# Cloud Push (FCM) & Supabase Setup Guide

Noor Learn supports **three notification layers** simultaneously — with zero build failures if Firebase isn't configured yet:

1. **Offline Exact Reminders (Active Out of the Box):** Daily Qur'an, Midday Heart Check-In, Evening Reflection, and customized local Masjid 5-prayer alerts via Android `AlarmManager`.
2. **Online GitHub Release & Supabase Announcements (Zero Firebase Needed):** When the device reconnects to the internet (checked at most once every 12 hours), `CloudNotificationChecker` checks GitHub Releases for a newer APK and polls `public.cloud_announcements` in Supabase.
3. **Instant Closed-App Push via FCM (Optional Activation):** Receives broadcast messages even when Noor Learn is completely closed using `NoorFirebaseMessagingService` and topic subscriptions (`noor_all`, `noor_en`, `noor_te`, `noor_hi`, `noor_ta`, `noor_ur`).

## 1. Apply the Updated Supabase Schema
Run [`android/supabase/schema.sql`](../android/supabase/schema.sql) in your Supabase **SQL Editor** (it is 100% idempotent). This adds:
- Missing `user_profiles`, `surahs`, and `ayahs` columns matching the Android DTOs
- `public.device_tokens` (RLS-protected per user, deleted automatically in `delete_user_account()`)
- `public.cloud_announcements` (public read-only when `published = true`)

## 2. Deploy the `send-announcement` Edge Function
```bash
supabase secrets set ADMIN_PUSH_SECRET="your-strong-random-secret"
supabase functions deploy send-announcement
```

Test sending an announcement to all GitHub APK users (works even before Firebase!):
```bash
curl -X POST "https://<PROJECT_REF>.supabase.co/functions/v1/send-announcement" \
  -H "Content-Type: application/json" \
  -H "x-admin-secret: your-strong-random-secret" \
  -d '{"title":"Jumu'\''ah Mubarak","body":"Read Surah Al-Kahf today for light until next Friday.","target_route":"ayah_reader/18/Al-Kahf?ayah=1","language_code":"all"}'
```

## 3. Activate Instant FCM Push (Optional)
1. Create a Firebase project and register Android package `com.noorlearn`.
2. Download `google-services.json` and place it at `android/app/google-services.json` (**do not commit** if private; it auto-activates the `com.google.gms.google-services` Gradle plugin when present).
3. For GitHub Actions CI releases, add secret **`GOOGLE_SERVICES_JSON_BASE64`** (base64 of `google-services.json`). The workflow decodes it automatically when present.
4. Generate a Firebase Admin service account JSON and store it in Supabase:
   ```bash
   supabase secrets set FCM_SERVICE_ACCOUNT_JSON="$(cat service-account.json)"
   ```
   Once set, `send-announcement` stores the announcement in Supabase **and** pushes it instantaneously via FCM HTTP v1 to closed devices!
