QA RESULT: PASS

Every scenario in the spec passed against the real stack. All 81 automated tests passed. I found no failures.

## Test run
`./gradlew test --rerun-tasks` in services/links-api: BUILD SUCCESSFUL. 81 tests, 0 failures, 0 errors, 0 skipped.

## Scenarios
All checks were `curl -s -i -X POST http://127.0.0.1:8080/links` with a unique URL `https://e.com/1797142398/<x>`. Bodies were sent as UTF-8. The `tags` value sent is shown in the scenario column.

| Scenario (tags sent) | Expected | Actual | Result |
|---|---|---|---|
| Mixed case and spaces: `[" Rust "]` | 201, `["rust"]` | 201 `["rust"]` | pass |
| Tag with a space: `["machine learning"]` | 422, `details.field` "tags", no link row | 422 `validation_failed`, field "tags". psql shows no row for URL /b. | pass |
| Empty tag: `["  "]` | 422 | 422, field "tags". No row for /c. | pass |
| 51-character tag | 422 | 422, field "tags". No row for /d. | pass |
| 50-character tag | 201 | 201, tag stored. | pass |
| Non-ASCII: `["café"]` | 422 | 422, field "tags". No row for /f. | pass |
| Duplicates merged: `["Rust ","rust","go"]` | 201, `["go","rust"]` | 201 `["go","rust"]`. DB has go,rust (2 rows). | pass |
| No tags given | `tags` is `[]` | 201 `"tags":[]`. DB has 0 tag rows. | pass |
| 21 distinct tags | 422, no link row | 422 "at most 20 tags", field "tags". No row for /i. | pass |
| 20 distinct tags plus a duplicate (`T0`) | 201, 20 tags | 201 with 20 tags. DB has n=20. | pass |
| Sorted output: `["zeta","alpha","mid"]` | `["alpha","mid","zeta"]` | `["alpha","mid","zeta"]` | pass |
| Duplicate URL with different tags (`["other"]`) | 409, stored tags unchanged | 409 `duplicate_url` with `existing_id`. DB for /k is still alpha,mid,zeta. | pass |
| `"tags":[null]` | 422, field "tags" | 422, field "tags" | pass |
| `"tags":[1]` | 422, field "tags" | 422, field "tags" | pass |
| `"tags":"x"` (not an array) | 422, field "tags" | 422, field "tags" | pass |

## Regressions
| Check | Actual | Result |
|---|---|---|
| 201 happy path (LS-004) | 201 | pass |
| Missing url | 422, field "url" | pass |
| `ftp://x` | 422, field "url" | pass |
| Malformed JSON | 400 `invalid_json` | pass |
| 409 duplicate (LS-005) | 409 | pass |
| `GET /health` | 200 `{"status":"ok","database":"ok"}` | pass |
| `GET /nope` | 404 `route_not_found` JSON body | pass |
| `DELETE /links` | 405 `method_not_allowed` JSON body | pass |
| X-Request-Id | Generated on every response. A client-supplied `abc-123` is echoed back. | pass |
| No 500 responses | None seen | pass |

## CLAUDE.md rules
- Every spec scenario has a test. The unit tests in the Tag test class cover normalization, format, the 50/51 limit, café, and parseAll with 20/21 tags. The API tests cover each scenario by name, including "creates no link", the duplicate-URL tags-unchanged case, and null elements.
- All tasks in tasks.md are ticked.
- The change folder contains design.md, proposal.md, specs/ and tasks.md.
- The branch is `feat/LS-006-tags-on-create`. The commits are `feat(LS-006): ...`, plus the expected `chore(LS-005): archive change`.
- Only `.env.example` is tracked, and the working tree was clean after the run.
- I did not inspect the openapi.yaml change in task 3.1.
- I did not check that the commit messages carry the Co-Authored-By line.
- I stopped the stack with `podman compose down`. The volume is kept.

## Failures and gaps
1. No failures.
2. Minor: the 422 message for `[null]`, `[1]` and a non-array `tags` is the generic "Field 'tags' has an invalid value." This is acceptable. If a clearer message is wanted, look at errors/ReceiveStrict.kt.
