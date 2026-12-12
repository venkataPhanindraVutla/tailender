-- pgTAP: profiles, bikes and clubs with row rules. Run: supabase test db
begin;
create extension if not exists pgtap with schema extensions;
select plan(34);

-- Helpers: act as a signed-in user, or go back to the test superuser.
create function pg_temp.login(uid uuid) returns void language plpgsql as $$
begin
  perform set_config('request.jwt.claims', json_build_object('sub', uid, 'role', 'authenticated')::text, true);
  perform set_config('role', 'authenticated', true);
end $$;

insert into auth.users (id, email, raw_user_meta_data) values
  ('11111111-1111-1111-1111-111111111111', 'lead@test.in',     '{"full_name":"Lead Rider"}'),
  ('22222222-2222-2222-2222-222222222222', 'co@test.in',       '{"full_name":"Co Lead"}'),
  ('33333333-3333-3333-3333-333333333333', 'rider@test.in',    '{"full_name":"Plain Rider"}'),
  ('44444444-4444-4444-4444-444444444444', 'outsider@test.in', '{}'),
  ('55555555-5555-5555-5555-555555555555', 'joiner@test.in',   '{"name":"New Joiner"}');

-- new user gets a profile
select is((select preferred_colour from public.profiles where id = '11111111-1111-1111-1111-111111111111'), 1::smallint, 'new user gets a profile with colour 1');
select is((select display_name from public.profiles where id = '11111111-1111-1111-1111-111111111111'), 'Lead Rider', 'display name comes from the Google full_name');
select is((select display_name from public.profiles where id = '55555555-5555-5555-5555-555555555555'), 'New Joiner', 'or from name');
select is((select display_name from public.profiles where id = '44444444-4444-4444-4444-444444444444'), '', 'empty when Google gave no name');

-- create_club makes the caller lead
select pg_temp.login('11111111-1111-1111-1111-111111111111');
create temp table club as select * from public.create_club('Hyderabad Riders');
select ok((select code ~ '^[A-HJ-KMNP-Z2-9]{6}$' from club), 'club code is 6 unambiguous characters');
select is((select role from public.club_members where user_id = '11111111-1111-1111-1111-111111111111'), 'lead', 'creator is lead');
select throws_ok($$ insert into public.clubs (name, code) values ('Sneaky', 'AAAAAA') $$, '42501', null, 'clubs cannot be inserted directly');

-- request_join is idempotent
select is(public.request_join((select code from club)), 'already_member', 'a member gets already_member');
select pg_temp.login('55555555-5555-5555-5555-555555555555');
select is(public.request_join(lower((select code from club))), 'requested', 'first request (code case does not matter)');
select is(public.request_join((select code from club)), 'already_pending', 'second request is already_pending');
select is(public.request_join('ZZZZZ9'), 'not_found', 'unknown code is not_found');
select pg_temp.login('33333333-3333-3333-3333-333333333333');
select is(public.request_join((select code from club)), 'requested', 'rider requests too');
select pg_temp.login('22222222-2222-2222-2222-222222222222');
select is(public.request_join((select code from club)), 'requested', 'co requests too');

reset role;
create temp table req as select user_id, id from public.club_join_requests;
grant select on club, req to authenticated;

-- only leads review
select pg_temp.login('11111111-1111-1111-1111-111111111111');
select lives_ok(format('select public.review_join_request(%L, true)', (select id from req where user_id = '33333333-3333-3333-3333-333333333333')), 'lead approves the rider');
select lives_ok(format('select public.review_join_request(%L, true)', (select id from req where user_id = '22222222-2222-2222-2222-222222222222')), 'lead approves co');
reset role;
update public.club_members set role = 'co_lead' where user_id = '22222222-2222-2222-2222-222222222222';
select pg_temp.login('33333333-3333-3333-3333-333333333333');
select throws_ok(format('select public.review_join_request(%L, true)', (select id from req where user_id = '55555555-5555-5555-5555-555555555555')), 'P0001', 'not_allowed', 'a rider cannot review');
select pg_temp.login('22222222-2222-2222-2222-222222222222');
select lives_ok(format('select public.review_join_request(%L, true)', (select id from req where user_id = '55555555-5555-5555-5555-555555555555')), 'a co-lead approves');
reset role;
select is((select role from public.club_members where user_id = '55555555-5555-5555-5555-555555555555'), 'rider', 'approved joiner is a rider');
select is((select status from public.club_join_requests where user_id = '55555555-5555-5555-5555-555555555555'), 'approved', 'request is approved');

-- non-members cannot read a club
select pg_temp.login('44444444-4444-4444-4444-444444444444');
select is((select count(*) from public.club_members where club_id = (select id from club)), 0::bigint, 'outsider sees no members');
select is((select count(*) from public.clubs), 0::bigint, 'outsider sees no clubs');

-- members can read each other's profile, outsiders cannot
select is((select count(*) from public.profiles where id = '22222222-2222-2222-2222-222222222222'), 0::bigint, 'outsider cannot read a member profile');
select pg_temp.login('33333333-3333-3333-3333-333333333333');
select is((select display_name from public.profiles where id = '22222222-2222-2222-2222-222222222222'), 'Co Lead', 'member reads a fellow member');

-- users edit only their own profile and bike
select pg_temp.login('44444444-4444-4444-4444-444444444444');
update public.profiles set display_name = 'Hacked' where id = '33333333-3333-3333-3333-333333333333';
update public.profiles set display_name = 'Outsider' where id = '44444444-4444-4444-4444-444444444444';
select throws_ok($$ insert into public.bikes (owner_id, name, fuel_range_km) values ('33333333-3333-3333-3333-333333333333', 'Not mine', 300) $$, '42501', null, 'cannot add a bike for someone else');
reset role;
select is((select display_name from public.profiles where id = '33333333-3333-3333-3333-333333333333'), 'Plain Rider', 'other profile unchanged');
select is((select display_name from public.profiles where id = '44444444-4444-4444-4444-444444444444'), 'Outsider', 'own profile updated');

-- only leads set roles
select pg_temp.login('22222222-2222-2222-2222-222222222222');
select throws_ok(format('select public.set_member_role(%L, %L, %L)', (select id from club), '33333333-3333-3333-3333-333333333333', 'marshal'), 'P0001', 'not_allowed', 'a co-lead cannot set roles');
select pg_temp.login('33333333-3333-3333-3333-333333333333');
select throws_ok(format('select public.set_member_role(%L, %L, %L)', (select id from club), '33333333-3333-3333-3333-333333333333', 'lead'), 'P0001', 'not_allowed', 'a rider cannot promote themself');
select pg_temp.login('11111111-1111-1111-1111-111111111111');
select lives_ok(format('select public.set_member_role(%L, %L, %L)', (select id from club), '33333333-3333-3333-3333-333333333333', 'marshal'), 'the lead makes a rider a marshal');
select throws_ok(format('select public.set_member_role(%L, %L, %L)', (select id from club), '11111111-1111-1111-1111-111111111111', 'rider'), 'P0001', 'last_lead', 'the only lead cannot step down');
select throws_ok(format('select public.set_member_role(%L, %L, %L)', (select id from club), '44444444-4444-4444-4444-444444444444', 'marshal'), 'P0001', 'not_found', 'cannot set a role for a non-member');
reset role;
select is((select role from public.club_members where user_id = '33333333-3333-3333-3333-333333333333'), 'marshal', 'role is saved');

-- last lead cannot leave
select pg_temp.login('11111111-1111-1111-1111-111111111111');
select throws_ok(format('select public.leave_club(%L)', (select id from club)), 'P0001', 'last_lead', 'the only lead cannot leave');
reset role;
update public.club_members set role = 'lead' where user_id = '22222222-2222-2222-2222-222222222222';
select pg_temp.login('11111111-1111-1111-1111-111111111111');
select lives_ok(format('select public.leave_club(%L)', (select id from club)), 'a lead can leave once there is another lead');

select * from finish();
rollback;
