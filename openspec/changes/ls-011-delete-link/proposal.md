# Proposal

## Why

Users need to remove links they no longer want. The PRD (section 4.7, AC10)
defines a hard delete: the link and its tags are gone, every later operation
on that id returns `404`, and the URL can be saved again.

## What Changes

- `DELETE /links/:id` permanently removes the link and its tags and returns `204` with no body.
- After deletion, `GET`, `PATCH` and a repeated `DELETE` on that id return `404 link_not_found`.
- The deleted URL can be saved again and gets a new id.

## Capabilities

### New Capabilities
<!-- none -->

### Modified Capabilities
<!-- link-management is introduced by LS-004 (not yet archived); this change ADDs requirements to it -->
- `link-management`: adds hard delete.

## Impact

- `LinkRoutes`, `LinkService`, `LinkRepository` in `services/links-api/`; `openapi.yaml` gains `DELETE /links/{id}`.
- Relies on the `ON DELETE CASCADE` from `link_tags` to `links` (LS-002).
