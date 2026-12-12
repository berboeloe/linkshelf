# Proposal

## Why

The PRD (AC14) requires a published API contract that provably matches the
implementation. Endpoint tickets LS-003 to LS-013 each extend `openapi.yaml`;
this ticket serves it and adds a contract test so drift between spec and code
fails the build.

## What Changes

- `GET /openapi.yaml` serves the OpenAPI document.
- The document is completed: all seven link endpoints, `/health`, the list envelope, the error schema with `details`, and every status/code from PRD 4.8.
- A contract test suite sends representative requests for every endpoint and status and validates each request and response against the document.

## Capabilities

### New Capabilities
- `api-contract`: the published, machine-readable description of the links-api HTTP interface and its conformance to the running service.

### Modified Capabilities
<!-- none -->

## Impact

- `services/links-api/`: a static route for the spec, `openapi.yaml` review, new test dependency (Atlassian swagger-request-validator) and a contract test suite.
