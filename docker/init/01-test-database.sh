#!/bin/bash
# Creates the test database and its own user, with the names and passwords from .env.
# Runs once, on the first start of an empty volume. To run it again: docker compose down -v, then up.
set -e
mariadb -uroot -p"${MARIADB_ROOT_PASSWORD}" <<-EOSQL
    CREATE DATABASE IF NOT EXISTS ${DB_TEST_NAME};
    CREATE USER IF NOT EXISTS '${DB_TEST_USER}'@'%' IDENTIFIED BY '${DB_TEST_PASSWORD}';
    GRANT ALL PRIVILEGES ON ${DB_TEST_NAME}.* TO '${DB_TEST_USER}'@'%';
    FLUSH PRIVILEGES;
EOSQL
