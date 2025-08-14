-- Delete ALL login attempts for user sn01
-- This will completely clear the login history and timeout restrictions

USE elite_poker_08;

-- Delete ALL login attempts for sn01 (both successful and failed)
DELETE FROM login_attempt 
WHERE username = 'sn01';

-- Verify the deletion
SELECT COUNT(*) as remaining_attempts 
FROM login_attempt 
WHERE username = 'sn01';

-- Also verify that no records exist for sn01 in user_activity
SELECT COUNT(*) as remaining_user_activity 
FROM user_activity ua
JOIN jhi_user u ON ua.user_id = u.id
WHERE u.login = 'sn01';
