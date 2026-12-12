# Tickets

Release 1 (links-api), from the PRD review on 2026-12-12 (`docs/prd.md`, section 8).
Each ticket has an OpenSpec change folder; its spec scenarios are the acceptance criteria.
Branch per ticket: `feat/LS-NNN-<slug>`.

| ID | Title | Change folder | Depends on | Status |
|---|---|---|---|---|
| LS-001 | Gradle/Ktor skeleton with health check and compose | `openspec/changes/ls-001-links-api-scaffold/` | - | done |
| LS-002 | Flyway schema, default user seed, Testcontainers on Podman | `openspec/changes/ls-002-db-migrations-default-user/` | LS-001 | in review |
| LS-003 | One error shape for every 4xx/5xx, request id, logging | `openspec/changes/ls-003-error-handling/` | LS-001 | in review |
| LS-004 | POST /links with URL validation and normalization | `openspec/changes/ls-004-create-link/` | LS-002, LS-003 | todo |
| LS-005 | 409 on duplicate URL with the existing id | `openspec/changes/ls-005-duplicate-url-conflict/` | LS-004 | todo |
| LS-006 | Tag rules and tags in POST /links | `openspec/changes/ls-006-tags-on-create/` | LS-004 | todo |
| LS-007 | GET /links/:id | `openspec/changes/ls-007-get-link/` | LS-004 | todo |
| LS-008 | GET /links with keyset cursor pagination | `openspec/changes/ls-008-list-links-pagination/` | LS-007 | todo |
| LS-009 | GET /links?tag= filter | `openspec/changes/ls-009-list-tag-filter/` | LS-006, LS-008 | todo |
| LS-010 | PATCH /links/:id for title and note | `openspec/changes/ls-010-patch-link/` | LS-007 | todo |
| LS-011 | DELETE /links/:id (hard delete) | `openspec/changes/ls-011-delete-link/` | LS-005, LS-007, LS-010 | todo |
| LS-012 | POST /links/:id/tags | `openspec/changes/ls-012-add-tag/` | LS-006, LS-007 | todo |
| LS-013 | DELETE /links/:id/tags/:tag | `openspec/changes/ls-013-remove-tag/` | LS-011, LS-012 | todo |
| LS-014 | Serve and verify the OpenAPI contract | `openspec/changes/ls-014-openapi-contract/` | LS-003 to LS-013 | todo |
| LS-015 | End-to-end compose smoke check | `openspec/changes/ls-015-r1-compose-smoke/` | LS-011, LS-014 | todo |

Can run in parallel: LS-002 and LS-003; LS-005, LS-006 and LS-007; LS-010 and LS-012 (once their dependencies are done).
