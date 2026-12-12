# Spec Delta

## ADDED Requirements

### Requirement: Add a tag to a link
`POST /links/:id/tags` with body `{"tag": string}` SHALL normalize and validate the tag, attach it to the link, and return `200` with the updated link.

#### Scenario: Add a new tag
- **WHEN** the client posts `{"tag": " Kotlin"}` to an existing link without that tag
- **THEN** the response is `200` and the link's `tags` include `"kotlin"`

#### Scenario: Invalid tag
- **WHEN** the client posts `{"tag": "bad tag"}`
- **THEN** the response is `422` with `details.field` `"tag"` and the tags are unchanged

#### Scenario: Missing tag field
- **WHEN** the client posts `{}`
- **THEN** the response is `422` with `details.field` `"tag"`

#### Scenario: Unknown link
- **WHEN** the client adds a valid tag to an id that does not exist
- **THEN** the response is `404` with code `link_not_found`

#### Scenario: Invalid tag on unknown link
- **WHEN** the client posts `{"tag": "bad tag"}` to an id that does not exist
- **THEN** the response is `422`, because input is validated before the link is looked up

### Requirement: Adding is idempotent
Adding a tag the link already has SHALL return `200` with the link and SHALL change neither the tags nor `updated_at`.

#### Scenario: Add the same tag twice
- **WHEN** the client adds `rust` to a link that already has `rust`
- **THEN** the response is `200`, `tags` are unchanged and `updated_at` is unchanged

### Requirement: Tag limit on add
Adding a new tag to a link that already has 20 tags SHALL return `422` and leave the tags unchanged; adding one of its existing tags SHALL still succeed.

#### Scenario: Twenty-first tag
- **WHEN** a link has 20 tags and the client adds a new tag
- **THEN** the response is `422` and the link still has 20 tags

#### Scenario: Existing tag at the limit
- **WHEN** a link has 20 tags and the client adds one of them again
- **THEN** the response is `200`

### Requirement: Tag change updates the timestamp
Adding a tag the link did not have SHALL set the link's `updated_at` to the time of the change.

#### Scenario: updated_at moves forward on add
- **WHEN** a new tag is added to a link
- **THEN** the link's `updated_at` is later than before
