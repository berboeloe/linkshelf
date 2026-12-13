# Proposal

## Why

The PRD (section 4.8, AC11) requires every `4xx` and `5xx` response to use one
JSON error shape with a fixed set of codes. Ktor's defaults return plain-text
or empty bodies for unknown routes, malformed JSON, wrong content types and
crashes, so this must be handled centrally before endpoints are built. The PRD
(4.9) also requires request IDs and one log line per request.

## What Changes

- One error body `{"error": {"code", "message", "details"?}}` for every error response.
- Fixed codes for `400`, `404`, `405`, `413`, `415`, `422` and `500` cases (catalogue in the spec).
- Strict JSON parsing: unknown fields are rejected with `422 validation_failed`.
- Request bodies over 64 KB are rejected with `413`.
- `X-Request-Id`: accepted from the client or generated, echoed in every response, included in logs.
- One structured log line per request.
- A skeleton `openapi.yaml` with the shared `Error` schema, which endpoint tickets extend.

## Capabilities

### New Capabilities
- `api-errors`: the shape, status codes and error codes of every error response from links-api.

### Modified Capabilities
<!-- service-operations is introduced by LS-001 (not yet archived); this change ADDs requirements to it -->
- `service-operations`: adds request IDs and request logging.

## Impact

- `services/links-api/`: StatusPages, CallId and CallLogging plugins; an `errors` package; Logback configuration; `src/main/resources/openapi.yaml`.
- Every later endpoint ticket raises errors through this mechanism instead of building responses itself.
