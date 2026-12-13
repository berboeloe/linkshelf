# service-operations Specification

## Purpose

Defines how the links-api service is run and operated: its health check, which network interfaces it is reachable on, how it is configured, what it does on startup and how requests are traced.

## Requirements

### Requirement: Liveness health check
The service SHALL expose `GET /health`, which returns `200` with a JSON body while the application is running.

#### Scenario: Health check answers when the app is up
- **WHEN** a client calls `GET /health` on a running service
- **THEN** the response status is `200` and the body is JSON with `"status": "ok"`

### Requirement: Local-only network exposure
When started with the repository's compose file, the API SHALL be reachable only on the host's loopback interface (`127.0.0.1`), and the database SHALL NOT be published to the host at all.

#### Scenario: API reachable on loopback
- **WHEN** the stack is started with `podman compose up -d --build` from the repo root
- **THEN** `GET http://127.0.0.1:8080/health` returns `200`

#### Scenario: Database not published
- **WHEN** the stack is running
- **THEN** no host port is mapped to the Postgres container

### Requirement: Configuration from environment
The service SHALL read its settings (port and database connection) from environment variables, and the repository SHALL provide a committed `.env.example` listing every variable, while `.env` is git-ignored.

#### Scenario: Example configuration starts the stack
- **WHEN** `.env.example` is copied to `.env` without changes and the stack is started
- **THEN** the API starts and `/health` returns `200`

#### Scenario: Real configuration is not committed
- **WHEN** `git check-ignore .env` is run in the repo root
- **THEN** it reports `.env` as ignored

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

### Requirement: Request ID
Every response SHALL carry an `X-Request-Id` header: the value sent by the client when present and valid, otherwise a newly generated id.

#### Scenario: Client-supplied request id is echoed
- **WHEN** a client sends `X-Request-Id: abc-123`
- **THEN** the response carries `X-Request-Id: abc-123`

#### Scenario: Request id is generated
- **WHEN** a client sends no `X-Request-Id`
- **THEN** the response carries a non-empty `X-Request-Id`

### Requirement: Request logging
The service SHALL write one structured log line per request containing at least the method, path, status, duration and request id.

#### Scenario: Request is logged
- **WHEN** a client calls `GET /health` with `X-Request-Id: abc-123`
- **THEN** exactly one request log line is written that contains `GET`, `/health`, `200` and `abc-123`
