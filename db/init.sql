-- Run once, as the postgres superuser, before the first backend start.
-- Change the password here only in your local session; never commit a real one.
-- Tables are created by Flyway (backend/src/main/resources/db/migration).
CREATE USER securebranch WITH PASSWORD 'change-this-password';
CREATE DATABASE securebranch OWNER securebranch;
