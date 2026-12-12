# Spec Delta

## Purpose

Lets users label their links with short, normalized tags so they can be organized and filtered, with one consistent set of rules wherever a tag is accepted.

## ADDED Requirements

### Requirement: Tag normalization
Every tag the API accepts SHALL be trimmed and lowercased before it is validated, stored or compared.

#### Scenario: Mixed case and spaces
- **WHEN** a link is saved with `tags` `[" Rust "]`
- **THEN** the returned `tags` are `["rust"]`

### Requirement: Tag format
After normalization a tag SHALL match `^[a-z0-9_-]{1,50}$`; otherwise the request SHALL fail with `422 validation_failed` and `details.field` `"tags"`.

#### Scenario: Tag with a space
- **WHEN** a link is saved with `tags` `["machine learning"]`
- **THEN** the response is `422` and no link is created

#### Scenario: Empty tag
- **WHEN** a link is saved with `tags` `["  "]`
- **THEN** the response is `422`

#### Scenario: Tag too long
- **WHEN** a link is saved with a 51-character tag
- **THEN** the response is `422`, and a 50-character tag is accepted

#### Scenario: Non-ASCII letters
- **WHEN** a link is saved with `tags` `["café"]`
- **THEN** the response is `422`

### Requirement: Tags on save
`POST /links` SHALL accept an optional `tags` array; normalized duplicates SHALL be merged without error.

#### Scenario: Duplicates merged
- **WHEN** a link is saved with `tags` `["Rust ", "rust", "go"]`
- **THEN** the response is `201` with `tags` `["go", "rust"]`

#### Scenario: No tags given
- **WHEN** a link is saved without `tags`
- **THEN** the response has `tags` `[]`

### Requirement: Tag limit
A link SHALL carry at most 20 distinct tags; a request that would exceed this SHALL fail with `422`.

#### Scenario: Too many tags on save
- **WHEN** a link is saved with 21 distinct tags
- **THEN** the response is `422` and no link is created

#### Scenario: Limit counts distinct tags
- **WHEN** a link is saved with 20 distinct tags plus one duplicate
- **THEN** the response is `201` with 20 tags

### Requirement: Sorted tags in responses
Every link response SHALL list its tags sorted alphabetically.

#### Scenario: Sorted output
- **WHEN** a link is saved with `tags` `["zeta", "alpha", "mid"]`
- **THEN** the returned `tags` are `["alpha", "mid", "zeta"]`
