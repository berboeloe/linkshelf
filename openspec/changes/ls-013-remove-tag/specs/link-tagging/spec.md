# Spec Delta

## ADDED Requirements

### Requirement: Remove a tag from a link
`DELETE /links/:id/tags/:tag` SHALL URL-decode and normalize the path tag, remove it from the link, set `updated_at`, and return `200` with the updated link.

#### Scenario: Remove an existing tag
- **WHEN** a link has tags `go` and `rust` and the client calls `DELETE /links/{id}/tags/rust`
- **THEN** the response is `200` with `tags` `["go"]` and a later `updated_at`

#### Scenario: Path tag is normalized
- **WHEN** a link has tag `rust` and the client calls `DELETE /links/{id}/tags/Rust`
- **THEN** the response is `200` and `rust` is removed

### Requirement: Remove errors
Removing SHALL return `422` for a path tag that is invalid after normalization, `404 tag_not_found` when the link exists but lacks the tag, and `404 link_not_found` when the link does not exist.

#### Scenario: Tag not on the link
- **WHEN** the client removes `python` from a link that does not have it
- **THEN** the response is `404` with code `tag_not_found`

#### Scenario: Unknown link
- **WHEN** the client removes a valid tag from an id that does not exist
- **THEN** the response is `404` with code `link_not_found`

#### Scenario: Invalid path tag
- **WHEN** the client calls `DELETE /links/{id}/tags/bad%20tag`
- **THEN** the response is `422` with `details.field` `"tag"`

### Requirement: Tag operations on deleted links
After a link is deleted, adding or removing a tag on its id SHALL return `404 link_not_found`.

#### Scenario: Tag operations after delete
- **WHEN** a link is deleted and the client then adds and removes a tag on its id
- **THEN** both responses are `404` with code `link_not_found`
