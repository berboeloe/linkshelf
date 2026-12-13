# Tasks

## 1. Error mechanism (tests first)

- [x] 1.1 Create branch `feat/LS-003-error-handling` from `main` and verify with `git branch --show-current`
- [x] 1.2 Write failing tests for each `api-errors` scenario: unknown route 404, `PUT /health` 405, broken JSON 400, unknown field 422 with `details.field`, 65 KB body 413, `text/plain` body 415, throwing test route 500 without stack trace, and the body shape; verify they fail (use a test-only echo route that accepts a small JSON body)
- [x] 1.3 Implement `ApiException` hierarchy and the `ErrorResponse` body in an `errors` package; move LS-002's class here if it exists; verify it compiles
- [x] 1.4 Configure strict `Json` and StatusPages mappings as in design.md; verify the 400/404/405/415/422/500 tests pass
- [x] 1.5 Implement the 64 KB body limit; verify the 413 test passes

## 2. Request id and logging (tests first)

- [x] 2.1 Write failing tests: client `X-Request-Id` is echoed; a missing one is generated; one log line per request contains method, path, status and request id (capture with a Logback list appender); verify they fail
- [x] 2.2 Install CallId and CallLogging with a JSON Logback encoder; verify the tests pass and `./gradlew test` is green

## 3. Contract skeleton

- [x] 3.1 Add `src/main/resources/openapi.yaml` with `info`, `/health` and the `Error` schema including all codes from `docs/prd.md` 4.8; verify it parses with an OpenAPI validator (e.g. a unit test that loads it with swagger-parser)

## Workflow follow-up

- The human reviews and merges the branch, then archives the change.
