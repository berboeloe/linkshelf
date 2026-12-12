# Tasks

## 1. Serve the contract (tests first)

- [ ] 1.1 Create branch `feat/LS-014-openapi-contract` from `main` and verify with `git branch --show-current`
- [ ] 1.2 Write failing tests: `GET /openapi.yaml` returns `200` with a parseable document listing all nine paths/methods; verify they fail
- [ ] 1.3 Add the route serving the resource and complete missing parts of `openapi.yaml`; verify the tests pass

## 2. Contract tests

- [ ] 2.1 Add swagger-request-validator and a helper that validates a Ktor test exchange; verify with one passing test for `GET /health`
- [ ] 2.2 Add table-driven contract tests for every documented endpoint and status; verify they pass, fixing the spec or code where they disagree
- [ ] 2.3 Add the coverage check (documented vs exercised path/method/status) and the drift test (renamed field must fail validation); verify both pass

## Workflow follow-up

- The human reviews and merges the branch, then archives the change.
