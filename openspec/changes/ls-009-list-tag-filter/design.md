# Design

## Context

LS-008 provides the keyset query and cursor; LS-006 provides `Tag.parse` and
an index on `link_tags(tag)` exists from LS-002.

## Goals / Non-Goals

**Goals:**
- Add the filter without a second query path.

**Non-Goals:**
- Multiple tags, AND/OR logic (PRD non-goal).

## Decisions

- **Query:** the LS-008 query gains `AND EXISTS (SELECT 1 FROM link_tags t WHERE t.link_id = links.id AND t.tag = ?)` when a tag is given. `EXISTS` cannot produce duplicate rows (a `JOIN` could if the data were ever inconsistent) and leaves ordering and the keyset condition unchanged.
- **Validation:** `Tag.parse` on the parameter; its `ValidationFailed` is re-raised with `details.field` `"tag"` (the request field name differs from the body field `tags`).
- **Cursor does not encode the tag.** It stays a position in the global order; the client is documented to repeat `tag`. If a client changes `tag` mid-walk it just gets a consistent page of the new filter starting at that position.
- **OpenAPI:** add the `tag` query parameter with the tag pattern.

## Risks / Trade-offs

- [The filter could be slow with many links per tag] → The `link_tags(tag)` index plus the owner/created_at index are enough for R1 volumes; no performance targets in R1.
