-- Create UserWeek record for sn01 user
-- This is the final piece needed for login to work

INSERT INTO `user_week` (
    `user_id`, 
    `manager_id`, 
    `week_nr`, 
    `start_balance`, 
    `added_balance`, 
    `balance`
) VALUES (
    239,  -- sn01 user ID
    1,    -- admin manager ID
    74,   -- current week number
    1000, -- weekly start amount (from user_manager.weekly_start)
    0,    -- added balance
    1000.00  -- initial balance (same as start_balance)
);

-- Verify the UserWeek was created
SELECT 'UserWeek created for sn01:' as info;
SELECT 
    uw.id,
    u.login as user_login,
    m.login as manager_login,
    uw.week_nr,
    uw.start_balance,
    uw.balance
FROM user_week uw
JOIN jhi_user u ON uw.user_id = u.id
JOIN jhi_user m ON uw.manager_id = m.id
WHERE u.login = 'sn01';

-- Also verify all the relationships exist
SELECT 'All relationships verified:' as info;
SELECT 
    'User exists:' as check_item, u.login, u.activated
FROM jhi_user u WHERE u.login = 'sn01'
UNION ALL
SELECT 
    'User-Manager exists:' as check_item, CONCAT(u.login, ' -> ', m.login), um.weekly_start
FROM user_manager um
JOIN jhi_user u ON um.user_id = u.id
JOIN jhi_user m ON um.manager_id = m.id
WHERE u.login = 'sn01'
UNION ALL
SELECT 
    'ManagerWeek exists:' as check_item, CONCAT(m.login, ' week ', mw.week_nr), mw.assigned_by_admin
FROM manager_week mw
JOIN jhi_user m ON mw.manager_id = m.id
WHERE m.login = 'admin'
UNION ALL
SELECT 
    'UserWeek exists:' as check_item, CONCAT(u.login, ' week ', uw.week_nr), uw.start_balance
FROM user_week uw
JOIN jhi_user u ON uw.user_id = u.id
WHERE u.login = 'sn01';
