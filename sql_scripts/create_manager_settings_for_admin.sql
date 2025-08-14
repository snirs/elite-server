-- Create ManagerSettings for admin user
-- This is the final missing piece needed for login to work

INSERT INTO `manager_settings` (
    `manager_id`, 
    `start_time`, 
    `end_time`, 
    `percent_from_actions`, 
    `weekly_assigned_by_admin`
) VALUES (
    1,  -- admin user ID
    '2001-01-01 00:00:00',  -- start time (same as devmanager)
    NULL,  -- end time (no end date)
    1,  -- percent from actions (same as devmanager)
    100000  -- weekly assigned by admin (same as devmanager)
);

-- Verify the ManagerSettings was created
SELECT 'ManagerSettings created for admin:' as info;
SELECT 
    ms.id,
    u.login as manager_login,
    ms.start_time,
    ms.percent_from_actions,
    ms.weekly_assigned_by_admin
FROM manager_settings ms
JOIN jhi_user u ON ms.manager_id = u.id
WHERE u.login = 'admin';

-- Now let's verify ALL the required records exist
SELECT 'Complete verification:' as info;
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
WHERE u.login = 'sn01'
UNION ALL
SELECT 
    'ManagerSettings exists:' as check_item, CONCAT(m.login, ' settings'), ms.weekly_assigned_by_admin
FROM manager_settings ms
JOIN jhi_user m ON ms.manager_id = m.id
WHERE m.login = 'admin';
