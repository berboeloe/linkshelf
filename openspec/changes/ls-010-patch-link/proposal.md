# Proposal

## Why

Users need to fix a title or add a note after saving. The PRD (sections 4.3,
4.6, AC7) defines a partial update of `title` and `note` only, with clear
rules for clearing values, and keeps the URL unchangeable.

## What Changes

- `PATCH /links/:id` updates `title` and/or `note` and returns `200` with the link.
- A string sets the field (trimmed; empty clears it), `null` clears it, a missing key leaves it unchanged.
- `url`, unknown fields or an empty body `{}` return `422` and change nothing.
- Every successful update moves `updated_at` forward.

## Capabilities

### New Capabilities
<!-- none -->

### Modified Capabilities
<!-- link-management is introduced by LS-004 (not yet archived); this change ADDs requirements to it -->
- `link-management`: adds updating a link's title and note, and the URL-is-immutable rule.

## Impact

- `LinkRoutes`, `LinkService`, `LinkRepository` in `services/links-api/`; `openapi.yaml` gains `PATCH /links/{id}`.
