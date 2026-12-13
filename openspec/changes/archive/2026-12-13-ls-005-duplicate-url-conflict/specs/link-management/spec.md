# Spec Delta

## ADDED Requirements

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
