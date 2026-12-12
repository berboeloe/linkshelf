# Design

## Context

Links have `created_at` (millisecond precision, from LS-002) and UUIDv7 ids.
`now()` in Postgres is fixed per transaction, so equal timestamps are realistic.

## Goals / Non-Goals

**Goals:**
- Pagination that never duplicates or skips, independent of inserts and deletes.

**Non-Goals:**
- Total counts, page numbers, backward paging.

## Decisions

- **Keyset pagination** ("give me rows after this key") instead of `OFFSET` ("skip N rows"). With `OFFSET`, an insert at the top shifts every later page by one and causes duplicates.
- **Query:** `SELECT ... FROM links WHERE owner_id = ? AND (created_at, id) < (?, ?) ORDER BY created_at DESC, id DESC LIMIT ? + 1`. Postgres compares the tuple `(created_at, id)` element by element, which matches the sort order exactly. Fetching `limit + 1` rows tells whether another page exists without returning an empty last page.
- **Cursor format:** base64url of `"<created_at epoch millis>:<uuid>"`. It is opaque to clients (documented as such), so the format can change later. Decoding failures, a wrong number of parts or an invalid UUID → `422 invalid_cursor`. Not signed: a tampered but well-formed cursor just starts the list elsewhere, which leaks nothing because the query is still owner-scoped.
- **Tags for a page:** one extra query `SELECT link_id, tag FROM link_tags WHERE link_id = ANY(?) ORDER BY tag COLLATE "C"` instead of one query per link.
- **OpenAPI:** add `GET /links` with `limit`, `cursor`, the `LinkPage` schema and `422` responses.

## Risks / Trade-offs

- [Tests for equal timestamps need control over `created_at`] → Insert those rows directly with SQL in the test, with a fixed timestamp.
