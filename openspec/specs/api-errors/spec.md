# api-errors Specification

## Purpose

Defines the single JSON shape, HTTP status codes and machine-readable error codes that every links-api error response uses, so clients can handle errors uniformly.

## Requirements

### Requirement: Uniform error body
Every response with a `4xx` or `5xx` status SHALL have a JSON body `{"error": {"code": string, "message": string, "details": object (optional)}}` and content type `application/json`.

#### Scenario: Error body shape
- **WHEN** any request results in a `4xx` or `5xx` status
- **THEN** the body is JSON with an `error` object containing a non-empty `code` and a non-empty `message`

### Requirement: Unknown route
A request to a path that the API does not define SHALL return `404` with code `route_not_found`.

#### Scenario: Unknown path
- **WHEN** a client calls `GET /does-not-exist`
- **THEN** the response is `404` with code `route_not_found`

### Requirement: Wrong method
A request with an HTTP method that a known path does not support SHALL return `405` with code `method_not_allowed`.

#### Scenario: Unsupported method on a known path
- **WHEN** a client calls `PUT /health`
- **THEN** the response is `405` with code `method_not_allowed`

### Requirement: Malformed JSON
A request body that is not valid JSON SHALL return `400` with code `invalid_json`.

#### Scenario: Broken JSON body
- **WHEN** a client sends `{"url": ` as a JSON body to an endpoint that accepts JSON
- **THEN** the response is `400` with code `invalid_json`

### Requirement: Unknown fields rejected
A JSON request body containing a field the endpoint does not accept SHALL return `422` with code `validation_failed` and `details.field` naming the field.

#### Scenario: Extra field in body
- **WHEN** a client sends a JSON body with an extra field `foo` to an endpoint that accepts JSON
- **THEN** the response is `422` with code `validation_failed` and `details.field` equal to `"foo"`

### Requirement: Body size limit
A request body larger than 64 KB SHALL return `413` with code `payload_too_large`.

#### Scenario: Oversized body
- **WHEN** a client sends a 65 KB JSON body
- **THEN** the response is `413` with code `payload_too_large`

### Requirement: Content type enforced
A request with a body whose content type is not `application/json` SHALL return `415` with code `unsupported_media_type` on endpoints that accept JSON.

#### Scenario: Plain-text body
- **WHEN** a client sends a body with `Content-Type: text/plain` to an endpoint that accepts JSON
- **THEN** the response is `415` with code `unsupported_media_type`

### Requirement: Unexpected failures hidden
An unexpected server failure SHALL return `500` with code `internal_error` and a generic message, and the body SHALL NOT contain stack traces or exception details.

#### Scenario: Handler throws
- **WHEN** a request handler throws an unexpected exception
- **THEN** the response is `500` with code `internal_error` and the body contains no exception class name or stack trace
