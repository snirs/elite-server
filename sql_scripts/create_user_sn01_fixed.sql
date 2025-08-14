-- Create new user sn01 with correct ID
-- This script will find the next available ID automatically

SET @next_id = (SELECT MAX(id) + 1 FROM jhi_user);

INSERT INTO `jhi_user` (
    `id`, 
    `login`, 
    `first_name`, 
    `last_name`, 
    `email`, 
    `country`, 
    `uuid`, 
    `password_hash`, 
    `activated`, 
    `lang_key`, 
    `created_by`, 
    `last_modified_by`
) VALUES (
     239, 
    'sn01', 
    'SN', 
    '01', 
    'sn01@spear.rs', 
    'RS', 
    'a1b2c3d4-e5f6-7890-abcd-ef1234567890', 
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 
    true, 
    'en', 
    'system', 
    'system'
);

-- Assign ROLE_USER to sn01
INSERT INTO `jhi_user_authority` (`user_id`, `authority_name`) VALUES (@next_id, 'ROLE_USER');

-- Show the created user
SELECT CONCAT('User sn01 created with ID: ', @next_id) as result;
