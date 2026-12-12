# Design

## Context

LS-007 provides `findOwned`; LS-004 provides title/note normalization and limits.
kotlinx.serialization cannot tell "key missing" from "key is null" with a plain
nullable property, but this endpoint needs exactly that difference.

## Goals / Non-Goals

**Goals:**
- Correct three-way semantics (set / clear / leave) for each field.

**Non-Goals:**
- Changing tags through PATCH (tags have their own endpoints).

## Decisions

- **Parse the body as `JsonObject`** (a map of keys to JSON values) instead of a data class. Allowed keys are `title` and `note`; any other key → `ValidationFailed(field = key)`, checked before any lookup. An empty object → `ValidationFailed("body", "no editable fields")`. For each allowed key: `JsonNull` → clear, a string → normalize, anything else → `422`. Alternative: a custom `Optional`-style serializer; more code for the same result.
- **Model:** `sealed interface FieldUpdate { object Keep; object Clear; data class Set(val value: String) }`, so the repository builds `UPDATE links SET ... , updated_at = date_trunc('milliseconds', now()) WHERE id = ? AND owner_id = ? RETURNING *` with only the changed columns.
- **Order:** validate body first, then look up the link (`404` if missing), then update. This matches the PRD rule "validate input before looking up the link".
- **OpenAPI:** add `PATCH /links/{id}` with an `UpdateLinkRequest` schema (`additionalProperties: false`, `minProperties: 1`).

## Risks / Trade-offs

- [Two updates within the same millisecond give equal `updated_at`] → The test sleeps a few milliseconds between save and update.
