# Design

## Context

LS-001 gives the Ktor app with ContentNegotiation (kotlinx.serialization).
LS-002 may already define an `ErrorResponse` class for the health check; if so,
this ticket moves it into the `errors` package.

## Goals / Non-Goals

**Goals:**
- One place that turns every failure into the error body, so endpoint code just throws.

**Non-Goals:**
- Endpoint-specific validation rules (each endpoint ticket owns its own).

## Decisions

- **Domain exceptions:** a sealed class `ApiException(status, code, message, details)` with subclasses such as `NotFound`, `Conflict`, `ValidationFailed(field, ...)`. A sealed class is a Kotlin class whose subclasses are all known at compile time, so a `when` over it is exhaustive. Endpoint code throws these; nothing else builds error responses.
- **StatusPages plugin** (Ktor's exception-to-response mapper):
  - `ApiException` → its status and body.
  - `BadRequestException` caused by a JSON syntax error → `400 invalid_json`.
  - kotlinx.serialization `SerializationException` for an unknown key → `422 validation_failed` with `details.field`; field name extracted from the exception message.
  - `UnsupportedMediaTypeException` → `415`.
  - `status(404)` and `status(405)` handlers for unmatched routes and methods → `route_not_found` / `method_not_allowed`.
  - `Throwable` → log with stack trace, respond `500 internal_error` with a generic message.
- **Strict JSON:** `Json { ignoreUnknownKeys = false; explicitNulls = true }` shared by the app.
- **Body limit:** an application-level interceptor rejects requests whose `Content-Length` exceeds 64 KB, and reading is capped at 64 KB for chunked bodies; both raise `PayloadTooLarge`. Use Ktor's built-in request body limit instead if the Ktor version in use provides one.
- **Request ID:** Ktor `CallId` plugin: retrieve from `X-Request-Id` (accept only up to 128 chars of `[A-Za-z0-9._-]`), else generate a UUID; reply with the same header; put it in the logging MDC (a per-request map of values that log lines include).
- **Logging:** `CallLogging` plugin with Logback and `logstash-logback-encoder` for JSON lines (method, path, status, duration, request id).
- **OpenAPI skeleton:** `src/main/resources/openapi.yaml` (OpenAPI 3.1) with `info`, `/health`, and the `Error` schema; endpoint tickets add their paths. LS-014 serves and verifies it.

## Risks / Trade-offs

- [Extracting the unknown field name from the serialization exception message is fragile across library versions] → Covered by the unknown-field test; if it breaks, fall back to decoding into `JsonObject` and comparing keys with the allowed set.
- [Ktor's 405 handling differs between versions (it may answer 404 for a wrong method)] → The test for `PUT /health` pins the behaviour; if needed, add explicit handlers for known paths.
