# Proposal

## Why

Tags are how users organize links. The PRD (section 4.4, AC8) fixes the tag
rules: normalization, format, a limit of 20 per link, merged duplicates and
sorted output. This ticket introduces those rules and lets clients send tags
when saving a link; LS-012 and LS-013 reuse them.

## What Changes

- `POST /links` accepts an optional `tags` array.
- Tags are trimmed and lowercased, must match `^[a-z0-9_-]{1,50}$`, and duplicates are merged.
- At most 20 distinct tags per link.
- Links are always returned with `tags` sorted alphabetically.
- An invalid tag rejects the whole request; no link is created.

## Capabilities

### New Capabilities
- `link-tagging`: the rules for tags and the operations that attach tags to and remove them from links.

### Modified Capabilities
<!-- none -->

## Impact

- New `tags` package in `services/links-api/` (normalizer/validator, repository); `LinkService` and `LinkRepository` load and save tags with the link.
- `openapi.yaml`: `tags` in `CreateLinkRequest`.
