# Spec Delta

## Purpose

Publishes a machine-readable OpenAPI description of the links-api HTTP interface and guarantees that the running service conforms to it, so clients and later services can rely on it.

## ADDED Requirements

### Requirement: Contract is served
The service SHALL serve its OpenAPI 3.1 document at `GET /openapi.yaml` with status `200`.

#### Scenario: Fetch the contract
- **WHEN** a client calls `GET /openapi.yaml`
- **THEN** the response is `200` and the body is a valid OpenAPI 3.1 document

### Requirement: Contract covers the API
The OpenAPI document SHALL describe every endpoint of links-api with its parameters, request bodies, success responses and every error status and code the endpoint can return.

#### Scenario: All endpoints documented
- **WHEN** the document is parsed
- **THEN** it contains `POST /links`, `GET /links`, `GET /links/{id}`, `PATCH /links/{id}`, `DELETE /links/{id}`, `POST /links/{id}/tags`, `DELETE /links/{id}/tags/{tag}`, `GET /health` and `GET /openapi.yaml`

### Requirement: Implementation conforms to the contract
For every documented endpoint and status, actual requests and responses of the service SHALL validate against the OpenAPI document.

#### Scenario: Responses validate
- **WHEN** the contract test suite exercises every endpoint with its success case and each documented error case
- **THEN** every request and response validates against the document

#### Scenario: Drift is detected
- **WHEN** a response field is renamed in code but not in the document
- **THEN** the contract test suite fails
