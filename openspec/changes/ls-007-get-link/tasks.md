# Tasks

## 1. GET /links/:id (tests first)

- [ ] 1.1 Create branch `feat/LS-007-get-link` from `main` and verify with `git branch --show-current`
- [ ] 1.2 Write failing API tests for every `Get a link` and `Unknown links are not found` scenario, inserting the other user's link with SQL; verify they fail
- [ ] 1.3 Implement `findOwned` and the route as in design.md; verify the tests pass

## 2. Contract

- [ ] 2.1 Add `GET /links/{id}` with `200` and `404` to `openapi.yaml`; verify the file still parses

## Workflow follow-up

- The human reviews and merges the branch, then archives the change.
