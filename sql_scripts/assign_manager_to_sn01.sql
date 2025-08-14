-- Assign sn01 user to an existing manager
-- This will fix the "User doesn't have assigned manager" error

-- First, let's see what managers exist
SELECT 'Available managers:' as info;
SELECT id, login, nickname FROM jhi_user WHERE id IN (
    SELECT DISTINCT manager_id FROM user_manager
);

-- Assign sn01 to the first available manager (usually admin or devmanager)
-- We'll use the admin user (ID 1) as the manager

INSERT INTO `user_manager` (
    `manager_id`, 
    `user_id`, 
    `weekly_start`, 
    `device_id`, 
    `ip`
) VALUES (
    1,  -- admin user as manager
    239,  -- sn01 user ID
    1000,  -- weekly start amount
    'default-device', 
    '127.0.0.1'
);

-- Verify the assignment
SELECT 'Manager assignment created:' as info;
SELECT 
    um.id,
    m.login as manager_login,
    u.login as user_login,
    um.weekly_start
FROM user_manager um
JOIN jhi_user m ON um.manager_id = m.id
JOIN jhi_user u ON um.user_id = u.id
WHERE u.login = 'sn01';
