-- Clear device tracking for user sn01
-- This will allow sn01 to login from any device

USE elite_poker_08;

-- Option 1: Clear the current_device_id (recommended)
UPDATE user_activity 
SET current_device_id = NULL 
WHERE user_id = (SELECT id FROM jhi_user WHERE login = 'sn01');

-- Option 2: If no user_activity record exists, create one with no device restrictions
INSERT IGNORE INTO user_activity (user_id, current_device_id, login_client_date_time, login_server_date_time, last_activity_client_date_time, last_activity_server_date_time, xor_decrypt_error_count)
SELECT 
    u.id,
    NULL,  -- No device restriction
    NOW(),
    NOW(),
    NOW(),
    NOW(),
    0
FROM jhi_user u 
WHERE u.login = 'sn01' 
AND NOT EXISTS (SELECT 1 FROM user_activity ua WHERE ua.user_id = u.id);

-- Verify the change
SELECT 
    u.login,
    ua.current_device_id,
    ua.last_activity_server_date_time
FROM jhi_user u
LEFT JOIN user_activity ua ON u.id = ua.user_id
WHERE u.login = 'sn01';
