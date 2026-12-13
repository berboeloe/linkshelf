# Tasks

## 1. URL rules (tests first)

- [x] 1.1 Create branch `feat/LS-004-create-link` from `main` and verify with `git branch --show-current`
- [x] 1.2 Write failing unit tests for the URL validator/normalizer covering every `URL validation` and `URL normalization` scenario (including 2048 vs 2049 characters and unescaped spaces); verify they fail
- [x] 1.3 Implement the validator/normalizer with `java.net.URI` as in design.md; verify the unit tests pass

## 2. POST /links (tests first)

- [x] 2.1 Write failing API tests against Testcontainers Postgres for `Save a link`, `Timestamp format`, `Owner assigned and hidden` (assert `owner_id` with SQL) and `Title and note limits`; verify they fail
- [x] 2.2 Implement request/response models, `LinkService`, `LinkRepository.insert` and the route; verify the API tests pass
- [x] 2.3 Add an API test that an unknown field in the body returns `422` (relies on LS-003); verify it passes

## 3. Contract

- [x] 3.1 Add `POST /links`, `CreateLinkRequest` and `Link` to `openapi.yaml`; verify the file still parses in the OpenAPI parse test

## Workflow follow-up

- The human reviews and merges the branch, then archives the change.
