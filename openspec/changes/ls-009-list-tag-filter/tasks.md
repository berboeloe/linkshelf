# Tasks

## 1. Tag filter (tests first)

- [ ] 1.1 Create branch `feat/LS-009-list-tag-filter` from `main` and verify with `git branch --show-current`
- [ ] 1.2 Write failing API tests for every `Filter by tag` and `Filtered pagination` scenario; verify they fail
- [ ] 1.3 Add the `EXISTS` condition and the `tag` parameter parsing as in design.md; verify the tests pass and the LS-008 tests still pass

## 2. Contract

- [ ] 2.1 Add the `tag` query parameter to `GET /links` in `openapi.yaml`; verify the file still parses

## Workflow follow-up

- The human reviews and merges the branch, then archives the change.
