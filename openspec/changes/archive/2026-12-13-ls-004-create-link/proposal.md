# Proposal

## Why

Saving a link is the core of LinkShelf and the first user-facing endpoint.
The PRD (sections 4.1 to 4.3, AC1, AC2, AC12) defines the link fields, URL
validation and normalization, size limits, and that every link is owned by the
seeded default user in R1.

## What Changes

- `POST /links` saves a link from `url`, optional `title` and optional `note`, and returns `201` with the link.
- URL validation (absolute `http`/`https`, non-empty host, no credentials, at most 2048 characters after normalization) and normalization (trim, lowercase scheme and host, drop fragment).
- `title` (at most 500 characters) and `note` (at most 10,000) are trimmed; empty values are stored as `null`.
- Responses contain `id`, `url`, `title`, `note`, `tags` (empty until LS-006), `created_at`, `updated_at`, and never `owner`.
- Every link is stored with the default user as owner.
- `openapi.yaml` gains `POST /links` and the `Link` schema.

Out of scope here: duplicate handling (LS-005), tags in the request (LS-006).

## Capabilities

### New Capabilities
- `link-management`: saving, reading, updating and deleting a user's links, including URL rules and ownership.

### Modified Capabilities
<!-- none -->

## Impact

- `services/links-api/`: `links` package (route, request/response models, URL normalizer, repository), `openapi.yaml`.
- First writes to the `links` table created in LS-002.
