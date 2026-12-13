QA RESULT: PASS

All 56 automated tests pass and every WHEN/THEN scenario in LS-004 behaves as specified on the real stack. The stack is stopped and the volume is kept.

**Test run:** `./gradlew test --rerun-tasks` gave BUILD SUCCESSFUL with 56 tests, 0 failures, 0 errors, 0 skipped. The suites are CreateLinkTest (18), UrlRulesTest (12), ErrorHandlingTest (8), MigrationsTest (4), HealthTest (2), OpenApiSpecTest (2), RequestTracingTest (3), SchemaTest (3), AppConfigTest (3) and TestDatabaseTest (1).

**Real stack:** `podman compose up -d --build` came up and `GET /health` answered `{"status":"ok","database":"ok"}`. Every URL below was unique (`$R` is a timestamp suffix), and every command is `curl -s -i -X POST http://127.0.0.1:8080/links -H 'Content-Type: application/json' -d '<body>'` unless noted.

| Scenario | Body or command | Expected | Actual | Result |
|---|---|---|---|---|
| Minimal valid save | `{"url":"https://example.com/a-$R"}` | 201, UUID id, title/note null, tags `[]`, created_at = updated_at | 201, id `01a26df6-d08f-…`, title and note null, `tags:[]`, both timestamps `2026-12-13T05:53:41.517Z` | pass |
| Save with title and note | `{"url":".../b-$R","title":" Hello ","note":"read later"}` | 201, title "Hello", note "read later" | 201, title "Hello", note "read later" | pass |
| Timestamp shape | any save | `YYYY-MM-DDTHH:MM:SS.sssZ` | `2026-12-13T05:53:41.517Z` | pass |
| Default user owns the link | psql `select owner_id,url from links` on the postgres container | owner_id is the default user, no `owner` field in the response | owner_id `00000000-0000-7000-8000-000000000001` on the rows I created, which matches the only row in `users`. No `owner` key in any response. | pass |
| Missing url | `{}` | 422, details.field "url" | 422 `validation_failed`, field "url" | pass |
| Unsupported scheme | `{"url":"ftp://example.com/file"}` | 422, field "url" | 422, field "url" | pass |
| Relative URL | `{"url":"/just/a/path"}` | 422 | 422, field "url" | pass |
| Empty host | `{"url":"https:///path"}` | 422 | 422, "The url must have a host." | pass |
| Credentials in URL | `{"url":"https://user:pass@example.com/"}` | 422 | 422, "must not contain credentials" | pass |
| URL too long | 2048-character URL, then 2049 | 2048 accepted, 2049 gives 422 | 2048 gives 201; 2049 gives 422 with field "url" | pass |
| Normalized on save | `{"url":"  HTTPS://Example.COM/n-$R#frag "}` | `https://example.com/n-$R` | 201, `https://example.com/n-1797141229506699447` | pass |
| Path and query keep case | `{"url":"https://example.com/Path-$R?Q=1"}` | url unchanged | 201, `https://example.com/Path-…?Q=1` | pass |
| Extra check: port and trailing slash | `HTTPS://Example.COM:8443/T-$R/?Q=1#x` | `https://example.com:8443/T-$R/?Q=1` | exactly that | pass |
| Empty title stored as null | `{"url":".../c-$R","title":"   ","note":""}` | title null | 201, title null, note null | pass |
| Title too long | 501-character title (500 was also tried) | 422, field "title"; 500 accepted | 501 gives 422, field "title"; 500 gives 201 | pass |
| Note too long | 10,001-character note (10,000 was also tried) | 422, field "note"; 10,000 accepted | 10,001 gives 422, field "note"; 10,000 gives 201 | pass |
| Unknown field | `{"url":"…","foo":1}` | 422 | 422, field "foo" | pass |

**Regressions (all pass)**
- `GET /health` returns 200 with `{"status":"ok","database":"ok"}`.
- `GET /nope` returns 404 `route_not_found`.
- `DELETE /health` returns 405 `method_not_allowed`.
- Malformed JSON on `POST /links` returns 400 `invalid_json`.
- Every response carries `X-Request-ID`, and a client-sent `X-Request-Id: abc-123` is echoed back.

**CLAUDE.md rules**
- **Tests per scenario:** CreateLinkTest and UrlRulesTest cover the scenarios, including 2048 vs 2049 characters and the unknown-field 422.
- **tasks.md:** all tasks 1.1 to 3.1 are ticked. The workflow follow-up is a plain bullet and is not a checkbox.
- **Secrets:** `.env` is not tracked by git. `git status` was clean.
- **Branch and commits:** the branch is `feat/LS-004-create-link`. Commits are `feat(LS-004): URL validation and normalization rules` and `feat(LS-004): POST /links saves a link for the default user`. Both use the correct format. I did not check the Co-Authored-By trailers.

**Failures and gaps**
1. No failures.
2. Expected and not a defect: a duplicate URL returns 500. I hit this once by accident, when my normalization probe reused a URL I had saved earlier. The 500 body was `{"error":{"code":"internal_error","message":"An unexpected error occurred."}}`. design.md leaves duplicate handling to LS-005, which should map the unique-constraint violation in `LinkRepository.insert` to a 409. One earlier link is a leftover QA row in the kept volume.
3. Minor: the "Relative URL" and "Empty host" scenarios in the spec do not require `details.field`, but the implementation returns `"url"` for both, which is fine.
4. Minor: the first `./gradlew test` run reported `UP-TO-DATE`. I forced a real run with `--rerun-tasks`, and that is the run counted above.
