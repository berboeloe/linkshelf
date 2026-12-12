# Spec Delta

## ADDED Requirements

### Requirement: Get a link
`GET /links/:id` SHALL return `200` with the link in the same shape as the save response, including its sorted tags.

#### Scenario: Existing link
- **WHEN** a link is saved and then fetched by its `id`
- **THEN** the response is `200` and the body equals the save response

### Requirement: Unknown links are not found
A request for a link id that does not exist, is not a valid UUID, or belongs to another owner SHALL return `404` with code `link_not_found`.

#### Scenario: Unknown UUID
- **WHEN** a client calls `GET /links/{random UUID}`
- **THEN** the response is `404` with code `link_not_found`

#### Scenario: Not a UUID
- **WHEN** a client calls `GET /links/not-a-uuid`
- **THEN** the response is `404` with code `link_not_found`

#### Scenario: Another owner's link
- **WHEN** a link owned by a different user exists and the current user requests it
- **THEN** the response is `404` with code `link_not_found`
