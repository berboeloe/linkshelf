# Spec Delta

## ADDED Requirements

### Requirement: Delete a link
`DELETE /links/:id` SHALL permanently remove the link and all its tags and return `204` with an empty body.

#### Scenario: Delete an existing link
- **WHEN** a link with tags is deleted
- **THEN** the response is `204` with an empty body and no tag rows remain for that link

#### Scenario: Delete an unknown link
- **WHEN** the client deletes an id that does not exist
- **THEN** the response is `404` with code `link_not_found`

### Requirement: Deleted links are gone
After a link is deleted, every operation on its id SHALL return `404 link_not_found`, and the same URL SHALL be savable again with a new id.

#### Scenario: Operations after delete
- **WHEN** a link is deleted and the client then calls `GET`, `PATCH` and `DELETE` on its id
- **THEN** each response is `404` with code `link_not_found`

#### Scenario: Save the URL again
- **WHEN** a link is deleted and its URL is saved again
- **THEN** the response is `201` with a different `id`
