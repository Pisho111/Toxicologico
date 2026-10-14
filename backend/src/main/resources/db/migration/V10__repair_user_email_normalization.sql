UPDATE app_users
SET email_normalized = LOWER(TRIM(email))
WHERE email_normalized IS NULL
   OR email_normalized <> LOWER(TRIM(email));
