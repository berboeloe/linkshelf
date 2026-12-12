# Spec Delta

## ADDED Requirements

### Requirement: Filter by tag
`GET /links` SHALL accept an optional `tag` parameter, normalized and validated by the tag rules, and return only links that carry that tag, in the usual order.

#### Scenario: Matching links only
- **WHEN** links tagged `rust`, `go` and `rust`+`go` exist and the client calls `GET /links?tag=rust`
- **THEN** only the two links tagged `rust` are returned, newest first

#### Scenario: Filter is normalized
- **WHEN** the client calls `GET /links?tag=%20Rust`
- **THEN** the result is the same as for `tag=rust`

#### Scenario: Unused tag
- **WHEN** the client filters by a valid tag that no link carries
- **THEN** the response is `200` with `{"items": [], "next_cursor": null}`

#### Scenario: Invalid filter
- **WHEN** the client calls `GET /links?tag=bad%20tag`
- **THEN** the response is `422` with `details.field` `"tag"`

### Requirement: Filtered pagination
Pagination SHALL work with the tag filter: following `next_cursor` with the same `tag` SHALL visit every matching link exactly once.

#### Scenario: Paging a filtered list
- **WHEN** 25 of 40 links are tagged `rust` and the client walks `GET /links?tag=rust&limit=10`
- **THEN** the pages contain 10, 10 and 5 links, all tagged `rust`, each exactly once
