# Design

## Context

Greenfield: the repo contains only docs and OpenSpec. `CLAUDE.md` fixes the
stack (Kotlin, Ktor, Gradle Kotlin DSL, Java 25, Gradle 9 wrapper) and the
container tool (rootless Podman, `podman compose`). See proposal.md for why.

## Goals / Non-Goals

**Goals:**
- A project layout that later tickets extend without restructuring.
- `./gradlew test` and `podman compose up -d --build` both work on a clean checkout.

**Non-Goals:**
- Database access, migrations (LS-002), error handling (LS-003).

## Decisions

- **Layout:** `services/links-api/` with package `linkshelf.linksapi`. Sub-packages are added per concern later (`links`, `tags`, `errors`, `db`). One Gradle project, no multi-module build: a single service does not need it.
- **Ktor engine: Netty.** It is Ktor's default and best documented. CIO (Ktor's pure-Kotlin engine) would also work but has fewer examples.
- **Startup style:** `embeddedServer(Netty)` in `main`, with an `Application.module()` function that installs plugins and routes. Tests call the same `module()` through Ktor's `testApplication`, which runs the app in memory without opening a port.
- **Packaging:** Ktor's Gradle plugin builds a "fat jar" (one jar with all dependencies) with `buildFatJar`. The Containerfile is multi-stage: build with the Gradle wrapper on a JDK 25 image, run on `eclipse-temurin:25-jre`. A Containerfile is Podman's name for a Dockerfile; the syntax is the same.
- **Compose:** root `compose.yaml` with services `links-api` and `postgres` (`postgres:18`). Port mapping `127.0.0.1:8080:8080` for the API only. Both services have healthchecks; the API's uses `/health`. Postgres data lives in a named volume.
- **Configuration:** environment variables `PORT`, `DB_URL`, `DB_USER`, `DB_PASSWORD`, read in one `AppConfig` data class at startup. Compose loads them from `.env`.
- **JSON:** kotlinx.serialization via Ktor's ContentNegotiation plugin (Kotlin's own JSON library; no reflection, works well with data classes).

## Risks / Trade-offs

- [Rootless Podman differences from Docker, e.g. healthcheck support in `podman compose`] → Verify the compose scenarios manually and note any Podman-specific flags in the README.
- [Java 25 base image availability] → Pin the image tag in the Containerfile; fall back to a JDK image if the JRE tag is missing.
