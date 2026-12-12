# Proposal

## Why

LinkShelf has no code yet. Every links-api ticket (LS-002 to LS-015) needs a
buildable Kotlin/Ktor service, a test setup and a way to run it locally with
Postgres. This ticket creates that skeleton so later tickets only add behaviour.
See `docs/prd.md` sections 4.9 and 5 (AC13).

## What Changes

- New Gradle (Kotlin DSL) project at `services/links-api/` with a Ktor server.
- `GET /health` returns `200` when the app is running (no database check yet; LS-002 adds it).
- Containerfile for the API and a root `compose.yaml` with the API and Postgres.
- The API port is published on `127.0.0.1` only; Postgres is not published to the host.
- Configuration comes from environment variables; `.env.example` is committed, `.env` is git-ignored.
- README section on running and testing locally with rootless Podman.

## Capabilities

### New Capabilities
- `service-operations`: how the links-api service runs and is operated: health check, network exposure, configuration, startup behaviour and request tracing.

### Modified Capabilities
<!-- none -->

## Impact

- New code: `services/links-api/` (Gradle wrapper, build script, Ktor application, tests).
- New files at the repo root: `compose.yaml`, `.env.example`, `.gitignore` entry for `.env`, README section.
- No existing behaviour changes.
