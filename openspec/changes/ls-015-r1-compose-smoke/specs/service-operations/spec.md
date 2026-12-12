# Spec Delta

## ADDED Requirements

### Requirement: End-to-end smoke check
The repository SHALL provide a smoke script that starts the stack with `podman compose`, exercises save, get and delete through the published port, stops the stack, and exits `0` only when every step succeeds.

#### Scenario: Clean checkout passes
- **WHEN** the script runs on a clean checkout with `.env` copied from `.env.example`
- **THEN** it exits `0` and the stack is stopped afterwards

#### Scenario: Fresh database
- **WHEN** the script runs with no existing database volume
- **THEN** migrations are applied automatically and the saved link is owned by the default user

#### Scenario: Failure is reported
- **WHEN** any step fails (for example `/health` never becomes healthy)
- **THEN** the script exits non-zero, prints which step failed, and still stops the stack
