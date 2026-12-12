# LinkShelf: Product Requirements Document

| | |
|---|---|
| Status | Draft |
| Scope of this document | Release 1 (links-api) in detail; later releases in outline |
| Last updated | 2026-12-12 |

## 1. Overview

LinkShelf is a service for saving links to read later. Users save links,
organize them with tags, and come back to them. Later releases add
authentication, automatic summaries, a periodic digest and a web UI.

Release 1 delivers only the foundation: **links-api**, an HTTP API backed by
Postgres for saving, listing, getting, updating, tagging and deleting links.

## 2. Users

- LinkShelf is meant for **multiple users**. Each link belongs to exactly one
  owner.
- Release 1 has **no authentication**. Every request acts as one seeded
  **default user**, and every link is stored with that user as its owner.
- When authentication arrives (release 2), the owner comes from the
  authenticated caller instead. Existing data and queries do not change.

## 3. Release plan

```
  R1 links-api --> R2 auth --> R3 summarizer --> R4 digest --> R5 web UI
```

| Release | Name | Summary |
|---|---|---|
| R1 | links-api | Save, list, get, update, tag and delete links. Postgres. No auth. |
| R2 | auth | Authenticated users. The owner is the caller instead of the default user. |
| R3 | summarizer | Fetch page content and metadata; produce summaries of saved links. |
| R4 | digest | Periodic digest of saved links; introduces read/unread state. |
| R5 | web UI | Browser interface over the API; text search; possibly trash/undo. |

Only R1 is specified in this document. R2 to R5 are listed so that R1 does not
block them.

## 4. Release 1: links-api

### 4.1 Link

| Field | Type | Required | Set by | Notes |
|---|---|---|---|---|
| `id` | identifier | yes | server | Stable, opaque to clients. |
| `owner` | user reference | yes | server | The default user in R1. Not exposed for editing. |
| `url` | string | yes | client | Validated and normalized (4.3). Cannot be changed after creation. |
| `title` | string | no | client | Not fetched from the page in R1. |
| `note` | string | no | client | Free text; the user's own note. |
| `tags` | list of strings | no | client | Rules in 4.4. |
| `created_at` | timestamp | yes | server | Set on creation. |

The server stores only what the client sends. **Release 1 makes no outbound
HTTP requests** (no metadata or content fetching).

### 4.2 Endpoints

| Method | Path | Purpose | Success |
|---|---|---|---|
| `POST` | `/links` | Save a link (`url`, optional `title`, `note`, `tags`) | `201` with the link |
| `GET` | `/links` | List links | `200` with a page of links |
| `GET` | `/links/:id` | Get one link | `200` with the link |
| `PATCH` | `/links/:id` | Update `title` and/or `note` | `200` with the link |
| `DELETE` | `/links/:id` | Delete a link | `204` |
| `POST` | `/links/:id/tags` | Add one tag | `200` with the link |
| `DELETE` | `/links/:id/tags/:tag` | Remove one tag | `200` with the link |

All operations apply only to links owned by the current user (the default user
in R1). A link owned by someone else is treated as not found.

### 4.3 URLs and duplicates

- **Validation:** `url` must be an absolute `http` or `https` URL of at most
  2048 characters. Anything else is rejected with `422`.
- **Normalization** (applied before storing and before the duplicate check):
  trim surrounding whitespace, lowercase the scheme and host, and drop the
  `#fragment`. No other rewriting (e.g. tracking parameters are kept).
- **Uniqueness:** an owner can hold a given normalized URL only once. Saving
  a URL the owner already has returns `409 Conflict` and includes the existing
  link's `id`. Different owners can save the same URL.
- **The URL cannot be changed.** `PATCH` accepts only `title` and `note`; to
  fix a wrong URL, delete the link and save it again.

### 4.4 Tags

- Tags are plain strings attached to a link. There is no separate tag catalog
  to manage.
- **Normalization:** trimmed and lowercased (`"Rust "` becomes `rust`).
- **Allowed format:** letters, digits, `-` and `_`; 1 to 50 characters; no
  spaces. Invalid tags are rejected with `422`.
- **Adding** a tag the link already has succeeds and changes nothing.
- **Removing** a tag the link does not have returns `404`.
- Tags may also be supplied when saving a link (`POST /links`); the same rules
  apply.

### 4.5 Listing

- Sorted by `created_at`, newest first. The order cannot be changed.
- **Cursor pagination:** `limit` (default 20, maximum 100) and an opaque
  `cursor` for the next page. Saving new links does not shift items between
  pages already being read.
- **Tag filter:** optional `tag` parameter, a single tag. Filtering by several
  tags is not supported.
- No text search.

### 4.6 Delete

- Hard delete: the link and its tags are removed for good.
- After deletion, `GET`, `PATCH`, tag operations and a repeated `DELETE` on
  that id return `404`.
- Once deleted, the same URL can be saved again.

### 4.7 Errors

Every `4xx` and `5xx` response uses one JSON shape:

```json
{ "error": { "code": "string", "message": "string" } }
```

| Status | When |
|---|---|
| `404` | Link not found (or not owned by the caller); tag not on the link |
| `409` | Duplicate URL for this owner (response includes the existing link's `id`) |
| `422` | Invalid input: URL, tag, pagination parameters, unknown or non-editable fields |

## 5. Acceptance criteria (definition of done for R1)

Release 1 is done when all of the following hold.

**Functional**: each behaviour below is covered by at least one automated
test that runs against a real Postgres database:

1. Saving a valid link returns `201` with `id`, normalized `url`, `title`,
   `note`, `tags` and `created_at`.
2. Saving a URL that is not absolute `http`/`https`, or is longer than 2048
   characters, returns `422`.
3. Saving the same URL twice (including variants that differ only in
   scheme/host case, surrounding whitespace or `#fragment`) returns `409`
   with the existing link's `id`.
4. Listing returns links newest first, at most `limit` per page (default 20,
   maximum 100), and following the cursor visits every link exactly once.
5. Listing with `tag=x` returns only links carrying tag `x`.
6. Getting an existing link returns `200`; an unknown id returns `404`.
7. `PATCH` changes `title` and/or `note`; an attempt to change `url` is
   rejected with `422` and the link is unchanged.
8. Adding a tag normalizes it; adding it again is a no-op success; an invalid
   tag returns `422`.
9. Removing a tag the link has succeeds; removing one it lacks returns `404`.
10. Deleting returns `204`; afterwards every operation on that id returns
    `404`, and the URL can be saved again.
11. All error responses match the error shape in 4.7.

**Operational**

12. A single command (e.g. `docker compose up`) starts the API and Postgres,
    with database migrations applied automatically.
13. All links are stored with the seeded default user as owner.

**Documented**

14. An OpenAPI spec describes every endpoint, request, response and error,
    and matches the implementation.

## 6. Non-goals for Release 1

| Not in R1 | Planned for |
|---|---|
| Authentication / authorization | R2 auth |
| Fetching page metadata or content | R3 summarizer |
| Summaries of saved links | R3 summarizer |
| Read/unread state | R4 digest |
| Periodic digest (e.g. email) | R4 digest |
| Text search | R5 web UI |
| Soft delete, trash, undo | R5 web UI, if needed |
| Filtering by several tags; choosing the sort order | Not planned |
| Changing a link's URL | Not planned (delete and save again) |
| Removing tracking parameters; deeper URL normalization | Not planned |
| Import/export, browser extension, sharing between users | Not planned |
| CI, a deployed environment, performance targets | Not part of R1's definition of done |

## 7. Open questions

These were not decided during discovery and should be settled in the R1
design:

- Maximum lengths for `title` and `note`.
- Maximum number of tags per link.
- Whether a `limit` above 100 is rejected (`422`) or clamped to 100.
- Implementation language and framework.
