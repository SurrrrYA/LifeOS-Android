# Supabase Setup — LifeOS

The Android app is **offline-first**. The cloud database is prepared but not
activated yet because no Supabase project credentials are configured.

## 1. Create the project

1. Create a project at https://supabase.com.
2. Open **SQL Editor**.
3. Run the files in this order:
   - `01_schema.sql`
   - `02_rls.sql`
   - `03_realtime.sql` (optional)

## 2. Seed holidays (optional)

The Android app seeds Indonesian holidays 2026–2027 locally on first launch.
If you also want them in the cloud, insert them into `public.holidays` using the
Supabase Table Editor or SQL.

## 3. Credentials

Use only the **Project URL** and **anon/publishable key** in the Android app:

```
SUPABASE_URL=https://your-project.supabase.co
SUPABASE_ANON_KEY=your-anon-key
```

Never put the `service_role` key in the APK. All tables use RLS so a user can
only read/write their own rows.

## 4. Sync design (next phase)

The database already contains the columns needed by the offline-first client:

- `id` UUID primary key
- `created_at`, `updated_at`
- `sync_status` (`SYNCED`, `PENDING`, `DELETED`)
- `deleted_at` for soft delete

Planned flow:

1. Local change is written to Room with `sync_status = PENDING`.
2. WorkManager pushes pending rows with PostgREST upsert (`on_conflict=id`).
3. Pull rows updated after the last sync timestamp.
4. Resolve conflicts with last-write-wins on `updated_at`, and keep a conflict
   marker instead of silently overwriting local changes.
5. Soft-deleted rows are pushed with `deleted_at` before local cleanup.

## 5. Security checklist

- RLS enabled on every user table (see `02_rls.sql`).
- `user_id` is validated with `auth.uid()` on insert and update.
- Child tables also carry `user_id` so they are protected independently.
- `profiles.id` maps directly to `auth.users.id`.
- Keep secrets out of the Android project; only the anon key is publishable.
