# Spec Delta

## ADDED Requirements

### Requirement: Schema migrations on startup
The service SHALL apply all pending database schema migrations automatically when it starts, before it accepts requests, and applying them again SHALL change nothing.

#### Scenario: Empty database is migrated
- **WHEN** the service starts against an empty database
- **THEN** all migrations are applied and the service starts serving requests

#### Scenario: Repeated startup is a no-op
- **WHEN** the service is restarted against an already migrated database
- **THEN** no migration is applied again, nothing fails, and existing data is unchanged

### Requirement: Seeded default user
After migrations, the database SHALL contain exactly one default user with a fixed, documented id, which R1 uses as the owner of every link.

#### Scenario: Default user exists once
- **WHEN** the service has started against an empty database
- **THEN** the users table contains exactly one row, whose id is the documented default user id

#### Scenario: Default user is not duplicated
- **WHEN** the service is restarted
- **THEN** the users table still contains exactly one default user

### Requirement: Health check covers the database
`GET /health` SHALL report the database state: `200` with `"database": "ok"` when a trivial query succeeds, and `503` with error code `database_unavailable` when it does not.

#### Scenario: Database reachable
- **WHEN** the database is reachable and `GET /health` is called
- **THEN** the response is `200` with `"status": "ok"` and `"database": "ok"`

#### Scenario: Database unreachable
- **WHEN** the database is stopped and `GET /health` is called
- **THEN** the response is `503` with body `{"error": {"code": "database_unavailable", "message": ...}}`
