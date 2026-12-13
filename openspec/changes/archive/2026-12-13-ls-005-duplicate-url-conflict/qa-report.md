QA RESULT: PASS

Ticket LS-005, branch feat/LS-005-duplicate-url-conflict. The change folder is /home/dboeloe/code/linkshelf/openspec/changes/ls-005-duplicate-url-conflict/. I used unique URLs per run (S = epoch seconds) against http://127.0.0.1:8080.

## Scenarios

| Scenario | Command (abridged) | Expected | Actual | Result |
|---|---|---|---|---|
| Exact duplicate | `curl -i -X POST /links -d '{"url":"https://example.com/qa$S/a","title":"orig"}'`, then the same URL again without a title | First 201. Second 409 `duplicate_url` with `details.existing_id` equal to the first id. | First 201, id 01a26e00-57bf-7265-ad4b-07bc0a7206d8. Second 409 `duplicate_url` with `existing_id` 01a26e00-57bf-7265-ad4b-07bc0a7206d8. | PASS |
| Variant of an existing URL | POST `" HTTPS://EXAMPLE.com/qa$S/a#top"` | 409 | 409 `duplicate_url` with the same existing_id | PASS |
| Existing link unchanged | POST the same URL with `"title":"CHANGED"`, then `podman compose exec postgres psql ... select id,url,title from links where url like '%qa$S%'` | 409, and the row keeps title `orig`. | 409. psql shows exactly 1 row, title `orig`. | PASS |
| Trailing slash is a different URL | POST `https://a$S.com`, then `https://a$S.com/` | Both 201 | Both 201, with different ids | PASS |
| Two simultaneous saves | 10 rounds. Two backgrounded curls waited on a shared "go" file, then fired together against `https://conc.example/$S/<round>`. | Each round has one 201 and one 409 whose existing_id is the 201's id, and one row per URL. | All 10 rounds gave one 201 and one 409. The 409's `existing_id` matched the 201's id every time. psql shows 10 rows and 10 distinct URLs. The 201 came from either request, so there was a real race. | PASS |

## Regressions (all PASS)
- **Happy path:** POST /links returned 201 with the full body (id, url, title, note, tags, created_at, updated_at).
- **422 cases:**
  - `{"url":"ftp://x"}` returned 422 `validation_failed`, field url.
  - `{}` returned 422 `validation_failed` ("The url is required.").
- **Malformed JSON:** `{bad` returned 400 `invalid_json`.
- **GET /health:** 200 with `{"status":"ok","database":"ok"}`.
- **404:** `GET /nope` returned 404 `route_not_found`.
- **405:** `DELETE /health` returned 405 `method_not_allowed`.
- **X-Request-Id:** every response carries an X-Request-ID header. A supplied `X-Request-Id: qa-123` was echoed back.

## Test run
`./gradlew test --rerun-tasks` ended with BUILD SUCCESSFUL. All 61 tests passed, with 0 failures, 0 errors and 0 skipped.

| Suite | Tests |
|---|---|
| DuplicateUrlTest | 5 |
| CreateLinkTest | 18 |
| UrlRulesTest | 12 |
| ErrorHandlingTest | 8 |
| MigrationsTest | 4 |
| RequestTracingTest | 3 |
| SchemaTest | 3 |
| AppConfigTest | 3 |
| OpenApiSpecTest | 2 |
| HealthTest | 2 |
| TestDatabaseTest | 1 |

DuplicateUrlTest has one test per spec scenario. The concurrency test repeats 20 rounds, matching task 1.4.

## CLAUDE.md checks
- **Tasks:** every checkbox in tasks.md (1.1 to 1.4 and 2.1) is ticked.
- **Contract:** `services/links-api/src/main/resources/openapi.yaml` documents the 409 response and `duplicate_url`.
- **Secrets:** the real `.env` is not tracked (`git ls-files` shows no .env). `.env.example` holds only a placeholder password.
- **Branch and commits:**
  - The branch name is `feat/LS-005-duplicate-url-conflict`.
  - `main..HEAD` holds `feat(LS-005): 409 duplicate_url ...` and the expected `chore(LS-004): archive change`.
  - The working tree was clean.
- **Stack:** `podman compose down` ran and the volume was kept.

## Failures and gaps
1. No failures.
2. Minor gap: the spec says "a following GET of the existing link", but GET /links/:id does not exist until LS-007. This was checked through the DB instead, as agreed. Once LS-007 lands, add an end-to-end GET assertion in `services/links-api/src/test/kotlin/linkshelf/linksapi/links/DuplicateUrlTest.kt`.
3. Observation, not a defect: concurrent requests were fired through curl on a single host. The in-suite 20-round concurrency test is the stronger evidence.
