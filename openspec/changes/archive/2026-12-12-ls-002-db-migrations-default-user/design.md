# Design

## Context

LS-001 provides the Ktor app, `AppConfig` and compose with `postgres:18`.
`CLAUDE.md` requires rootless Podman, so Testcontainers (a library that starts
throwaway containers from tests) must talk to Podman's Docker-compatible socket.

## Goals / Non-Goals

**Goals:**
- The schema every later ticket needs, in one place.
- A reusable test base so every database test uses a real Postgres.

**Non-Goals:**
- Link endpoints (LS-004 onward). Central error handling (LS-003).

## Decisions

- **Migrations: Flyway**, run from `Application.module()` before routes are installed. Files `V1__users.sql`, `V2__links.sql`, `V3__link_tags.sql`, `V4__seed_default_user.sql`. Flyway records applied versions in its own table, which makes restarts a no-op. Alternative: Liquibase (XML/YAML changelogs) is heavier for plain SQL.
- **Database access: plain JDBC with a HikariCP connection pool.** The SQL stays visible (useful for learning and for keyset pagination and `ON CONFLICT` later). Alternative: Exposed (JetBrains' Kotlin SQL library) hides the SQL; can be revisited later.
- **Schema:**
  - `users(id uuid primary key, created_at timestamptz not null default now())`.
  - `links(id uuid primary key default uuidv7(), owner_id uuid not null references users, url text not null, title text, note text, created_at timestamptz not null, updated_at timestamptz not null, unique (owner_id, url))`. `uuidv7()` is built into Postgres 18; v7 UUIDs start with a timestamp, so they sort roughly by creation time.
  - Index `links(owner_id, created_at desc, id desc)` for listing (LS-008).
  - `link_tags(link_id uuid references links on delete cascade, tag text not null, primary key (link_id, tag))` plus an index on `tag`.
  - Timestamps are written with millisecond precision (`date_trunc('milliseconds', now())`) so stored values equal what the API returns.
- **Default user id:** a fixed UUID constant `00000000-0000-7000-8000-000000000001`, defined once in code (`DefaultUser.ID`) and in the seed migration.
- **Health check:** run `SELECT 1` with a short timeout (2 s). On failure respond `503` with the error body. If LS-003 has landed, use its error helper; otherwise define the `ErrorResponse` data class here and LS-003 reuses it.
- **Testcontainers on Podman:** one shared Postgres container per test run (singleton pattern), with migrations applied once. Document `systemctl --user enable --now podman.socket`, `DOCKER_HOST=unix://$XDG_RUNTIME_DIR/podman/podman.sock` and `TESTCONTAINERS_RYUK_DISABLED=true` (Ryuk is Testcontainers' cleanup container, which often fails under rootless Podman).

## Risks / Trade-offs

- [Testcontainers cannot reach the Podman socket] → First task proves it with a trivial container test before anything else.
- [Startup fails if Postgres starts slower than the API] → Compose `depends_on` with `condition: service_healthy`; Flyway retries connecting a few times.
- [Shared test database leaks state between tests] → Each test truncates `links` (cascades to `link_tags`) in a `@BeforeEach`.
