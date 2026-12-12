# Proposal

## Why

Users need to remove a single tag from a link. The PRD (sections 4.2, 4.4,
AC9) defines `DELETE /links/:id/tags/:tag` with a normalized path tag and
distinct not-found codes for a missing link and a missing tag.

## What Changes

- `DELETE /links/:id/tags/:tag` removes one tag and returns `200` with the link.
- The path tag is URL-decoded and normalized, so `/tags/Rust` removes `rust`.
- An invalid path tag returns `422`; a tag the link does not have returns `404 tag_not_found`; a missing link returns `404 link_not_found`.
- Removing a tag moves `updated_at` forward.
- Tag operations on a deleted link return `404` (completes the LS-011 coverage).

## Capabilities

### New Capabilities
<!-- none -->

### Modified Capabilities
<!-- link-tagging is introduced by LS-006 (not yet archived); this change ADDs requirements to it -->
- `link-tagging`: adds removing a single tag from a link.

## Impact

- Tag route and repository in `services/links-api/`; `openapi.yaml` gains `DELETE /links/{id}/tags/{tag}`.
