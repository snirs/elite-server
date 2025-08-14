-- Set a specific device ID for user sn01
-- This should resolve the device tracking restriction

USE elite_poker_08;

-- Set a specific device ID instead of NULL
UPDATE user_activity 
SET current_device_id = 'test-device-123' 
WHERE user_id = (SELECT id FROM jhi_user WHERE login = 'sn01');

-- Verify the change
SELECT 
    u.login,
    ua.current_device_id,
    ua.last_activity_server_date_time
FROM jhi_user u
LEFT JOIN user_activity ua ON u.id = ua.user_id
WHERE u.login = 'sn01';
