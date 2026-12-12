# Tasks

## 1. DELETE /links/:id/tags/:tag (tests first)

- [ ] 1.1 Create branch `feat/LS-013-remove-tag` from `main` and verify with `git branch --show-current`
- [ ] 1.2 Write failing API tests for every `Remove a tag from a link` and `Remove errors` scenario, plus the `%2F` case; verify they fail
- [ ] 1.3 Implement path parsing, the locked transaction and the route as in design.md; verify the tests pass

## 2. Deleted links

- [ ] 2.1 Write the `Tag operations on deleted links` test (add and remove after delete); verify it passes

## 3. Contract

- [ ] 3.1 Add `DELETE /links/{id}/tags/{tag}` to `openapi.yaml`; verify the file still parses

## Workflow follow-up

- The human reviews and merges the branch, then archives the change.
