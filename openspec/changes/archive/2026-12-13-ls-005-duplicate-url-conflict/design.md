# Design

## Context

LS-002 created the unique constraint `(owner_id, url)`; LS-004 inserts with
`INSERT ... RETURNING`.

## Goals / Non-Goals

**Goals:**
- Correct under concurrency without application-level locking.

**Non-Goals:**
- Same URL across different owners (allowed; only testable once R2 adds users, but the constraint already includes `owner_id`).

## Decisions

- **`INSERT ... ON CONFLICT (owner_id, url) DO NOTHING RETURNING *`.** If a row comes back, it is new (`201`). If none comes back, `SELECT id FROM links WHERE owner_id = ? AND url = ?` and throw `Conflict("duplicate_url", details = {existing_id})`. The database decides atomically, so no race. Alternative: check-then-insert in the app, which races; or catching SQLSTATE `23505` (unique violation), which works but uses exceptions for a normal case.
- **Edge case:** the existing row could be deleted between the failed insert and the select (after LS-011). Then retry the insert once.
- **OpenAPI:** add the `409` response with `details.existing_id` to `POST /links`.

## Risks / Trade-offs

- [Concurrency test is flaky if both requests do not overlap] → Use a `CountDownLatch` (a thread start gate) to release both requests together and repeat the test several times.
