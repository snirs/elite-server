-- Fix the admin's ManagerWeek record to use the correct current week number
-- The system expects week 74 (current Israeli week), not week 1

-- First, delete the incorrect week 1 record
DELETE FROM manager_week WHERE manager_id = 1 AND week_nr = 1;

-- Create the correct ManagerWeek record for week 74
INSERT INTO `manager_week` (
    `manager_id`, 
    `week_nr`, 
    `assigned_by_admin`, 
    `added_by_admin`, 
    `assigned_to_players`, 
    `added_to_players`
) VALUES (
    1,  -- admin user ID
    74, -- current Israeli week number
    100000,  -- amount assigned by admin (same as other managers)
    0,  -- amount added by admin
    1000,  -- amount assigned to players (sn01's weekly start)
    0   -- amount added to players
);

-- Verify the fix
SELECT 'Admin ManagerWeek fixed:' as info;
SELECT 
    mw.id,
    u.login as manager_login,
    mw.week_nr,
    mw.assigned_by_admin,
    mw.assigned_to_players
FROM manager_week mw
JOIN jhi_user u ON mw.manager_id = u.id
WHERE u.login = 'admin';

-- Also verify the user_manager relationship still exists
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
