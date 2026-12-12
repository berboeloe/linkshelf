# Proposal

## Why

The PRD (section 4.3, AC3) allows each owner to save a normalized URL only
once and requires a `409` that points to the existing link, also when two
identical saves arrive at the same time.

## What Changes

- Saving a URL the owner already has returns `409 duplicate_url` with `details.existing_id`.
- Duplicates are detected on the normalized URL, so case, whitespace and fragment variants conflict.
- Different URLs that only differ by trailing slash or port do not conflict.
- Concurrent identical saves produce exactly one `201` and one `409`.

## Capabilities

### New Capabilities
<!-- none -->

### Modified Capabilities
<!-- link-management is introduced by LS-004 (not yet archived); this change ADDs requirements to it -->
- `link-management`: adds the one-URL-per-owner rule.

## Impact

- `LinkRepository.insert` and `LinkService` in `services/links-api/`; `openapi.yaml` gains the `409` response.
- Relies on the `(owner_id, url)` unique constraint from LS-002.
