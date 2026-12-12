# Design

## Context

All R1 endpoints exist (LS-004 to LS-013) and the contract is verified
(LS-014). Compose and the Containerfile come from LS-001/LS-002.

## Goals / Non-Goals

**Goals:**
- One command that proves the definition of done for the operational criterion.

**Non-Goals:**
- Running in CI, load testing.

## Decisions

- **Bash script with `curl` and `jq`,** `set -euo pipefail`, and a `trap` (a bash hook that runs on exit) calling `podman compose down -v` so the stack is always stopped and the volume removed, which also guarantees a fresh database next run.
- **Steps:** `podman compose up -d --build` → poll `/health` up to 60 s → `POST /links` (expect `201`, keep `id`) → `GET /links/{id}` (expect `200`, same URL) → check owner with `podman compose exec postgres psql ... -c "select owner_id ..."` equals the default user id → `DELETE` (expect `204`) → `GET` (expect `404`).
- **Output:** one line per step (`OK`/`FAIL <step>`), so failures point at the step.
- **Isolation:** uses a unique test URL with a timestamp, so it never collides with data.

## Risks / Trade-offs

- [`podman compose` may delegate to `docker-compose` or `podman-compose` depending on the machine] → README states which provider was tested; script only uses common subcommands (`up`, `exec`, `down`).
- [`down -v` deletes local data] → Script prints a warning and requires `--yes` or an interactive confirmation when a volume already exists.
