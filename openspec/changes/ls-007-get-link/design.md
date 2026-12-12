# Design

## Context

LS-004 saves links; LS-006 loads tags. R1 has only the default user, so the
"another owner" case must be created directly in the test database.

## Goals / Non-Goals

**Goals:**
- One lookup used by every `:id` endpoint, so ownership is enforced in one place.

**Non-Goals:**
- Authorization beyond ownership (R2).

## Decisions

- **`LinkService.findOwned(ownerId, rawId): Link`** parses the id with `UUID.fromString` inside `runCatching`; a parse failure and a missing row both throw `NotFound("link_not_found")`. Not-a-UUID is a `404`, not a `422`, so ids stay opaque to clients.
- **Owner in the query:** `SELECT ... WHERE id = ? AND owner_id = ?`. Filtering by owner in SQL (rather than loading and comparing) means another owner's link is indistinguishable from a missing one.
- **Test setup for "another owner":** insert a second user and a link with SQL in the test.
- **OpenAPI:** add `GET /links/{id}` with `200` and `404`.

## Risks / Trade-offs

- [`UUID.fromString` accepts some non-canonical forms such as missing leading zeros] → Also compare the parsed UUID's string with the lowercased input; if they differ, treat as not found.
