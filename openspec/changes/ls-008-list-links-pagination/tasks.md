# Tasks

## 1. Cursor and parameters (tests first)

- [ ] 1.1 Create branch `feat/LS-008-list-links-pagination` from `main` and verify with `git branch --show-current`
- [ ] 1.2 Write failing unit tests for cursor encode/decode (round trip, garbage, wrong part count, bad UUID) and `limit` parsing (0, 1, 100, 101, `abc`, missing); verify they fail
- [ ] 1.3 Implement cursor and parameter parsing; verify the unit tests pass

## 2. GET /links (tests first)

- [ ] 2.1 Write failing API tests for every `List envelope`, `Newest first with stable order`, `Cursor pagination` and `Pagination parameters validated` scenario (equal-timestamp rows inserted and the mid-paging delete done with SQL, since DELETE arrives in LS-011); verify they fail
- [ ] 2.2 Implement the keyset query with `limit + 1`, batch tag loading and the route; verify the API tests pass

## 3. Contract

- [ ] 3.1 Add `GET /links`, its parameters, `LinkPage` and `422` responses to `openapi.yaml`; verify the file still parses

## Workflow follow-up

- The human reviews and merges the branch, then archives the change.
