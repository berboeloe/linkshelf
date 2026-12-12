# Tasks

## 1. POST /links/:id/tags (tests first)

- [ ] 1.1 Create branch `feat/LS-012-add-tag` from `main` and verify with `git branch --show-current`
- [ ] 1.2 Write failing API tests for every `Add a tag to a link`, `Adding is idempotent`, `Tag limit on add` and `Tag change updates the timestamp` scenario; verify they fail
- [ ] 1.3 Implement `AddTagRequest`, the locked transaction and the route as in design.md; verify the tests pass

## 2. Contract

- [ ] 2.1 Add `POST /links/{id}/tags` and `AddTagRequest` to `openapi.yaml`; verify the file still parses

## Workflow follow-up

- The human reviews and merges the branch, then archives the change.
