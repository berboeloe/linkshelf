# Proposal

## Why

Every link endpoint needs a database schema, and every link needs an owner.
The PRD (sections 2, 4.1, 4.9) requires the schema to be applied automatically
on startup, a seeded default user for the unauthenticated R1, a health check
that covers the database, and tests that run against a real Postgres.

## What Changes

- Flyway migrations, applied on startup, create the `users`, `links` and `link_tags` tables.
- A migration seeds exactly one default user with a fixed UUID.
- `GET /health` also checks the database and returns `503 database_unavailable` when it is unreachable.
- A Testcontainers-based test base that works with rootless Podman, documented in the README and `.env.example`.

## Capabilities

### New Capabilities
<!-- none -->

### Modified Capabilities
<!-- service-operations is introduced by LS-001 (not yet archived); this change ADDs requirements to it -->
- `service-operations`: adds startup migrations, the default user and the database part of the health check.

## Impact

- `services/links-api/`: new dependencies (PostgreSQL JDBC driver, HikariCP, Flyway, Testcontainers), `src/main/resources/db/migration/`, a database module, test base class.
- The health check response gains a `database` field and a `503` case.
- README and `.env.example`: Podman socket settings for Testcontainers.
