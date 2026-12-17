-- Run only in the existing jarvis-postgres container as its administrator.
-- The operator supplies the password interactively through psql; never put it here.
\set ON_ERROR_STOP on
SELECT 'CREATE ROLE loottrack LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE'
WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'loottrack')
\gexec
\password loottrack
SELECT 'CREATE DATABASE loottrack OWNER loottrack'
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'loottrack')
\gexec
REVOKE ALL ON DATABASE loottrack FROM PUBLIC;
GRANT CONNECT ON DATABASE loottrack TO loottrack;
\connect loottrack
REVOKE CREATE ON SCHEMA public FROM PUBLIC;
GRANT USAGE, CREATE ON SCHEMA public TO loottrack;
