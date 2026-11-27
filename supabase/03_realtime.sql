-- Optional: enable Supabase Realtime for LifeOS tables.
-- Run after 01_schema.sql. Safe to run more than once.

do $$
declare
    t text;
begin
    if exists (select 1 from pg_publication where pubname = 'supabase_realtime') then
        foreach t in array (array[
            'tasks','notes','work_items','work_milestones','projects',
            'calendar_events','important_dates','transactions','learning_tracks',
            'job_applications','application_events','stock_holdings',
            'stock_transactions','notifications'
        ]::text[]) loop
            if not exists (
                select 1
                from pg_publication_tables
                where pubname = 'supabase_realtime'
                  and schemaname = 'public'
                  and tablename = t
            ) then
                execute format('alter publication supabase_realtime add table public.%I', t);
            end if;
        end loop;
    end if;
end $$;
