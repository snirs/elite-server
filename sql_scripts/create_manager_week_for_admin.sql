-- Create ManagerWeek record for admin user (ID 1)
-- This is needed so admin can manage other users

-- First, let's see what week number we need (current Israeli week)
-- For now, we'll use week 1 as a default

INSERT INTO `manager_week` (
    `manager_id`, 
    `week_nr`, 
    `assigned_by_admin`, 
    `added_by_admin`, 
    `assigned_to_players`, 
    `added_to_players`
) VALUES (
    1,  -- admin user ID
    1,  -- week number (you may need to adjust this)
    10000,  -- amount assigned by admin
    0,  -- amount added by admin
    1000,  -- amount assigned to players (sn01's weekly start)
    0   -- amount added to players
);

-- Verify the ManagerWeek was created
SELECT 'ManagerWeek created for admin:' as info;
SELECT 
    mw.id,
    u.login as manager_login,
    mw.week_nr,
    mw.assigned_by_admin,
    mw.assigned_to_players
FROM manager_week mw
JOIN jhi_user u ON mw.manager_id = u.id
WHERE u.login = 'admin';

-- Also verify the user_manager relationship
SELECT 'User-Manager relationship:' as info;
SELECT 
    um.id,
    m.login as manager_login,
    u.login as user_login,
    um.weekly_start
FROM user_manager um
JOIN jhi_user m ON um.manager_id = m.id
JOIN jhi_user u ON um.user_id = u.id
WHERE u.login = 'sn01';
