-- SQL Migration for NoorLearn (Supabase)
-- Safe to run multiple times (idempotent) on an existing Supabase project.

-- User Profiles table
create table if not exists public.user_profiles (
  id uuid references auth.users(id) on delete cascade not null primary key,
  name text,
  role_mode text,
  learning_level text,
  primary_goal text,
  daily_commitment text,
  heart_state text,
  struggle_tags text,
  faith_baseline text,
  current_streak integer default 0,
  longest_streak integer default 0,
  last_activity_date text,
  created_at timestamptz default now()
);

-- Safe idempotent columns for existing deployments (Phase 1 empathy onboarding & AuthViewModel sync)
alter table public.user_profiles add column if not exists heart_state text;
alter table public.user_profiles add column if not exists struggle_tags text;
alter table public.user_profiles add column if not exists faith_baseline text;
alter table public.user_profiles add column if not exists streak_days integer default 0;
alter table public.user_profiles add column if not exists surahs_read integer default 0;
alter table public.user_profiles add column if not exists study_minutes integer default 0;

-- Enable RLS for user_profiles
alter table public.user_profiles enable row level security;
drop policy if exists "Users can view own profile" on public.user_profiles;
create policy "Users can view own profile" on public.user_profiles for select using (auth.uid() = id);
drop policy if exists "Users can insert own profile" on public.user_profiles;
create policy "Users can insert own profile" on public.user_profiles for insert with check (auth.uid() = id);
drop policy if exists "Users can update own profile" on public.user_profiles;
create policy "Users can update own profile" on public.user_profiles for update using (auth.uid() = id);
drop policy if exists "Users can delete own profile" on public.user_profiles;
create policy "Users can delete own profile" on public.user_profiles for delete using (auth.uid() = id);

-- Surahs table (keeps legacy columns + aligns with SurahDto)
create table if not exists public.surahs (
  id integer primary key,
  name_arabic text not null,
  name_english_translation text not null,
  revelation_type text not null,
  number_of_ayahs integer not null
);
alter table public.surahs add column if not exists arabic_name text;
alter table public.surahs add column if not exists name text;
alter table public.surahs add column if not exists "nameRoman" text;
alter table public.surahs add column if not exists total_ayah integer;
alter table public.surahs add column if not exists meaning text;
alter table public.surahs enable row level security;
drop policy if exists "Surahs are public" on public.surahs;
create policy "Surahs are public" on public.surahs for select using (true);

-- Ayahs table (keeps legacy columns + aligns with AyahDto)
create table if not exists public.ayahs (
  id integer primary key,
  surah_id integer references public.surahs(id) on delete cascade,
  ayah_number integer not null,
  text_arabic text not null,
  text_translation text not null,
  audio_url text
);
alter table public.ayahs add column if not exists arabic_text text;
alter table public.ayahs add column if not exists translation_en text;
alter table public.ayahs add column if not exists transliteration text;
alter table public.ayahs enable row level security;
drop policy if exists "Ayahs are public" on public.ayahs;
create policy "Ayahs are public" on public.ayahs for select using (true);

-- Hadiths table
create table if not exists public.hadiths (
  id text primary key,
  collection_id text not null,
  hadith_number text not null,
  text_arabic text not null,
  text_translation text not null,
  is_daily boolean default false
);
alter table public.hadiths enable row level security;
drop policy if exists "Hadiths are public" on public.hadiths;
create policy "Hadiths are public" on public.hadiths for select using (true);

-- Prophets table
create table if not exists public.prophets (
  id integer primary key,
  name text not null,
  arabic_name text not null,
  period text,
  summary text,
  moral_lesson text,
  image_url text,
  audio_url text
);
alter table public.prophets enable row level security;
drop policy if exists "Prophets are public" on public.prophets;
create policy "Prophets are public" on public.prophets for select using (true);

-- Bookmarks table
create table if not exists public.bookmarks (
  id text primary key,
  user_id uuid references auth.users(id) on delete cascade,
  type text not null,
  reference_id text not null,
  timestamp bigint not null
);
alter table public.bookmarks enable row level security;
drop policy if exists "Users manage own bookmarks" on public.bookmarks;
create policy "Users manage own bookmarks" on public.bookmarks for select using (auth.uid() = user_id);
drop policy if exists "Users can insert bookmarks" on public.bookmarks;
create policy "Users can insert bookmarks" on public.bookmarks for insert with check (auth.uid() = user_id);
drop policy if exists "Users can delete own bookmarks" on public.bookmarks;
create policy "Users can delete own bookmarks" on public.bookmarks for delete using (auth.uid() = user_id);

-- Reflections table (syncs with ReflectionDto / ReflectionJournalScreen)
create table if not exists public.reflections (
  id text primary key,
  user_id uuid references auth.users(id) on delete cascade not null,
  content text not null,
  date text not null,
  linked_ayah_id integer,
  created_at timestamptz default now()
);
alter table public.reflections enable row level security;
drop policy if exists "Users can view own reflections" on public.reflections;
create policy "Users can view own reflections" on public.reflections for select using (auth.uid() = user_id);
drop policy if exists "Users can insert own reflections" on public.reflections;
create policy "Users can insert own reflections" on public.reflections for insert with check (auth.uid() = user_id);
drop policy if exists "Users can update own reflections" on public.reflections;
create policy "Users can update own reflections" on public.reflections for update using (auth.uid() = user_id);
drop policy if exists "Users can delete own reflections" on public.reflections;
create policy "Users can delete own reflections" on public.reflections for delete using (auth.uid() = user_id);

-- Recitation Logs table
create table if not exists public.recitation_logs (
  id text primary key,
  user_id uuid references auth.users(id) on delete cascade,
  surah_id integer,
  ayah_id integer,
  transcribed_text text not null,
  accuracy_score float not null,
  tip_ai text,
  timestamp bigint not null
);
alter table public.recitation_logs enable row level security;
drop policy if exists "Users view own recitation logs" on public.recitation_logs;
create policy "Users view own recitation logs" on public.recitation_logs for select using (auth.uid() = user_id);
drop policy if exists "Users insert own recitation logs" on public.recitation_logs;
create policy "Users insert own recitation logs" on public.recitation_logs for insert with check (auth.uid() = user_id);
drop policy if exists "Users delete own recitation logs" on public.recitation_logs;
create policy "Users delete own recitation logs" on public.recitation_logs for delete using (auth.uid() = user_id);

-- FCM Device Push Tokens (users manage only their own token rows)
create table if not exists public.device_tokens (
  fcm_token text primary key,
  user_id uuid references auth.users(id) on delete cascade not null,
  language_code text default 'en',
  platform text default 'android',
  updated_at timestamptz default now()
);
alter table public.device_tokens enable row level security;
drop policy if exists "Users view own tokens" on public.device_tokens;
create policy "Users view own tokens" on public.device_tokens for select using (auth.uid() = user_id);
drop policy if exists "Users upsert own tokens" on public.device_tokens;
create policy "Users upsert own tokens" on public.device_tokens for insert with check (auth.uid() = user_id);
drop policy if exists "Users update own tokens" on public.device_tokens;
create policy "Users update own tokens" on public.device_tokens for update using (auth.uid() = user_id);
drop policy if exists "Users delete own tokens" on public.device_tokens;
create policy "Users delete own tokens" on public.device_tokens for delete using (auth.uid() = user_id);

-- Public Cloud Announcements (read-only for app clients; written only by service_role / Edge Function)
create table if not exists public.cloud_announcements (
  id text primary key,
  title text not null,
  body text not null,
  target_route text default 'dashboard',
  language_code text default 'all',
  published boolean default true,
  created_at timestamptz default now()
);
alter table public.cloud_announcements enable row level security;
drop policy if exists "Published announcements are public" on public.cloud_announcements;
create policy "Published announcements are public" on public.cloud_announcements for select using (published = true);

-- Account Deletion RPC (Google Play Store account-deletion requirement)
create or replace function public.delete_user_account()
returns void
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  current_uid uuid := auth.uid();
begin
  if current_uid is null then
    raise exception 'Not authenticated';
  end if;

  delete from public.device_tokens where user_id = current_uid;
  delete from public.reflections where user_id = current_uid;
  delete from public.recitation_logs where user_id = current_uid;
  delete from public.bookmarks where user_id = current_uid;
  delete from public.user_profiles where id = current_uid;
  delete from auth.users where id = current_uid;
end;
$$;

revoke all on function public.delete_user_account() from anon, public;
grant execute on function public.delete_user_account() to authenticated;
