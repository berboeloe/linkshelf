# Tasks

## 1. Tag rules (tests first)

- [x] 1.1 Create branch `feat/LS-006-tags-on-create` from `main` and verify with `git branch --show-current`
- [x] 1.2 Write failing unit tests for `Tag.parse` covering every `Tag normalization` and `Tag format` scenario (50 vs 51 chars, `café`, empty, space); verify they fail
- [x] 1.3 Implement the `Tag` value class; verify the unit tests pass

## 2. Tags on save (tests first)

- [x] 2.1 Write failing API tests for `Tags on save`, `Tag limit` and `Sorted tags in responses`, including that no link row exists after a rejected request; verify they fail
- [x] 2.2 Extend `CreateLinkRequest`, `LinkService` and the repository to save tags in the same transaction and load them sorted with `COLLATE "C"`; verify the API tests pass

## 3. Contract

- [x] 3.1 Add `tags` to `CreateLinkRequest` in `openapi.yaml` (item pattern; no `maxItems`, because duplicates are merged and the limit is 20 distinct tags); verify the file still parses

## Workflow follow-up

- The human reviews and merges the branch, then archives the change.
