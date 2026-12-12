# LinkShelf: Product Requirements Document

| | |
|---|---|
| Status | Reviewed (see section 8, Decisions) |
| Scope of this document | Release 1 (links-api) in detail; later releases in outline |
| Last updated | 2026-12-12 |

## 1. Overview

LinkShelf is a read-later service. Users save links and organize them with
tags. Later releases add authentication, an AI worker that summarizes and tags
saved links, a weekly email digest and a web UI.

Release 1 delivers only the foundation: **links-api**, an HTTP API backed by
Postgres for saving, listing, getting, updating, tagging and deleting links.

## 2. Users

- LinkShelf is meant for **multiple users**. Each link belongs to exactly one
  owner.
- Release 1 has **no authentication**. Every request acts as one seeded
  **default user**, and every link is stored with that user as its owner.
- When authentication arrives (R2), the owner comes from the authenticated
  caller instead. Existing data and link queries do not change.

## 3. Release plan

```
  R1 links-api --> R2 auth --> R3 summarizer --> R4 digest --> R5 web UI
```

| Release | Name | Summary |
|---|---|---|
| R1 | links-api | Save, list, get, update, tag and delete links. Postgres. No auth. |
| R2 | auth | Authenticated users. The owner is the caller instead of the default user. |
| R3 | summarizer | AI worker: fetch page content and metadata, summarize and tag saved links. |
| R4 | digest | Weekly email digest of saved links; introduces read/unread state. |
| R5 | web UI | Browser interface over the API; text search; possibly trash/undo. |

Only R1 is specified in this document. R2 to R5 are listed so that R1 does not
block them.

**Data ownership:** links-api is the only service that writes the links and
tags tables. Later services read links through the API (or keep their own
tables keyed by link id) and must cope with links that have been hard-deleted.

## 4. Release 1: links-api

### 4.1 Link

| Field | Type | Required | Set by | Notes |
|---|---|---|---|---|
| `id` | UUID | yes | server | Opaque to clients. |
| `owner` | user reference | yes | server | The default user in R1. **Not returned in responses.** |
| `url` | string | yes | client | Validated and normalized (4.3). Cannot be changed after creation. |
| `title` | string or null | no | client | Trimmed; at most 500 characters; `""` is stored as null. Not fetched from the page in R1. |
| `note` | string or null | no | client | Trimmed; at most 10,000 characters; `""` is stored as null. |
| `tags` | list of strings | no | client | Rules in 4.4. Always returned, sorted alphabetically. |
| `created_at` | timestamp | yes | server | Set on creation. |
| `updated_at` | timestamp | yes | server | Set on creation; updated by PATCH and tag changes. |

- Timestamps are RFC 3339 in UTC with millisecond precision, e.g.
  `2026-12-12T10:00:00.123Z`.
- Responses always include `title` and `note`, as `null` when empty.
- The server stores only what the client sends. **Release 1 makes no outbound
  HTTP requests** (no metadata or content fetching).

### 4.2 Endpoints

| Method | Path | Purpose | Success |
|---|---|---|---|
| `POST` | `/links` | Save a link: `url`, optional `title`, `note`, `tags` | `201` with the link |
| `GET` | `/links` | List links (4.5) | `200` with `{items, next_cursor}` |
| `GET` | `/links/:id` | Get one link | `200` with the link |
| `PATCH` | `/links/:id` | Update `title` and/or `note` (4.6) | `200` with the link |
| `DELETE` | `/links/:id` | Delete a link (4.7) | `204` |
| `POST` | `/links/:id/tags` | Add one tag; body `{"tag": "..."}` | `200` with the link |
| `DELETE` | `/links/:id/tags/:tag` | Remove one tag | `200` with the link |
| `GET` | `/health` | Liveness and database check | `200`, or `503` if the database is unreachable |
| `GET` | `/openapi.yaml` | The API contract | `200` with the spec |

- All link operations apply only to links owned by the current user (the
  default user in R1). A link owned by someone else is treated as not found.
- An `:id` that is not a valid UUID is treated as not found (`404`).
- Input is validated before the link is looked up, so an invalid tag on a
  missing link returns `422`, not `404`.

### 4.3 URLs and duplicates

- **Validation:** `url` must be an absolute `http` or `https` URL with a
  non-empty host. URLs that include credentials (`https://user:pass@host/`) are
  rejected. Anything invalid returns `422`.
- **Normalization** (before storing and before the duplicate check): trim
  surrounding whitespace, lowercase the scheme and host (ASCII only), and drop
  the `#fragment`. Nothing else is rewritten: the path, query, percent-encoding,
  IDN host, trailing slash and port are kept as sent. `https://a.com` and
  `https://a.com/` are different links.
- **Length:** at most 2048 characters after normalization, otherwise `422`.
- **Uniqueness:** an owner holds a given normalized URL at most once, enforced
  by a database unique constraint so it holds under concurrent saves. A
  duplicate returns `409` with error code `duplicate_url` and
  `details.existing_id`. Different owners can save the same URL.
- **The URL cannot be changed.** To fix a wrong URL, delete the link and save it
  again.

### 4.4 Tags

- Tags are plain strings attached to a link. There is no separate tag catalog
  to manage.
- **Normalization:** trim, then lowercase (ASCII). `"Rust "` becomes `rust`.
- **Format** after normalization: `^[a-z0-9_-]{1,50}$`. Anything else returns
  `422`.
- **At most 20 tags per link.** Going over, on save or on add, returns `422`.
- **On save** (`POST /links`): tags are normalized and duplicates are merged
  without an error (`["Rust ", "rust", "go"]` becomes `["go", "rust"]`).
- **Adding** a tag the link already has succeeds and changes nothing.
- **Removing:** the `:tag` path segment is URL-decoded and normalized
  (`/tags/Rust` removes `rust`). An invalid format returns `422`; a valid tag
  the link does not have returns `404` with code `tag_not_found`.

### 4.5 Listing

- Response: `{"items": [...], "next_cursor": "..." | null}`. `next_cursor` is
  `null` on the last page; no trailing empty page is returned.
- Sorted newest first by `(created_at DESC, id DESC)`, so links with equal
  timestamps still have a stable order. The order cannot be changed.
- **Cursor pagination:** `limit` (integer 1 to 100, default 20) and an opaque
  `cursor`. A `limit` outside 1 to 100 or not an integer returns `422`; a
  malformed cursor returns `422` with code `invalid_cursor`. Links saved or
  deleted while paging cause no duplicates and no skips.
- **Tag filter:** optional single `tag` parameter, normalized like tags. An
  invalid format returns `422`; a valid tag no link carries returns an empty
  list. The client sends the same `tag` with every page.
- No text search.

### 4.6 Update

`PATCH /links/:id` accepts only `title` and `note`:

- A key that is present with a string sets the field (trimmed; `""` or
  whitespace-only clears it).
- A key that is present with `null` clears the field.
- A missing key leaves the field unchanged.
- `url`, any unknown field, or an empty body `{}` returns `422`
  (`validation_failed`), and the link is unchanged.

### 4.7 Delete

- Hard delete: the link and its tags are removed for good.
- Afterwards, every operation on that id (get, PATCH, tag operations, repeated
  DELETE) returns `404`.
- Once deleted, the same URL can be saved again (with a new id).

### 4.8 Errors

Every `4xx` and `5xx` response uses one JSON shape. `details` is optional:

```json
{ "error": { "code": "string", "message": "string", "details": { } } }
```

| Status | Code | When |
|---|---|---|
| `400` | `invalid_json` | Body is not valid JSON |
| `404` | `link_not_found` | Link missing, not owned by the caller, or id not a UUID |
| `404` | `tag_not_found` | Removing a tag the link does not have |
| `404` | `route_not_found` | Unknown path |
| `405` | `method_not_allowed` | Known path, wrong method |
| `409` | `duplicate_url` | URL already saved by this owner; `details.existing_id` |
| `413` | `payload_too_large` | Request body over 64 KB |
| `415` | `unsupported_media_type` | Body is not `application/json` |
| `422` | `validation_failed` | Invalid field value, unknown or non-editable field, empty PATCH; `details.field` |
| `422` | `invalid_cursor` | Malformed pagination cursor |
| `500` | `internal_error` | Unexpected failure; never includes a stack trace |
| `503` | `database_unavailable` | `/health` when the database is unreachable |

### 4.9 Operations and security

- **Network exposure:** R1 has no authentication, so it must run only on
  localhost or a private network. The compose file publishes the API port on
  `127.0.0.1` only and does not publish Postgres to the host. No CORS.
- **Configuration:** database credentials and other local settings live in
  `.env` (git-ignored); `.env.example` is committed.
- **Migrations:** Flyway applies schema migrations on startup and seeds the
  default user with a fixed UUID.
- **Health:** `GET /health` checks the app and the database (`SELECT 1`) and
  is used as the compose healthcheck.
- **Logging:** one structured log line per request. An incoming
  `X-Request-Id` header is used (or one is generated) and echoed back in the
  response.

## 5. Acceptance criteria (definition of done for R1)

Release 1 is done when all of the following hold.

**Functional**: each behaviour below is covered by at least one automated
test that runs against a real Postgres (Testcontainers, working with rootless
Podman):

1. Saving a valid link returns `201` with `id`, normalized `url`, `title`,
   `note`, sorted `tags`, `created_at` and `updated_at`, and no `owner`.
2. Saving an invalid URL (not absolute `http`/`https`, empty host, credentials
   included, longer than 2048 characters after normalization) returns `422`.
3. Saving the same URL twice, including variants that differ only in
   scheme/host case, surrounding whitespace or `#fragment`, returns `409` with
   `details.existing_id`; two concurrent identical saves give one `201` and one
   `409`; `https://a.com` and `https://a.com/` are both accepted.
4. Listing returns links newest first, at most `limit` per page, and following
   `next_cursor` visits every link exactly once, also when timestamps are equal
   and when links are saved between pages.
5. Listing with `tag=x` returns only links carrying tag `x`, across pages.
6. Getting an existing link returns `200`; an unknown or non-UUID id returns
   `404 link_not_found`.
7. `PATCH` sets, clears or leaves `title`/`note` as specified in 4.6; sending
   `url`, an unknown field or `{}` returns `422` and the link is unchanged.
8. Tags are normalized, merged, sorted and limited as specified in 4.4; adding
   an existing tag is a no-op success; an invalid tag returns `422`.
9. Removing a tag the link has succeeds (also when the path differs in case);
   removing one it lacks returns `404 tag_not_found`.
10. Deleting returns `204`; afterwards every operation on that id returns
    `404`, and the URL can be saved again.
11. Every error response, including 400, 405, 413, 415 and 500, matches the
    shape and codes in 4.8.
12. Every stored link has the seeded default user as owner (asserted in the
    database).

**Operational**

13. `podman compose up -d --build` from the repo root starts the API and
    Postgres, migrations are applied automatically, and the API answers only on
    `127.0.0.1`. A documented smoke script (start, wait for `/health`, save,
    get, delete, stop) exits 0 on a clean checkout with `.env` copied from
    `.env.example`.

**Documented**

14. `openapi.yaml` describes every endpoint, request, response and error, is
    served at `/openapi.yaml`, and a contract test validates the responses
    recorded by the test suite against it.

## 6. Non-goals for Release 1

| Not in R1 | Planned for |
|---|---|
| Authentication / authorization | R2 auth |
| Fetching page metadata or content | R3 summarizer |
| Summaries and automatic tagging of saved links | R3 summarizer |
| Read/unread state | R4 digest |
| Weekly email digest | R4 digest |
| Text search | R5 web UI |
| Soft delete, trash, undo | R5 web UI, if needed |
| CORS / browser access | R5 web UI |
| Filtering by several tags; choosing the sort order | Not planned |
| Changing a link's URL | Not planned (delete and save again) |
| Removing tracking parameters; deeper URL normalization | Not planned |
| Import/export, browser extension, sharing between users | Not planned |
| CI, a deployed environment, performance targets | Not part of R1's definition of done |

## 7. Open questions

These do not block R1 and belong to later releases:

- **R3:** are tags added by the summarizer distinguishable from tags the user
  added (e.g. a `source` field), and may the user remove them? R1's tag model
  can be extended without breaking clients.

## 8. Decisions

### 2026-12-12: PRD review (`/prd_review links-api`)

The user accepted all reviewer recommendations. Resulting decisions:

- Product wording aligned with `CLAUDE.md`: R3 summarizes **and tags**; R4 is a
  **weekly email** digest. How AI-added tags differ from user tags is left to
  R3 (section 7).
- URLs that include credentials are rejected (`422`).
- A server-set `updated_at` field is added.
- `PATCH` with `url` returns `422`; tag add/remove return `200` with the link.
- Limits: title 500 characters, note 10,000 characters, 20 tags per link,
  request body 64 KB, `limit` 1 to 100 (outside the range returns `422`).
- Errors: optional `details` object; fixed error code catalogue (4.8);
  400/405/413/415/500 handled in the same shape; unknown JSON fields return
  `422`; input is validated before the link is looked up.
- URL edge cases: non-empty host; length checked after normalization; only
  ASCII scheme and host lowercased; trailing slash and port not normalized.
- Tags: ASCII format `^[a-z0-9_-]{1,50}$`; path segment and `?tag=` filter
  normalized; invalid filter returns `422`, unused tag returns an empty list;
  duplicates on save merged; returned sorted; add body `{"tag": "..."}`.
- Responses: UUID ids (non-UUID returns `404`); `owner` not returned; RFC 3339
  UTC timestamps; `title`/`note` always present, `null` when empty.
- PATCH: `null` or `""` clears; missing key leaves unchanged; `{}` returns
  `422`.
- Listing: `{items, next_cursor}` envelope; order `(created_at DESC, id DESC)`;
  malformed cursor returns `422 invalid_cursor`.
- Duplicate rule enforced by a database unique constraint on (owner, url).
- Only links-api writes the links tables; later services use the API.
- Security: API bound to `127.0.0.1`, Postgres not published, no CORS,
  credentials in `.env`.
- Operations: `/health` with database check, request logging, `X-Request-Id`.
- Testing: Testcontainers on rootless Podman; OpenAPI contract test; manual
  compose smoke script. `docker compose` replaced by `podman compose`.
- Implementation stack is fixed by `CLAUDE.md` (Kotlin + Ktor, Postgres,
  Gradle Kotlin DSL) and removed from the open questions.
- Ticket split: 15 tickets, LS-001 to LS-015 (see `docs/tickets.md`).
