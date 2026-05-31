#!/bin/bash
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" <<-EOSQL
  CREATE DATABASE users_db;
  CREATE DATABASE cv_db;
  CREATE DATABASE jobs_db;
  CREATE DATABASE matching_db;
  CREATE DATABASE notifications_db;
  CREATE DATABASE analytics_db;
  CREATE DATABASE chatbot_db;
  CREATE DATABASE keycloak_db;
EOSQL
