# Spec Delta

## ADDED Requirements

### Requirement: Request ID
Every response SHALL carry an `X-Request-Id` header: the value sent by the client when present and valid, otherwise a newly generated id.

#### Scenario: Client-supplied request id is echoed
- **WHEN** a client sends `X-Request-Id: abc-123`
- **THEN** the response carries `X-Request-Id: abc-123`

#### Scenario: Request id is generated
- **WHEN** a client sends no `X-Request-Id`
- **THEN** the response carries a non-empty `X-Request-Id`

### Requirement: Request logging
The service SHALL write one structured log line per request containing at least the method, path, status, duration and request id.

#### Scenario: Request is logged
- **WHEN** a client calls `GET /health` with `X-Request-Id: abc-123`
- **THEN** exactly one request log line is written that contains `GET`, `/health`, `200` and `abc-123`
