# Design

## Context

LS-002's `link_tags` foreign key has `ON DELETE CASCADE`; LS-007 provides
owner-scoped lookup; LS-005's insert retries once if the conflicting row
vanished, which matters right after a delete.

## Goals / Non-Goals

**Goals:**
- Delete in a single statement.

**Non-Goals:**
- Soft delete, trash or undo (PRD non-goal).

## Decisions

- **`DELETE FROM links WHERE id = ? AND owner_id = ?`**; if 0 rows were affected, throw `NotFound("link_not_found")`. No separate lookup first, so there is no gap between check and delete. The cascade removes tags in the same statement.
- **Invalid UUID:** same rule as LS-007 (`404`).
- **Response:** `call.respond(HttpStatusCode.NoContent)` with no body.
- **Tag operations on deleted links** are tested in LS-013, once those endpoints exist.
- **OpenAPI:** add `DELETE /links/{id}` with `204` and `404`.

## Risks / Trade-offs

- [Later services (R3/R4) hold data keyed by a deleted link id] → Documented in the PRD (section 3): they must cope with deleted links; out of scope for R1.
