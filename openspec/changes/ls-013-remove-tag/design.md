# Design

## Context

LS-012 introduced the tag route group and the locked-transaction pattern;
LS-011 introduced delete.

## Goals / Non-Goals

**Goals:**
- Distinguish "no such link" from "link lacks the tag" for clients.

**Non-Goals:**
- Removing several tags in one request.

## Decisions

- **Path decoding:** Ktor already URL-decodes path parameters (`call.parameters["tag"]`), so `bad%20tag` arrives as `bad tag`; then `Tag.parse`, re-raising with `details.field` `"tag"`. Validation happens before lookup.
- **Transaction:** lock the link (`SELECT ... FOR UPDATE`, owner-scoped → `404 link_not_found`), `DELETE FROM link_tags WHERE link_id = ? AND tag = ?`; 0 rows → `404 tag_not_found`; otherwise update `updated_at`, reload and return `200`.
- **OpenAPI:** add `DELETE /links/{id}/tags/{tag}` with `200`, both `404` codes and `422`.

## Risks / Trade-offs

- [An encoded slash (`%2F`) in the tag could be routed differently] → Tags cannot contain `/`, so such a request is either `422` or `404 route_not_found`; covered by a test so the behaviour is explicit.
