-- 1. VIEW: get users with roles
CREATE OR REPLACE VIEW users_with_roles AS
SELECT
    u.*,
    r.roles
FROM users u
LEFT JOIN (
    SELECT
        ur.user_id,
        array_agg(r.name) AS roles
    FROM user_roles ur
    JOIN roles r ON ur.role_id = r.id
    GROUP BY ur.user_id
) r ON r.user_id = u.id;

-- Function to automatically assign the 'USER' role to a new user -- It checks if any role has already been assigned in the same transaction -- to prevent duplicates if an admin grants a role manually.
CREATE OR REPLACE FUNCTION trg_add_default_user_role()
RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
v_role_id uuid;
BEGIN
-- Find the UUID for the 'USER' role
SELECT id INTO v_role_id FROM roles WHERE name = 'USER';

-- Only add the default role if the user doesn't already have one.
-- This handles the case where an admin is creating a user and assigning a role in the same transaction.
IF NOT EXISTS (SELECT 1 FROM user_roles WHERE user_id = NEW.id) THEN
    INSERT INTO user_roles (user_id, role_id)
    VALUES (NEW.id, v_role_id);
END IF;

RETURN NEW;
END$$;

-- Trigger to run the function after a new user is inserted into the 'users' table.
CREATE TRIGGER trg_add_default_user_role
AFTER INSERT ON users
FOR EACH ROW EXECUTE FUNCTION trg_add_default_user_role();