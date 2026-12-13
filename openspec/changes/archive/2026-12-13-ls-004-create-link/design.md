# Design

## Context

LS-002 provides the `links` table and `DefaultUser.ID`; LS-003 provides
`ApiException`/`ValidationFailed`, strict JSON and the 64 KB limit.

## Goals / Non-Goals

**Goals:**
- URL rules as pure, unit-tested functions reused by later tickets.

**Non-Goals:**
- Duplicate URL handling (LS-005) and tags (LS-006). Until LS-005 lands, a duplicate insert surfaces as a `500`; tests for it belong to LS-005.

## Decisions

- **Layering:** `LinkRoutes` (HTTP) → `LinkService` (validation, normalization) → `LinkRepository` (SQL). Routes stay thin; the service is testable without HTTP.
- **URL handling:** parse with `java.net.URI`. Reject when the scheme is not `http`/`https`, the host is null/empty, or `userInfo` is non-null. Normalize by rebuilding from components: lowercase scheme and host with `Locale.ROOT` (so results don't depend on the machine's language), keep raw path and raw query, drop fragment. Length check runs on the normalized string. Alternative: OkHttp's `HttpUrl` normalizes more aggressively (e.g. adds a trailing `/`), which the PRD forbids.
- **Request model:** `CreateLinkRequest(url: String?, title: String?, note: String?)` as a `@Serializable` data class; `url` nullable so a missing value becomes a clear `422` rather than a serialization error.
- **Response model:** `LinkResponse(id, url, title, note, tags, createdAt, updatedAt)` with `@SerialName` for snake_case and an `Instant` serializer that formats with millisecond precision in UTC.
- **Insert:** `INSERT ... RETURNING *` with `created_at = updated_at = date_trunc('milliseconds', now())`, owner from `DefaultUser.ID` (later from the authenticated user, R2).
- **OpenAPI:** add `POST /links`, `CreateLinkRequest`, `Link` and the `422` response to `openapi.yaml`.

## Risks / Trade-offs

- [`java.net.URI` rejects some real-world URLs with unescaped characters such as spaces] → Those return `422`; acceptable for R1 and covered by a test so the behaviour is explicit.
