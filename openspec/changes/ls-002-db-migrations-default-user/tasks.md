# Tasks

## 1. Test infrastructure

- [x] 1.1 Create branch `feat/LS-002-db-migrations-default-user` from `main` and verify with `git branch --show-current`
- [x] 1.2 Add Testcontainers (Postgres module, JUnit 5) and a shared-container test base; verify a trivial `SELECT 1` test passes under rootless Podman
- [x] 1.3 Document the Podman socket settings in `README.md` and `.env.example`; verify by running `./gradlew test` in a fresh shell following the README

## 2. Migrations and default user (tests first)

- [ ] 2.1 Write failing tests: starting against an empty database applies all migrations and leaves exactly one user with id `DefaultUser.ID`; a second migration run applies nothing and keeps one user; verify they fail
- [ ] 2.2 Add Flyway, HikariCP and the PostgreSQL driver; write `V1`..`V4` migrations as in design.md and run Flyway in `Application.module()`; verify the tests pass
- [ ] 2.3 Add a test that the `links` unique constraint on `(owner_id, url)` and the `link_tags` cascade exist (insert directly with SQL); verify it passes

## 3. Health check with database (tests first)

- [ ] 3.1 Write failing tests: `/health` returns `200` with `"database":"ok"` when the database is up, and `503` with code `database_unavailable` when the container is stopped; verify they fail
- [ ] 3.2 Implement the `SELECT 1` check with a 2 s timeout and the `503` body; verify the tests pass

## 4. Integration

- [ ] 4.1 Make the API wait for Postgres in `compose.yaml` (`depends_on` healthy); verify `podman compose down -v && podman compose up -d --build` starts cleanly and `/health` returns `"database":"ok"`

## Workflow follow-up

- The human reviews and merges the branch, then archives the change.
