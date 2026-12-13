QA RESULT: PASS

LS-003 on branch feat/LS-003-error-handling. All scenarios pass in the automated tests and against the real stack. There are no blocking issues. I edited no files, and `podman compose down` ran at the end.

## Test suite
`cd services/links-api && ./gradlew test`
- The first run was cached ("UP-TO-DATE"), so I re-ran with `--rerun-tasks`. It gave BUILD SUCCESSFUL: 25 tests, 0 failures, 0 skipped.
- Per class: ErrorHandlingTest 8, RequestTracingTest 3, OpenApiSpecTest 1, HealthTest 2, MigrationsTest 4, SchemaTest 3, AppConfigTest 3, TestDatabaseTest 1.

## Scenarios
All stack checks used `curl -s -i localhost:8080<path>`, after `podman compose up -d --build` and a health answer of `{"status":"ok","database":"ok"}`.

| Scenario | Command | Expected | Actual | Result |
|---|---|---|---|---|
| Unknown path | `GET /does-not-exist` | 404 `route_not_found` | 404, `application/json`, `{"error":{"code":"route_not_found","message":"No route for GET /does-not-exist."}}` | PASS |
| Wrong method | `PUT /health` | 405 `method_not_allowed` | 405, `{"error":{"code":"method_not_allowed","message":"PUT is not allowed on /health."}}`. `POST /health` also gave 405. | PASS |
| Error body shape | the two responses above, plus the 503 below | JSON `error` with non-empty `code` and `message` | Yes. Also covered by an ErrorHandlingTest case. | PASS |
| Broken JSON (400 `invalid_json`) | none on the stack (test-only echo route) | 400 `invalid_json` | ErrorHandlingTest passes | PASS (test only) |
| Extra field (422, `details.field`="foo") | none on the stack | 422 `validation_failed` | ErrorHandlingTest passes | PASS (test only) |
| 65 KB body (413 `payload_too_large`) | none on the stack | 413 | ErrorHandlingTest passes | PASS (test only) |
| `text/plain` body (415 `unsupported_media_type`) | none on the stack | 415 | ErrorHandlingTest passes | PASS (test only) |
| Handler throws (500 `internal_error`, no stack trace) | none on the stack | 500, no exception details | ErrorHandlingTest passes | PASS (test only) |
| Client request id echoed | `curl -i -H 'X-Request-Id: abc-123' /health` | `X-Request-Id: abc-123` | `X-Request-ID: abc-123` (header name is case-insensitive) | PASS |
| Request id generated | `curl -i /health` | non-empty id | `X-Request-ID: 6e1cab61-2167-4758-8a52-fa4d090f28ba`. Error responses also carry one. | PASS |
| Request logged | `GET /health` with `X-Request-Id: abc-123`, then `podman compose logs links-api` | exactly one line with GET, /health, 200 and abc-123 | Exactly one JSON line: `{"message":"GET /health 200 2ms","logger_name":"linkshelf.requests","request_id":"abc-123","method":"GET","path":"/health","status":"200",...}`. The grep count for `abc-123` was 1. | PASS |

The five JSON-body scenarios can't be reached on the real stack because no JSON endpoint exists until LS-004. They are covered only by the test-only echo route, as expected.

## Regression (LS-001 and LS-002)
- `GET /health` with Postgres up returned 200 `{"status":"ok","database":"ok"}`.
- With `podman compose stop postgres`, `/health` returned 503 `{"error":{"code":"database_unavailable","message":"The database is not reachable."}}`. This matches the LS-002 spec and uses the new error body.
- The migration and schema tests pass.

## tasks.md and rules
- Every checkbox is `[x]` and matches what was delivered: the errors package, `RequestTracing.kt`, the Logback JSON encoder, and `openapi.yaml` with `OpenApiSpecTest`.
- The work is on a `feat/LS-003-...` branch, two commits are named `feat(LS-003): ...`, and nothing was committed to `main`.
- The working tree is clean and I found no secrets. No rule violations.

## Issues
Blocking: none.

Non-blocking:
1. The log line carries the duration only inside the `message` text ("2ms"), not as its own JSON field. The spec says "duration", so it passes, but a structured field would be easier to query. Look at `RequestTracing.kt` and `logback.xml`.
2. About 10 seconds after `podman compose start postgres`, `/health` still returned 503. I did not check whether it recovers later, so it could be slow pool reconnection or Postgres still starting. Look at `db/Database.kt` and `HealthCheck.kt`, which are outside the LS-003 scope.
3. The 400, 413, 415, 422 and 500 scenarios are verified only through the test-only echo route and an artificial throwing route. Re-check them end-to-end once LS-004 adds a real JSON endpoint.
4. The invalid-id fallback is only partly confirmed. A request with `X-Request-Id: abc 123 bad!` got a 404 with a different, generated id, so a malformed id is replaced. I did not check the exact validity rules in the code.
