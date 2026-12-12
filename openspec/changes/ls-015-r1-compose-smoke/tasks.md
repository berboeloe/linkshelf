# Tasks

## 1. Smoke script

- [ ] 1.1 Create branch `feat/LS-015-r1-compose-smoke` from `main` and verify with `git branch --show-current`
- [ ] 1.2 Write `scripts/smoke-r1.sh` with the steps, step output and cleanup `trap` from design.md; verify it exits `0` on a clean checkout with `.env` copied from `.env.example`
- [ ] 1.3 Verify the failure path: run with the API service broken (e.g. wrong `DB_PASSWORD` in a temporary `.env`) and check it exits non-zero, names the failed step and leaves no containers running (`podman ps`)
- [ ] 1.4 Verify the fresh-database path: run with no existing volume and check the owner step passes

## 2. Documentation

- [ ] 2.1 Add a README section on running the smoke script, its prerequisites (`podman`, `curl`, `jq`) and the volume warning; verify the documented command runs as written

## Workflow follow-up

- The human reviews and merges the branch, then archives the change.
