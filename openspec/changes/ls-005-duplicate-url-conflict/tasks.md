# Tasks

## 1. Duplicate rule (tests first)

- [x] 1.1 Create branch `feat/LS-005-duplicate-url-conflict` from `main` and verify with `git branch --show-current`
- [x] 1.2 Write failing API tests for each `One link per URL per owner` scenario; verify they fail
- [x] 1.3 Change the insert to `ON CONFLICT DO NOTHING RETURNING` with the follow-up select and `409` as in design.md; verify the tests pass
- [x] 1.4 Write the concurrency test (two parallel saves released by a latch, repeated 20 times) and verify it passes every time

## 2. Contract

- [x] 2.1 Add the `409 duplicate_url` response with `details.existing_id` to `POST /links` in `openapi.yaml`; verify the file still parses

## Workflow follow-up

- The human reviews and merges the branch, then archives the change.
