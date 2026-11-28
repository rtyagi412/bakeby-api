---
description: Recreate the local Postgres from scratch and re-run all Flyway migrations and seed data
allowed-tools: Bash(docker compose:*), Bash(./mvnw:*), Bash(mvn:*)
---

Reset my local database. This deletes all local data in the docker volume, so confirm with me first
unless I passed `yes` as an argument ($ARGUMENTS).

1. `docker compose down -v`
2. `docker compose up -d` and wait until Postgres is healthy (`docker compose ps`).
3. Apply migrations by starting the app briefly or with `./mvnw -q flyway:migrate` if the plugin is configured.
4. Report the applied migration versions (`SELECT version, description FROM flyway_schema_history ORDER BY installed_rank`)
   and row counts for the main catalog tables.
