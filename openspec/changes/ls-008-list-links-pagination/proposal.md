# Proposal

## Why

Users need to browse their shelf. The PRD (section 4.5, AC4) requires a
newest-first list with cursor pagination that stays correct while links are
added or deleted, and a defined response envelope.

## What Changes

- `GET /links` returns `{"items": [...], "next_cursor": string | null}`.
- Order: `created_at` descending, then `id` descending as a tie-breaker.
- `limit`: integer 1 to 100, default 20; anything else returns `422`.
- `cursor`: opaque token from the previous page; a malformed cursor returns `422 invalid_cursor`.
- No trailing empty page: `next_cursor` is `null` on the last page.

Out of scope: the `tag` filter (LS-009).

## Capabilities

### New Capabilities
- `link-listing`: listing a user's links with ordering, pagination and filters.

### Modified Capabilities
<!-- none -->

## Impact

- `services/links-api/`: list route, cursor encoding, repository query; `openapi.yaml` gains `GET /links` and the `LinkPage` schema.
- Uses the `links(owner_id, created_at desc, id desc)` index from LS-002.
