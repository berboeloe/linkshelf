# Design

## Context

LS-006 provides `Tag.parse` and tag loading; LS-007 provides `findOwned`.

## Goals / Non-Goals

**Goals:**
- Idempotent add that is safe when two adds arrive together.

**Non-Goals:**
- Adding several tags in one request.

## Decisions

- **Body:** `AddTagRequest(tag: String?)`; missing or null `tag` → `ValidationFailed("tag")`. Parse before lookup.
- **Transaction:** lock the link row with `SELECT ... FOR UPDATE` (owner-scoped; `404` if none), count its tags, then `INSERT INTO link_tags ... ON CONFLICT DO NOTHING`. If the insert added a row, update `updated_at`. The row lock makes the count-then-insert safe against two concurrent adds pushing the link past 20. If the tag already exists, return before the limit check, so re-adding an existing tag works at the limit.
- **Response:** reload the link with sorted tags and return `200`.
- **OpenAPI:** add `POST /links/{id}/tags` with `AddTagRequest`, `200`, `404`, `422`.

## Risks / Trade-offs

- [Row locks serialize concurrent tag changes on the same link] → Acceptable: tag changes on one link are rare and fast.
