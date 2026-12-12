# Tasks

## 1. PATCH /links/:id (tests first)

- [ ] 1.1 Create branch `feat/LS-010-patch-link` from `main` and verify with `git branch --show-current`
- [ ] 1.2 Write failing API tests for every `Update title and note`, `Update timestamp` and `URL and other fields are not editable` scenario; verify they fail
- [ ] 1.3 Implement `JsonObject` body parsing into `FieldUpdate` values as in design.md; verify the validation tests pass
- [ ] 1.4 Implement the repository update with `updated_at` and the route; verify all PATCH tests pass

## 2. Contract

- [ ] 2.1 Add `PATCH /links/{id}` and `UpdateLinkRequest` to `openapi.yaml`; verify the file still parses

## Workflow follow-up

- The human reviews and merges the branch, then archives the change.
