# Proposal

## Why

The PRD's operational criterion (AC13) requires that the whole R1 stack starts
with one command on a clean checkout and works end to end through the
published port. Automated tests use Testcontainers and an in-memory server, so
they do not prove the compose setup, the Containerfile or the port binding.

## What Changes

- A smoke script `scripts/smoke-r1.sh` that starts the stack with `podman compose up -d --build`, waits for `/health`, saves, gets and deletes a link through `127.0.0.1:8080`, and stops the stack.
- The script exits `0` only if every step succeeds; it cleans up even on failure.
- README section describing how to run it (manual; CI is a non-goal).

## Capabilities

### New Capabilities
<!-- none -->

### Modified Capabilities
<!-- service-operations is introduced by LS-001 (not yet archived); this change ADDs requirements to it -->
- `service-operations`: adds the end-to-end smoke check of the local stack.

## Impact

- New `scripts/smoke-r1.sh`, README section. No application code changes expected; fixes found by the script go into this ticket.
