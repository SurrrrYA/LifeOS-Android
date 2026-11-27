-- LifeOS Row Level Security policies
-- Run after 01_schema.sql in the Supabase SQL editor.
-- Every authenticated user can only access rows they own.

-- ---------------------------------------------------------------------------
-- Profile
-- ---------------------------------------------------------------------------

alter table public.profiles enable row level security;

drop policy if exists "profiles_select_own" on public.profiles;
create policy "profiles_select_own" on public.profiles
    for select using (auth.uid() = id);

drop policy if exists "profiles_insert_own" on public.profiles;
create policy "profiles_insert_own" on public.profiles
    for insert with check (auth.uid() = id);

drop policy if exists "profiles_update_own" on public.profiles;
create policy "profiles_update_own" on public.profiles
    for update using (auth.uid() = id) with check (auth.uid() = id);

drop policy if exists "profiles_delete_own" on public.profiles;
create policy "profiles_delete_own" on public.profiles
    for delete using (auth.uid() = id);

-- Create a profile automatically when a Supabase Auth user signs up.
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer set search_path = public
as $$
begin
    insert into public.profiles (id, name, email)
    values (
        new.id,
        coalesce(new.raw_user_meta_data ->> 'name', 'Pengguna LifeOS'),
        new.email
    )
    on conflict (id) do nothing;
    return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
    after insert on auth.users
    for each row execute function public.handle_new_user();

-- ---------------------------------------------------------------------------
-- User-owned tables
-- ---------------------------------------------------------------------------

do $$
declare t text;
begin
    foreach t in array (array[
        'tasks','notes','work_items','work_milestones','projects',
        'calendar_events','important_dates','transactions','learning_tracks',
        'job_applications','application_events','stock_holdings',
        'stock_transactions','notifications'
    ]::text[]) loop
        execute format('alter table public.%I enable row level security', t);

        execute format('drop policy if exists "lifeos_select_own" on public.%I', t);
        execute format(
            'create policy "lifeos_select_own" on public.%I for select using (auth.uid() = user_id)',
            t
        );

        execute format('drop policy if exists "lifeos_insert_own" on public.%I', t);
        execute format(
            'create policy "lifeos_insert_own" on public.%I for insert with check (auth.uid() = user_id)',
            t
        );

        execute format('drop policy if exists "lifeos_update_own" on public.%I', t);
        execute format(
            'create policy "lifeos_update_own" on public.%I for update using (auth.uid() = user_id) with check (auth.uid() = user_id)',
            t
        );

        execute format('drop policy if exists "lifeos_delete_own" on public.%I', t);
        execute format(
            'create policy "lifeos_delete_own" on public.%I for delete using (auth.uid() = user_id)',
            t
        );
    end loop;
end $$;

-- ---------------------------------------------------------------------------
-- Table privileges for authenticated users
-- RLS still restricts every row to its owner.
-- ---------------------------------------------------------------------------

grant usage on schema public to authenticated;

grant select, insert, update, delete
on all tables in schema public
to authenticated;

grant select on public.holidays to authenticated;

alter default privileges in schema public
grant select, insert, update, delete on tables to authenticated;

-- ---------------------------------------------------------------------------
-- Shared holidays (read-only for the app)
-- ---------------------------------------------------------------------------

alter table public.holidays enable row level security;

drop policy if exists "holidays_read_authenticated" on public.holidays;
create policy "holidays_read_authenticated" on public.holidays
    for select to authenticated using (true);

-- Writes to holidays should be performed with a service role / SQL editor only.
