-- LifeOS cloud schema for Supabase PostgreSQL
-- Run this file first in the Supabase SQL editor.
-- The Android app currently runs offline-first; this schema is prepared for
-- the cloud sync phase. Never place a service_role key inside the app.

create extension if not exists pgcrypto;

-- ---------------------------------------------------------------------------
-- Shared helpers
-- ---------------------------------------------------------------------------

create or replace function public.set_updated_at()
returns trigger
language plpgsql
as $$
begin
    new.updated_at = now();
    return new;
end;
$$;

-- ---------------------------------------------------------------------------
-- Profiles (single owner per account)
-- ---------------------------------------------------------------------------

create table if not exists public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,
    name text not null default 'Pengguna LifeOS',
    email text,
    avatar_url text,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

-- ---------------------------------------------------------------------------
-- Work management
-- ---------------------------------------------------------------------------

create table if not exists public.work_items (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    name text not null,
    type text not null default 'OTHER',
    organization text not null default '',
    description text not null default '',
    status text not null default 'PLANNED',
    start_date timestamptz,
    end_date timestamptz,
    target_outcome text not null default '',
    notes text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    sync_status text not null default 'PENDING',
    deleted_at timestamptz,
    constraint work_items_type_check check (type in ('INTERNSHIP','FULL_TIME','PART_TIME','FREELANCE','ORGANIZATION','OTHER')),
    constraint work_items_status_check check (status in ('PLANNED','ACTIVE','ON_HOLD','COMPLETED','CANCELLED')),
    constraint work_items_sync_check check (sync_status in ('SYNCED','PENDING','DELETED'))
);

create table if not exists public.work_milestones (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    work_item_id uuid not null references public.work_items(id) on delete cascade,
    title text not null,
    description text not null default '',
    due_date timestamptz,
    is_completed boolean not null default false,
    completed_at timestamptz,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    sync_status text not null default 'PENDING',
    deleted_at timestamptz,
    constraint work_milestones_sync_check check (sync_status in ('SYNCED','PENDING','DELETED'))
);

-- ---------------------------------------------------------------------------
-- Projects & tasks
-- ---------------------------------------------------------------------------

create table if not exists public.projects (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    name text not null,
    description text not null default '',
    category text not null default 'Umum',
    status text not null default 'PLANNED',
    priority text not null default 'MEDIUM',
    start_date timestamptz,
    target_date timestamptz,
    github_url text not null default '',
    demo_url text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    sync_status text not null default 'PENDING',
    deleted_at timestamptz,
    constraint projects_status_check check (status in ('PLANNED','IN_PROGRESS','ON_HOLD','COMPLETED','ARCHIVED')),
    constraint projects_priority_check check (priority in ('LOW','MEDIUM','HIGH','URGENT')),
    constraint projects_sync_check check (sync_status in ('SYNCED','PENDING','DELETED'))
);

create table if not exists public.tasks (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    title text not null,
    description text not null default '',
    category text not null default 'Umum',
    priority text not null default 'MEDIUM',
    status text not null default 'TODO',
    due_date timestamptz,
    work_item_id uuid references public.work_items(id) on delete set null,
    project_id uuid references public.projects(id) on delete set null,
    completed_at timestamptz,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    sync_status text not null default 'PENDING',
    deleted_at timestamptz,
    constraint tasks_status_check check (status in ('TODO','IN_PROGRESS','COMPLETED','CANCELLED')),
    constraint tasks_priority_check check (priority in ('LOW','MEDIUM','HIGH','URGENT')),
    constraint tasks_sync_check check (sync_status in ('SYNCED','PENDING','DELETED'))
);

-- ---------------------------------------------------------------------------
-- Notes
-- ---------------------------------------------------------------------------

create table if not exists public.notes (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    title text not null,
    content text not null default '',
    category text not null default 'Umum',
    tags text[] not null default '{}',
    is_pinned boolean not null default false,
    is_favorite boolean not null default false,
    is_archived boolean not null default false,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    sync_status text not null default 'PENDING',
    deleted_at timestamptz,
    constraint notes_sync_check check (sync_status in ('SYNCED','PENDING','DELETED'))
);

-- ---------------------------------------------------------------------------
-- Calendar, holidays, important dates
-- ---------------------------------------------------------------------------

create table if not exists public.calendar_events (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    title text not null,
    category text not null default 'GENERAL',
    location text not null default '',
    start_at timestamptz not null,
    end_at timestamptz not null,
    notes text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    sync_status text not null default 'PENDING',
    deleted_at timestamptz,
    constraint calendar_events_category_check check (category in ('GENERAL','WORK','MEETING','INTERVIEW','LEARNING','PERSONAL')),
    constraint calendar_events_sync_check check (sync_status in ('SYNCED','PENDING','DELETED'))
);

create table if not exists public.important_dates (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    name text not null,
    category text not null default 'LAINNYA',
    date date not null,
    month_day int not null,
    birth_year int,
    notes text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    sync_status text not null default 'PENDING',
    deleted_at timestamptz,
    constraint important_dates_category_check check (category in ('KELUARGA','TEMAN','PASANGAN','PENTING','LAINNYA')),
    constraint important_dates_sync_check check (sync_status in ('SYNCED','PENDING','DELETED'))
);

-- Holidays are shared reference data, not owned by a user.
create table if not exists public.holidays (
    id uuid primary key default gen_random_uuid(),
    name text not null,
    date date not null,
    category text not null default 'Nasional',
    is_national boolean not null default true,
    created_at timestamptz not null default now()
);

-- ---------------------------------------------------------------------------
-- Finance
-- ---------------------------------------------------------------------------

create table if not exists public.transactions (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    type text not null default 'EXPENSE',
    amount bigint not null check (amount >= 0),
    category text not null default 'Umum',
    description text not null default '',
    date timestamptz not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    sync_status text not null default 'PENDING',
    deleted_at timestamptz,
    constraint transactions_type_check check (type in ('INCOME','EXPENSE')),
    constraint transactions_sync_check check (sync_status in ('SYNCED','PENDING','DELETED'))
);

-- ---------------------------------------------------------------------------
-- Learning
-- ---------------------------------------------------------------------------

create table if not exists public.learning_tracks (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    title text not null,
    topic text not null default '',
    total_modules int not null default 0 check (total_modules >= 0),
    completed_modules int not null default 0 check (completed_modules >= 0),
    notes text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    sync_status text not null default 'PENDING',
    deleted_at timestamptz,
    constraint learning_tracks_sync_check check (sync_status in ('SYNCED','PENDING','DELETED'))
);

-- ---------------------------------------------------------------------------
-- Career
-- ---------------------------------------------------------------------------

create table if not exists public.job_applications (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    company text not null,
    position text not null,
    source text not null default '',
    applied_date timestamptz not null,
    status text not null default 'APPLIED',
    job_url text not null default '',
    notes text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    sync_status text not null default 'PENDING',
    deleted_at timestamptz,
    constraint job_applications_status_check check (status in ('WISHLIST','APPLIED','SCREENING','INTERVIEW','TECHNICAL_TEST','OFFERING','ACCEPTED','REJECTED','WITHDRAWN')),
    constraint job_applications_sync_check check (sync_status in ('SYNCED','PENDING','DELETED'))
);

create table if not exists public.application_events (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    application_id uuid not null references public.job_applications(id) on delete cascade,
    status text not null,
    note text not null default '',
    event_date timestamptz not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    sync_status text not null default 'PENDING',
    deleted_at timestamptz,
    constraint application_events_sync_check check (sync_status in ('SYNCED','PENDING','DELETED'))
);

-- ---------------------------------------------------------------------------
-- Investments
-- ---------------------------------------------------------------------------

create table if not exists public.stock_holdings (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    ticker text not null,
    company_name text not null default '',
    take_profit numeric(18,4),
    cut_loss numeric(18,4),
    notes text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    sync_status text not null default 'PENDING',
    deleted_at timestamptz,
    constraint stock_holdings_sync_check check (sync_status in ('SYNCED','PENDING','DELETED'))
);

create unique index if not exists stock_holdings_user_ticker_unique
    on public.stock_holdings (user_id, upper(ticker))
    where deleted_at is null;

create table if not exists public.stock_transactions (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    holding_id uuid not null references public.stock_holdings(id) on delete cascade,
    type text not null default 'BUY',
    date timestamptz not null,
    lots int not null check (lots > 0),
    price_per_share numeric(18,4) not null check (price_per_share > 0),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    sync_status text not null default 'PENDING',
    deleted_at timestamptz,
    constraint stock_transactions_type_check check (type in ('BUY','SELL')),
    constraint stock_transactions_sync_check check (sync_status in ('SYNCED','PENDING','DELETED'))
);

-- ---------------------------------------------------------------------------
-- Notifications
-- ---------------------------------------------------------------------------

create table if not exists public.notifications (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    type text not null default 'GENERAL',
    title text not null,
    message text not null,
    related_route text,
    is_read boolean not null default false,
    created_at timestamptz not null default now()
);

-- ---------------------------------------------------------------------------
-- Indexes
-- ---------------------------------------------------------------------------

create index if not exists tasks_user_status_idx on public.tasks (user_id, status) where deleted_at is null;
create index if not exists tasks_user_due_idx on public.tasks (user_id, due_date) where deleted_at is null;
create index if not exists notes_user_updated_idx on public.notes (user_id, updated_at desc) where deleted_at is null;
create index if not exists work_items_user_status_idx on public.work_items (user_id, status) where deleted_at is null;
create index if not exists work_milestones_work_idx on public.work_milestones (work_item_id) where deleted_at is null;
create index if not exists projects_user_status_idx on public.projects (user_id, status) where deleted_at is null;
create index if not exists calendar_events_user_start_idx on public.calendar_events (user_id, start_at) where deleted_at is null;
create index if not exists important_dates_user_month_day_idx on public.important_dates (user_id, month_day) where deleted_at is null;
create index if not exists transactions_user_date_idx on public.transactions (user_id, date desc) where deleted_at is null;
create index if not exists learning_tracks_user_idx on public.learning_tracks (user_id) where deleted_at is null;
create index if not exists job_applications_user_status_idx on public.job_applications (user_id, status) where deleted_at is null;
create index if not exists application_events_application_idx on public.application_events (application_id, event_date);
create index if not exists stock_transactions_holding_idx on public.stock_transactions (holding_id, date);
create index if not exists notifications_user_read_idx on public.notifications (user_id, is_read, created_at desc);
create index if not exists holidays_date_idx on public.holidays (date);

-- ---------------------------------------------------------------------------
-- updated_at triggers
-- ---------------------------------------------------------------------------

do $$
declare t text;
begin
    foreach t in array (array[
        'profiles','work_items','work_milestones','projects','tasks','notes',
        'calendar_events','important_dates','transactions','learning_tracks',
        'job_applications','application_events','stock_holdings','stock_transactions'
    ]::text[]) loop
        execute format('drop trigger if exists set_updated_at on public.%I', t);
        execute format(
            'create trigger set_updated_at before update on public.%I for each row execute function public.set_updated_at()',
            t
        );
    end loop;
end $$;
