# Tasks

## 1. Project skeleton

- [x] 1.1 Create branch `feat/LS-001-links-api-scaffold` from `main` and verify with `git branch --show-current`
- [x] 1.2 Create `services/links-api/` with Gradle 9 wrapper, `settings.gradle.kts` and `build.gradle.kts` (Kotlin JVM, Java 25 toolchain, Ktor server Netty, ContentNegotiation, kotlinx.serialization, JUnit 5, Ktor test host); verify `./gradlew build` succeeds
- [x] 1.3 Add `AppConfig` that reads `PORT`, `DB_URL`, `DB_USER`, `DB_PASSWORD` from the environment with local defaults; verify with a unit test

## 2. Health check (tests first)

- [x] 2.1 Write a failing `testApplication` test: `GET /health` returns `200` with `{"status":"ok"}`; verify it fails
- [x] 2.2 Implement `Application.module()` with ContentNegotiation and the `/health` route; verify the test passes with `./gradlew test`

## 3. Container and compose

- [x] 3.1 Add a multi-stage `services/links-api/Containerfile` (build fat jar, run on JRE 25); verify `podman build` succeeds
- [x] 3.2 Add root `compose.yaml` with `links-api` (port `127.0.0.1:8080:8080`, healthcheck on `/health`) and `postgres:18` (no published port, named volume, healthcheck); verify `podman compose up -d --build` and `curl 127.0.0.1:8080/health` returns 200
- [x] 3.3 Verify Postgres is not published: `podman port` on the Postgres container prints nothing
- [x] 3.4 Add `.env.example`, add `.env` to `.gitignore`; verify `git check-ignore .env` reports it and the stack starts from a copied `.env`
- [x] 3.5 Document build, test, run and stop commands in `README.md`; verify each documented command runs as written

## Workflow follow-up

- The human reviews and merges the branch, then archives the change.
