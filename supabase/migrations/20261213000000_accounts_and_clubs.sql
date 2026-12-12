-- M1: profiles, bikes and clubs. Every club write goes through the functions below; tables only allow reads.

create table public.profiles (
  id uuid primary key references auth.users (id) on delete cascade,
  display_name text not null default '',
  phone text,
  preferred_colour smallint not null default 1 check (preferred_colour between 1 and 8),
  past_rides_visible_to text not null default 'club' check (past_rides_visible_to in ('club', 'riders', 'only_me')),
  created_at timestamptz not null default now()
);

create table public.bikes (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null unique references public.profiles (id) on delete cascade, -- one bike per rider for now
  name text not null,
  fuel_range_km int not null check (fuel_range_km > 0)
);

create table public.clubs (
  id uuid primary key default gen_random_uuid(),
  name text not null check (char_length(name) between 2 and 40),
  code text not null unique,
  created_by uuid references public.profiles (id) on delete set null,
  created_at timestamptz not null default now()
);

create table public.club_members (
  club_id uuid not null references public.clubs (id) on delete cascade,
  user_id uuid not null references public.profiles (id) on delete cascade, -- FK to profiles lets the app embed display_name
  role text not null default 'rider' check (role in ('lead', 'co_lead', 'sweep', 'marshal', 'rider')),
  joined_at timestamptz not null default now(),
  primary key (club_id, user_id)
);
create index club_members_user_id on public.club_members (user_id);

create table public.club_join_requests (
  id uuid primary key default gen_random_uuid(),
  club_id uuid not null references public.clubs (id) on delete cascade,
  user_id uuid not null references public.profiles (id) on delete cascade,
  status text not null default 'pending' check (status in ('pending', 'approved', 'declined')),
  created_at timestamptz not null default now()
);
create unique index club_join_requests_one_pending on public.club_join_requests (club_id, user_id) where status = 'pending';

alter table public.profiles enable row level security;
alter table public.bikes enable row level security;
alter table public.clubs enable row level security;
alter table public.club_members enable row level security;
alter table public.club_join_requests enable row level security;

-- Membership checks run as definer so the policies below don't recurse into club_members' own policy.
create function public.is_member(p_club uuid) returns boolean
language sql stable security definer set search_path = public as $$
  select exists (select 1 from club_members where club_id = p_club and user_id = auth.uid())
$$;

create function public.is_club_admin(p_club uuid) returns boolean
language sql stable security definer set search_path = public as $$
  select exists (select 1 from club_members where club_id = p_club and user_id = auth.uid() and role in ('lead', 'co_lead'))
$$;

-- You can see a profile if it's yours, you share a club, or it's someone asking to join a club you run.
create function public.can_see_profile(p_user uuid) returns boolean
language sql stable security definer set search_path = public as $$
  select p_user = auth.uid()
    or exists (select 1 from club_members a join club_members b on a.club_id = b.club_id
               where a.user_id = auth.uid() and b.user_id = p_user)
    or exists (select 1 from club_join_requests r join club_members m on m.club_id = r.club_id
               where r.user_id = p_user and r.status = 'pending'
                 and m.user_id = auth.uid() and m.role in ('lead', 'co_lead'))
$$;

create policy "profiles: read" on public.profiles for select using (public.can_see_profile(id));
create policy "profiles: edit own" on public.profiles for update using (id = auth.uid()) with check (id = auth.uid());

create policy "bikes: read" on public.bikes for select using (public.can_see_profile(owner_id));
create policy "bikes: add own" on public.bikes for insert with check (owner_id = auth.uid());
create policy "bikes: edit own" on public.bikes for update using (owner_id = auth.uid()) with check (owner_id = auth.uid());
create policy "bikes: remove own" on public.bikes for delete using (owner_id = auth.uid());

create policy "clubs: members read" on public.clubs for select using (public.is_member(id));
create policy "club_members: members read" on public.club_members for select using (public.is_member(club_id));
create policy "club_join_requests: requester or admins read" on public.club_join_requests for select
  using (user_id = auth.uid() or public.is_club_admin(club_id));

-- A profile for every new sign-in; the name comes from Google when it gave one.
create function public.handle_new_user() returns trigger
language plpgsql security definer set search_path = public as $$
begin
  insert into profiles (id, display_name)
  values (new.id, coalesce(new.raw_user_meta_data ->> 'full_name', new.raw_user_meta_data ->> 'name', ''));
  return new;
end $$;

create trigger on_auth_user_created after insert on auth.users
  for each row execute function public.handle_new_user();

-- Users who signed up before this migration (e.g. M0 test sign-ins) get a profile too.
insert into public.profiles (id) select id from auth.users on conflict (id) do nothing;

create function public.create_club(p_name text) returns public.clubs
language plpgsql security definer set search_path = public as $$
declare
  alphabet constant text := 'ABCDEFGHJKMNPQRSTUVWXYZ23456789'; -- no 0/O, 1/I/L
  v_code text;
  v_club clubs;
begin
  if auth.uid() is null then raise exception 'not_signed_in'; end if;
  loop
    select string_agg(substr(alphabet, 1 + floor(random() * length(alphabet))::int, 1), '')
      into v_code from generate_series(1, 6);
    begin
      insert into clubs (name, code, created_by) values (trim(p_name), v_code, auth.uid()) returning * into v_club;
      exit;
    exception when unique_violation then
      -- code taken: draw another
    end;
  end loop;
  insert into club_members (club_id, user_id, role) values (v_club.id, auth.uid(), 'lead');
  return v_club;
end $$;

-- Returns 'requested' | 'already_member' | 'already_pending' | 'not_found'.
create function public.request_join(p_code text) returns text
language plpgsql security definer set search_path = public as $$
declare
  v_club uuid;
begin
  if auth.uid() is null then raise exception 'not_signed_in'; end if;
  select id into v_club from clubs where code = upper(regexp_replace(p_code, '[[:space:]-]', '', 'g'));
  if v_club is null then return 'not_found'; end if;
  if exists (select 1 from club_members where club_id = v_club and user_id = auth.uid()) then return 'already_member'; end if;
  if exists (select 1 from club_join_requests where club_id = v_club and user_id = auth.uid() and status = 'pending') then
    return 'already_pending';
  end if;
  insert into club_join_requests (club_id, user_id) values (v_club, auth.uid());
  return 'requested';
end $$;

create function public.review_join_request(p_request_id uuid, p_approve boolean) returns void
language plpgsql security definer set search_path = public as $$
declare
  r club_join_requests;
begin
  select * into r from club_join_requests where id = p_request_id and status = 'pending' for update;
  if r.id is null then raise exception 'not_found'; end if;
  if not exists (select 1 from club_members where club_id = r.club_id and user_id = auth.uid() and role in ('lead', 'co_lead')) then
    raise exception 'not_allowed';
  end if;
  update club_join_requests set status = case when p_approve then 'approved' else 'declined' end where id = r.id;
  if p_approve then
    insert into club_members (club_id, user_id, role) values (r.club_id, r.user_id, 'rider') on conflict do nothing;
  end if;
end $$;

create function public.leave_club(p_club_id uuid) returns void
language plpgsql security definer set search_path = public as $$
begin
  perform 1 from clubs where id = p_club_id for update; -- two leads leaving at once can't both pass the check
  if exists (select 1 from club_members where club_id = p_club_id and user_id = auth.uid() and role = 'lead')
     and (select count(*) from club_members where club_id = p_club_id and role = 'lead') = 1 then
    raise exception 'last_lead';
  end if;
  delete from club_members where club_id = p_club_id and user_id = auth.uid();
end $$;

-- Only a lead assigns roles (DESIGN-SPEC §1: the lead assigns co-lead, sweep and marshals). A club always keeps a lead.
create function public.set_member_role(p_club_id uuid, p_user_id uuid, p_role text) returns void
language plpgsql security definer set search_path = public as $$
begin
  perform 1 from clubs where id = p_club_id for update;
  if not exists (select 1 from club_members where club_id = p_club_id and user_id = auth.uid() and role = 'lead') then
    raise exception 'not_allowed';
  end if;
  if not exists (select 1 from club_members where club_id = p_club_id and user_id = p_user_id) then
    raise exception 'not_found';
  end if;
  if p_role <> 'lead'
     and (select role from club_members where club_id = p_club_id and user_id = p_user_id) = 'lead'
     and (select count(*) from club_members where club_id = p_club_id and role = 'lead') = 1 then
    raise exception 'last_lead';
  end if;
  update club_members set role = p_role where club_id = p_club_id and user_id = p_user_id;
end $$;
