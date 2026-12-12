# Spec Delta

## ADDED Requirements

### Requirement: Update title and note
`PATCH /links/:id` SHALL update only the fields present in the body: a string sets the field (trimmed, with the same length limits as on save, empty or whitespace-only meaning `null`), `null` clears it, and a missing key leaves it unchanged; the response SHALL be `200` with the updated link.

#### Scenario: Change only the title
- **WHEN** a link has title `"Old"` and note `"keep"` and the client sends `{"title": "New"}`
- **THEN** the response is `200` with title `"New"` and note `"keep"`

#### Scenario: Clear the note with null
- **WHEN** the client sends `{"note": null}`
- **THEN** the response has note `null`

#### Scenario: Clear the title with an empty string
- **WHEN** the client sends `{"title": "  "}`
- **THEN** the response has title `null`

#### Scenario: Title too long
- **WHEN** the client sends a `title` of 501 characters
- **THEN** the response is `422` with `details.field` `"title"` and the link is unchanged

#### Scenario: Unknown link
- **WHEN** the client patches an id that does not exist
- **THEN** the response is `404` with code `link_not_found`

### Requirement: Update timestamp
A successful update SHALL set `updated_at` to the time of the update and SHALL leave `created_at` unchanged.

#### Scenario: updated_at moves forward
- **WHEN** a link is updated
- **THEN** `updated_at` is later than before and `created_at` is unchanged

### Requirement: URL and other fields are not editable
A PATCH body containing `url`, any field other than `title` and `note`, or no fields at all SHALL be rejected with `422 validation_failed`, and the link SHALL be unchanged.

#### Scenario: Attempt to change the URL
- **WHEN** the client sends `{"url": "https://other.example/"}`
- **THEN** the response is `422` with `details.field` `"url"` and a following `GET` shows the original link

#### Scenario: Unknown field
- **WHEN** the client sends `{"title": "x", "foo": 1}`
- **THEN** the response is `422` with `details.field` `"foo"` and the title is unchanged

#### Scenario: Empty body
- **WHEN** the client sends `{}`
- **THEN** the response is `422`
