-- Fix admin user's created_date to prevent NullPointerException
-- The system needs this date to calculate when the manager was created

UPDATE `jhi_user` 
SET `created_date` = '2001-01-01 00:00:00'
WHERE `login` = 'admin';

-- Verify the fix
SELECT 'Admin created_date fixed:' as info;
SELECT id, login, created_date FROM jhi_user WHERE login = 'admin';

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
WHERE m.login = 'admin'
UNION ALL
SELECT 
    'Admin created_date:' as check_item, CONCAT(m.login, ' created'), m.created_date
FROM jhi_user m
WHERE m.login = 'admin';
