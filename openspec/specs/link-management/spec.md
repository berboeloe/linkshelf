# link-management Specification

## Purpose

Lets a user save links to their shelf and later read, update and delete them, with consistent URL rules and per-owner isolation.

## Requirements

### Requirement: Save a link
`POST /links` with a valid body SHALL store the link and return `201` with the stored link: `id` (UUID), `url`, `title`, `note`, `tags`, `created_at` and `updated_at`.

#### Scenario: Minimal valid save
- **WHEN** a client posts `{"url": "https://example.com/a"}`
- **THEN** the response is `201` with a UUID `id`, `url` `"https://example.com/a"`, `title` `null`, `note` `null`, `tags` `[]`, and `created_at` equal to `updated_at`

#### Scenario: Save with title and note
- **WHEN** a client posts `{"url": "https://example.com/b", "title": " Hello ", "note": "read later"}`
- **THEN** the response is `201` with `title` `"Hello"` and `note` `"read later"`

### Requirement: Timestamp format
Timestamps in link responses SHALL be RFC 3339 strings in UTC with millisecond precision.

#### Scenario: Timestamp shape
- **WHEN** a link is saved
- **THEN** `created_at` matches `YYYY-MM-DDTHH:MM:SS.sssZ`

### Requirement: Owner assigned and hidden
Every saved link SHALL be owned by the current user (the seeded default user in R1), and link responses SHALL NOT include an owner field.

#### Scenario: Default user owns the link
- **WHEN** a link is saved
- **THEN** the stored row's owner is the default user id and the response has no `owner` field

### Requirement: URL validation
The `url` SHALL be an absolute `http` or `https` URL with a non-empty host and no user credentials, at most 2048 characters after normalization; otherwise the request SHALL fail with `422 validation_failed` and `details.field` `"url"`.

#### Scenario: Missing url
- **WHEN** a client posts `{}`
- **THEN** the response is `422` with `details.field` `"url"`

#### Scenario: Unsupported scheme
- **WHEN** a client posts `{"url": "ftp://example.com/file"}`
- **THEN** the response is `422` with `details.field` `"url"`

#### Scenario: Relative URL
- **WHEN** a client posts `{"url": "/just/a/path"}`
- **THEN** the response is `422`

#### Scenario: Empty host
- **WHEN** a client posts `{"url": "https:///path"}`
- **THEN** the response is `422`

#### Scenario: Credentials in URL
- **WHEN** a client posts `{"url": "https://user:pass@example.com/"}`
- **THEN** the response is `422`

#### Scenario: URL too long
- **WHEN** a client posts a URL that is 2049 characters long after normalization
- **THEN** the response is `422`, and a 2048-character URL is accepted

### Requirement: URL normalization
Before storing, the service SHALL trim surrounding whitespace, lowercase the scheme and host, and remove the fragment, and SHALL keep the path, query, port and trailing slash unchanged.

#### Scenario: Normalized on save
- **WHEN** a client posts `{"url": "  HTTPS://Example.COM/a#frag "}`
- **THEN** the stored and returned `url` is `"https://example.com/a"`

#### Scenario: Path and query keep their case
- **WHEN** a client posts `{"url": "https://example.com/Path?Q=1"}`
- **THEN** the returned `url` is `"https://example.com/Path?Q=1"`

### Requirement: Title and note limits
`title` and `note` SHALL be trimmed, stored as `null` when empty or whitespace-only, and rejected with `422` when longer than 500 and 10,000 characters respectively after trimming.

#### Scenario: Empty title stored as null
- **WHEN** a client posts `{"url": "https://example.com/c", "title": "   "}`
- **THEN** the response has `title` `null`

#### Scenario: Title too long
- **WHEN** a client posts a `title` of 501 characters
- **THEN** the response is `422` with `details.field` `"title"`

#### Scenario: Note too long
- **WHEN** a client posts a `note` of 10,001 characters
- **THEN** the response is `422` with `details.field` `"note"`

### Requirement: One link per URL per owner
An owner SHALL hold a given normalized URL at most once; saving it again SHALL return `409` with code `duplicate_url` and `details.existing_id` set to the existing link's id, and SHALL NOT change the existing link.

#### Scenario: Exact duplicate
- **WHEN** a client saves `https://example.com/a` twice
- **THEN** the second response is `409` with code `duplicate_url` and `details.existing_id` equal to the first link's `id`

#### Scenario: Variant of an existing URL
- **WHEN** `https://example.com/a` is saved and then `" HTTPS://EXAMPLE.com/a#top"` is saved
- **THEN** the second response is `409`

#### Scenario: Existing link unchanged
- **WHEN** a duplicate save includes a different `title`
- **THEN** a following `GET` of the existing link still returns the original `title`

#### Scenario: Trailing slash is a different URL
- **WHEN** `https://a.com` and then `https://a.com/` are saved
- **THEN** both responses are `201`

### Requirement: Duplicate rule holds under concurrency
Concurrent saves of the same normalized URL by the same owner SHALL result in exactly one stored link.

#### Scenario: Two simultaneous saves
- **WHEN** two identical saves are sent at the same time
- **THEN** one response is `201`, the other is `409` with the first link's id, and exactly one row exists
