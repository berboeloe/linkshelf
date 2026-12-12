# Design

## Context

`openapi.yaml` lives in `src/main/resources/` since LS-003 and each endpoint
ticket added its paths; nothing has served or verified it yet.

## Goals / Non-Goals

**Goals:**
- Hand-written spec as the source of truth, checked automatically.

**Non-Goals:**
- Generating code or the spec from code; Swagger UI.

## Decisions

- **Hand-written spec, verified by tests,** rather than generated from Ktor routes. Generation plugins for Ktor are immature and the spec doubles as documentation reviewed in PRs.
- **Serving:** a route that responds with the classpath resource and `Content-Type: application/yaml`.
- **Validator:** Atlassian `swagger-request-validator-core` (checks a request/response pair against an OpenAPI document). Each contract test builds a `SimpleRequest`/`SimpleResponse` from the Ktor test client exchange and asserts the validation report has no errors.
- **Coverage:** a table-driven test listing (endpoint, setup, request, expected status) for every documented success and error status. A final test compares the documented (path, method, status) set with the exercised set, so a documented case without a test fails.
- **Drift scenario:** proven once by a test that validates a deliberately altered response body (renamed field) and expects a validation error; this keeps the "fails on drift" claim tested without breaking the build.

## Risks / Trade-offs

- [OpenAPI 3.1 support in the validator may be partial] → If 3.1 features cause problems, write the document in 3.0.3, which the validator fully supports; record the choice in the spec's header.
