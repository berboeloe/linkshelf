# Proposal

## Why

Clients need to fetch one link by id, and every later endpoint that takes an
`:id` (PATCH, DELETE, tags) needs the same lookup and the same not-found rules.
PRD sections 4.2 and AC6.

## What Changes

- `GET /links/:id` returns `200` with the link.
- An unknown id, an id that is not a UUID, or a link owned by another user returns `404 link_not_found`.
- A shared lookup that later endpoints reuse.

## Capabilities

### New Capabilities
<!-- none -->

### Modified Capabilities
<!-- link-management is introduced by LS-004 (not yet archived); this change ADDs requirements to it -->
- `link-management`: adds reading a single link and owner-scoped lookup.

## Impact

- `LinkRoutes`, `LinkService`, `LinkRepository` in `services/links-api/`; `openapi.yaml` gains `GET /links/{id}`.
