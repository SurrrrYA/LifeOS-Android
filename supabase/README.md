# Supabase Setup — LifeOS

The Android app is **offline-first**. Cloud sync is optional: the app works
without an account, and login is only required to synchronize data.

## 1. Create the project

1. Create a project at https://supabase.com.
2. Open **SQL Editor**.
3. Run the files in this order:
   - `01_schema.sql`
   - `02_rls.sql`
   - `03_realtime.sql` (optional)

`02_rls.sql` also grants table privileges to the `authenticated` role. Re-run
it after pulling changes if you previously applied an older version.

Note: Supabase may show a “destructive operation” warning because the scripts
use `drop policy if exists` / `drop trigger if exists` so they can be re-run.
The scripts never drop tables or delete data.

## 2. Seed holidays (optional)

The Android app seeds Indonesian holidays 2026–2027 locally on first launch.
If you also want them in the cloud, insert them into `public.holidays` using the
Supabase Table Editor or SQL.

## 3. Credentials

For the Android app, put the values in `local.properties` (never committed):

```
SUPABASE_URL=https://your-project.supabase.co
SUPABASE_ANON_KEY=your-anon-or-publishable-key
```

They are exposed to Kotlin as `BuildConfig.SUPABASE_URL` and
`BuildConfig.SUPABASE_ANON_KEY`.

Never put the `service_role` key in the APK. All tables use RLS so a user can
only read/write their own rows.

Create the single owner account in **Authentication → Users → Add user** and
enable **Auto Confirm User**. For initial testing, disable **Confirm email** in
the Email provider settings.

## 4. Sync design

Implemented in the Android app:

- Login email/password through Supabase Auth.
- Session access/refresh tokens stored encrypted with Android Keystore.
- Sync for all personal-data tables: tasks, notes, work items, milestones,
  projects, calendar events, important dates, finance transactions, learning
  tracks, career applications/events, and investment holdings/transactions.
- Push pending local rows, pull with `updated_at`, last-write-wins conflict
  handling with a recorded conflict count.
- WorkManager periodic sync (15 minutes) and manual “Sync sekarang”.
- Soft deletes via `deleted_at`; local deletes are pushed before cleanup.
- Local data is bound to the first cloud account used. Signing in with a
  different account blocks sync until local data is cleared, preventing
  accidental cross-account mixing.

Device preferences, local notifications, holidays, and weather/stock caches
remain local by design.

The database already contains the columns needed by the offline-first client:

- `id` UUID primary key
- `created_at`, `updated_at`
- `sync_status` (`SYNCED`, `PENDING`, `DELETED`)
- `deleted_at` for soft delete

Planned flow (already used for the four synced tables):

1. Local change is written to Room with `sync_status = PENDING`.
2. WorkManager pushes pending rows with PostgREST upsert (`on_conflict=id`).
3. Pull rows updated after the last sync timestamp.
4. Resolve conflicts with last-write-wins on `updated_at`, and keep a conflict
   counter so overwrites are visible to the user.
5. Soft-deleted rows are pushed with `deleted_at` before local cleanup.

## 5. Security checklist

- RLS enabled on every user table (see `02_rls.sql`).
- `user_id` is validated with `auth.uid()` on insert and update.
- Child tables also carry `user_id` so they are protected independently.
- `profiles.id` maps directly to `auth.users.id`.
- Keep secrets out of the Android project; only the anon key is publishable.
