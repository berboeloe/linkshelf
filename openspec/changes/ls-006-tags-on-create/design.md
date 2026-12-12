# Design

## Context

LS-002 created `link_tags(link_id, tag)` with primary key `(link_id, tag)`;
LS-004 saves links in `LinkService`.

## Goals / Non-Goals

**Goals:**
- One `Tag` type that guarantees validity, reused by add/remove/filter tickets.

**Non-Goals:**
- Adding/removing tags on existing links (LS-012, LS-013), filtering (LS-009).

## Decisions

- **`Tag` value class:** `@JvmInline value class Tag private constructor(val value: String)` with `Tag.parse(raw): Tag` that trims, lowercases with `Locale.ROOT` and checks the regex, throwing `ValidationFailed("tags", ...)`. A value class is a Kotlin wrapper type with no runtime cost; it makes it impossible to pass an unchecked string where a tag is expected.
- **Validation order:** parse and dedupe all tags (keep a sorted set), check the 20 limit, and only then open the transaction. Invalid input never reaches the database.
- **Persistence:** insert the link and its tags in one transaction (`link_tags` batch insert). Load tags with `SELECT tag FROM link_tags WHERE link_id = ? ORDER BY tag`; sorting in SQL keeps responses deterministic.
- **Duplicate URL interaction (LS-005):** when the insert returns no row, no tags are written.

## Risks / Trade-offs

- [Postgres `ORDER BY` uses the database collation, which could sort `_` and `-` differently from Kotlin] → Use `ORDER BY tag COLLATE "C"` (plain byte order) so the order is the same everywhere.
