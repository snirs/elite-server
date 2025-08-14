-- Clear login timeout restrictions for user sn01
-- This will allow sn01 to login immediately without waiting

USE elite_poker_08;

-- Clear timeout restrictions by setting timeout_valid to true for recent failed attempts
UPDATE login_attempt 
SET timeout_valid = b'1' 
WHERE username = 'sn01' 
AND timeout_valid = b'0' 
AND date_time > DATE_SUB(NOW(), INTERVAL 24 HOUR);

-- Also clear any other validation flags that might be blocking login
UPDATE login_attempt 
SET another_device_valid = b'1',
    app_signature_valid = b'1'
WHERE username = 'sn01' 
AND date_time > DATE_SUB(NOW(), INTERVAL 24 HOUR);

-- Verify the changes
SELECT 
    username, 
    date_time, 
    success, 
    timeout_valid, 
    password_valid,
    another_device_valid,
    app_signature_valid,
    errors
FROM login_attempt 
WHERE username = 'sn01' 
ORDER BY date_time DESC 
LIMIT 3;
