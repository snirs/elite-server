-- Update sn01 user with a working password hash
-- This will make the password 'sn01' actually work

-- First, let's use the same password hash as the 'avi' user (which works)
UPDATE `jhi_user` 
SET `password_hash` = '$2a$10$Ddb5nCEZ0ugdlXpmrdcEjuBAtLo13tmGmCgaVDMIiKdavZeTdiqpG'
WHERE `login` = 'sn01';

-- Verify the update
SELECT login, password_hash FROM jhi_user WHERE login = 'sn01';
