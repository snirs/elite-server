-- Delete all failed login attempts for user sn01
-- This will clear the timeout restrictions by removing the failed attempt history

USE elite_poker_08;

-- Delete all failed login attempts for sn01
DELETE FROM login_attempt 
WHERE username = 'sn01' 
AND success = b'0';

-- Verify the deletion
SELECT 
    username, 
    date_time, 
    success, 
    timeout_valid,
    errors
FROM login_attempt 
WHERE username = 'sn01' 
ORDER BY date_time DESC;

-- Also verify that no records exist for sn01
SELECT COUNT(*) as remaining_attempts 
FROM login_attempt 
WHERE username = 'sn01';
