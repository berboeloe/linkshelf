# LinkShelf

Read-later app: save a link, an AI worker summarizes and tags it, a weekly email digest.
Learning project: explain JVM/Kotlin, container and AWS terms simply when you use them.

## Layout (monorepo, one folder per service)
- `services/links-api/` Kotlin + Ktor REST API, Postgres, Gradle (Kotlin DSL)
- `services/summarizer/` Go worker (later)
- `services/digest/` Go scheduled job (later)
- `web/` React + Vite + TypeScript (later)
- `docs/prd.md` product requirements; `docs/tickets.md` ticket index
- `openspec/` specs (`specs/`) and one change per ticket (`changes/ls-NNN-<slug>/`)

## Environment
- WSL2 Ubuntu, rootless Podman (`podman`, `podman compose`); never Docker Desktop.
- Java 25, Gradle 9 (use the `./gradlew` wrapper), Go 1.27, Node 26.
- Git repo uses SHA-256 object format.

## Commands
- links-api tests: `cd services/links-api && ./gradlew test`
- Run locally: `podman compose up -d --build` from the repo root; stop with `podman compose down`

## Rules
1. No code change without a ticket ID (LS-NNN) that has an OpenSpec change folder. If asked to change code without one, stop and suggest `/prd_review` or `/openspec-propose`.
2. Branch per ticket: `feat/LS-NNN-<slug>`. Commit messages: `feat(LS-NNN): <summary>`. Never commit to `main` directly.
3. Tests first: write a failing test for each WHEN/THEN scenario before the implementation.
4. Keep `tasks.md` checkboxes in the change folder up to date as you go.
5. No secrets in the repo. Local config goes in `.env` (git-ignored); commit a `.env.example`.
6. Never push to `main` or force-push. Only archive changes that are already merged to main (the `/dev_start` housekeeping step).
