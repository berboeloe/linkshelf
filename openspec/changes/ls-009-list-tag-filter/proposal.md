# Proposal

## Why

Tags are only useful if links can be listed by tag. The PRD (section 4.5,
AC5) adds an optional single-tag filter to the list, normalized like tags and
working together with pagination.

## What Changes

- `GET /links?tag=x` returns only links carrying tag `x`.
- The filter value is normalized (trim, lowercase); an invalid value returns `422`.
- A valid tag that no link carries returns an empty list.
- The filter combines with `limit` and `cursor`; the client repeats `tag` on every page.

## Capabilities

### New Capabilities
<!-- none -->

### Modified Capabilities
<!-- link-listing is introduced by LS-008 (not yet archived); this change ADDs requirements to it -->
- `link-listing`: adds filtering by a single tag.

## Impact

- List query and route in `services/links-api/`; reuses `Tag.parse` from LS-006; `openapi.yaml` gains the `tag` parameter.
