# Tasks

## 1. DELETE /links/:id (tests first)

- [ ] 1.1 Create branch `feat/LS-011-delete-link` from `main` and verify with `git branch --show-current`
- [ ] 1.2 Write failing API tests for every `Delete a link` and `Deleted links are gone` scenario (check `link_tags` with SQL); verify they fail
- [ ] 1.3 Implement the owner-scoped delete and the `204` route as in design.md; verify the tests pass

## 2. Contract

- [ ] 2.1 Add `DELETE /links/{id}` with `204` and `404` to `openapi.yaml`; verify the file still parses

## Workflow follow-up

- The human reviews and merges the branch, then archives the change.
