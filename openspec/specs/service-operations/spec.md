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
