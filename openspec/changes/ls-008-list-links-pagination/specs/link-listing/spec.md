# Spec Delta

## Purpose

Lets a user browse their saved links newest first, page by page, with results that stay consistent while links are added or removed.

## ADDED Requirements

### Requirement: List envelope
`GET /links` SHALL return `200` with `{"items": [link, ...], "next_cursor": string or null}`, where each item has the same shape as a single-link response.

#### Scenario: Empty shelf
- **WHEN** the user has no links and calls `GET /links`
- **THEN** the response is `200` with `{"items": [], "next_cursor": null}`

### Requirement: Newest first with stable order
Items SHALL be ordered by `created_at` descending and then by `id` descending.

#### Scenario: Newest first
- **WHEN** links A, B and C are saved in that order and the list is requested
- **THEN** the items are C, B, A

#### Scenario: Equal timestamps
- **WHEN** several links have the same `created_at`
- **THEN** they are ordered by `id` descending and the order is the same on every request

### Requirement: Cursor pagination
The list SHALL return at most `limit` items (default 20) and a `next_cursor` when more items exist; requesting with that cursor SHALL return the following items, and `next_cursor` SHALL be `null` on the last page.

#### Scenario: Walk all pages
- **WHEN** the user has 45 links and follows `next_cursor` with the default limit
- **THEN** the pages contain 20, 20 and 5 items, every link appears exactly once, and the last `next_cursor` is `null`

#### Scenario: Exact multiple of the limit
- **WHEN** the user has 40 links and follows `next_cursor` with the default limit
- **THEN** there are exactly two pages and the second has `next_cursor` `null`

#### Scenario: Equal timestamps across a page boundary
- **WHEN** 25 links share the same `created_at` and the list is walked with `limit=10`
- **THEN** every link appears exactly once

#### Scenario: Link saved while paging
- **WHEN** a new link is saved after page 1 was fetched and page 2 is then fetched with page 1's cursor
- **THEN** page 2 contains no link from page 1 and does not contain the new link

#### Scenario: Link deleted while paging
- **WHEN** a link on page 1 is deleted after page 1 was fetched
- **THEN** page 2 contains exactly the links it would have contained otherwise

### Requirement: Pagination parameters validated
`limit` SHALL be an integer from 1 to 100, otherwise `422 validation_failed` with `details.field` `"limit"`; a malformed or tampered `cursor` SHALL return `422 invalid_cursor`.

#### Scenario: Limit out of range
- **WHEN** a client calls `GET /links?limit=0`, `?limit=101` or `?limit=abc`
- **THEN** each response is `422` with `details.field` `"limit"`

#### Scenario: Limit at the bounds
- **WHEN** a client calls `GET /links?limit=1` and `GET /links?limit=100`
- **THEN** both responses are `200`

#### Scenario: Garbage cursor
- **WHEN** a client calls `GET /links?cursor=not-a-cursor`
- **THEN** the response is `422` with code `invalid_cursor`
