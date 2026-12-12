# Proposal

## Why

Users tag links after saving them, one tag at a time, without first reading
the current list. The PRD (sections 4.2, 4.4, AC8) defines
`POST /links/:id/tags` as an idempotent add.

## What Changes

- `POST /links/:id/tags` with body `{"tag": "..."}` adds one tag and returns `200` with the link.
- The tag follows the LS-006 rules; adding a tag the link already has succeeds and changes nothing.
- Adding a 21st distinct tag returns `422`.
- A successful add that changes the tags moves `updated_at` forward.

## Capabilities

### New Capabilities
<!-- none -->

### Modified Capabilities
<!-- link-tagging is introduced by LS-006 (not yet archived); this change ADDs requirements to it -->
- `link-tagging`: adds adding a single tag to an existing link.

## Impact

- New tag route and repository method in `services/links-api/`; `openapi.yaml` gains `POST /links/{id}/tags`.
