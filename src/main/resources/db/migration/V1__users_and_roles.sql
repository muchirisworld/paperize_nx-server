-- ==============================
-- Stage 1: Users & Roles
-- ==============================

CREATE EXTENSION IF NOT EXISTS pgcrypto;   -- gen_random_uuid()
CREATE EXTENSION IF NOT EXISTS citext;     -- case-insensitive text

-- Email domain
DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'email_citext') THEN
    CREATE DOMAIN email_citext AS citext
      CHECK (
        VALUE ~* '^[A-Z0-9._%+\-]+@[A-Z0-9.\-]+\.[A-Z]{2,63}$'
      );
  END IF;
END$$;

-- Trigger to update updated_at
CREATE OR REPLACE FUNCTION trg_set_updated_at()
RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  NEW.updated_at := now();
  RETURN NEW;
END$$;

-- Trigger to normalize emails
CREATE OR REPLACE FUNCTION trg_normalize_email()
RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  NEW.email := lower(NEW.email);
  RETURN NEW;
END$$;

-- Trigger to validate password hash format
CREATE OR REPLACE FUNCTION trg_validate_password_hash()
RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  IF NEW.password_hash IS NULL OR length(NEW.password_hash) < 20 THEN
    RAISE EXCEPTION 'password_hash too short or null';
  END IF;
  IF NEW.password_hash !~ '^\$(2[aby])\$|^\$argon2' THEN
    RAISE EXCEPTION 'password_hash must be bcrypt or argon2 format';
  END IF;
  RETURN NEW;
END$$;

-- USERS table
CREATE TABLE IF NOT EXISTS users (
  id               uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  first_name       text NOT NULL CHECK (length(first_name) BETWEEN 1 AND 50),
  surname          text NOT NULL CHECK (length(surname) BETWEEN 1 AND 50),
  email            email_citext NOT NULL UNIQUE,
  password_hash    text NOT NULL,
  is_active        boolean NOT NULL DEFAULT true,
  must_change_pw   boolean NOT NULL DEFAULT false,
  created_at       timestamptz NOT NULL DEFAULT now(),
  updated_at       timestamptz NOT NULL DEFAULT now()
);

CREATE TRIGGER trg_users_updated_at
BEFORE UPDATE ON users
FOR EACH ROW EXECUTE FUNCTION trg_set_updated_at();

CREATE TRIGGER trg_users_normalize_email
BEFORE INSERT OR UPDATE ON users
FOR EACH ROW EXECUTE FUNCTION trg_normalize_email();

CREATE TRIGGER trg_users_validate_pw
BEFORE INSERT OR UPDATE OF password_hash ON users
FOR EACH ROW EXECUTE FUNCTION trg_validate_password_hash();

-- ROLES
CREATE TABLE IF NOT EXISTS roles (
  id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  name        text NOT NULL UNIQUE CHECK (length(name) BETWEEN 3 AND 50),
  description text,
  created_at  timestamptz NOT NULL DEFAULT now()
);

INSERT INTO roles (id, name, description)
SELECT gen_random_uuid(), 'ADMIN', 'Administrative role'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ADMIN');

INSERT INTO roles (id, name, description)
SELECT gen_random_uuid(), 'USER', 'Standard user role'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'USER');

-- USER_ROLES
CREATE TABLE IF NOT EXISTS user_roles (
  user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  role_id uuid NOT NULL REFERENCES roles(id) ON DELETE RESTRICT,
  granted_at timestamptz NOT NULL DEFAULT now(),
  granted_by uuid NULL REFERENCES users(id) ON DELETE SET NULL,
  PRIMARY KEY (user_id, role_id)
);
