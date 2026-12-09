#!/usr/bin/env bash
set -Eeuo pipefail

psql \
  --username "$POSTGRES_USER" \
  --dbname "$POSTGRES_DB" \
  --set=ON_ERROR_STOP=1 \
  --set=identity_db_name="$IDENTITY_DB_NAME" \
  --set=identity_db_user="$IDENTITY_DB_USER" \
  --set=identity_db_password="$IDENTITY_DB_PASSWORD" <<'SQL'
CREATE ROLE :"identity_db_user"
    LOGIN
    NOSUPERUSER
    NOCREATEDB
    NOCREATEROLE
    NOREPLICATION
    PASSWORD :'identity_db_password';

CREATE DATABASE :"identity_db_name"
    OWNER :"identity_db_user";

REVOKE CONNECT ON DATABASE postgres FROM PUBLIC;
REVOKE CONNECT, TEMPORARY ON DATABASE template1 FROM PUBLIC;
REVOKE CONNECT, TEMPORARY ON DATABASE :"identity_db_name" FROM PUBLIC;
GRANT CONNECT, TEMPORARY ON DATABASE :"identity_db_name" TO :"identity_db_user";
SQL
