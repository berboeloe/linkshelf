---
description: Build one ticket end to end (branch, tests first, implement, QA)
argument-hint: "<ticket id, e.g. LS-001>"
---
Build ticket $ARGUMENTS.

1. Make sure the working tree is clean, then `git switch main && git pull`.
2. Normalise the ID (e.g. `ls-1` -> `LS-001`). Find `openspec/changes/<id lowercase>-*/`. If it does not exist,
   stop and say so. Create the branch `feat/<ID>-<slug>` (slug from the folder name).
   Housekeeping: every other ticket marked `in review` in `docs/tickets.md` is already merged (it is on main).
   For each one, run `openspec archive <change-name> --yes`, set its status to `done`, and commit as
   `chore(<that ID>): archive change`. Then check `docs/tickets.md`: if a dependency of this ticket is not
   done, stop and tell me.
3. Read the change's proposal.md, design.md, tasks.md and every spec. Summarise in 5 lines what you will build,
   and list the scenarios you will cover with tests.
4. Tests first: write tests for every WHEN/THEN scenario. Run them and confirm they fail for the right reason.
5. Implement by following the `openspec-apply-change` skill for this change, ticking tasks in tasks.md as you go.
   Explain any new Kotlin, Gradle or container concept in one or two plain sentences when you first use it.
6. Run the full test suite for the affected service until green.
7. Commit with `feat(<ID>): <summary>` (several small commits are fine).
8. Use the `qa-engineer` subagent with the ticket ID. Save its report verbatim to `qa-report.md` in the change
   folder and commit it.
9. If QA failed: fix the failures, rerun the tests, and run QA again. At most 2 fix rounds; if it still fails,
   stop and show me the report.
10. When QA passes: update the ticket's status in `docs/tickets.md` to `in review`, commit, push the branch with
    `git push -u origin HEAD`, and print the GitHub link to open a PR:
    https://github.com/berboeloe/linkshelf/compare/<branch>?expand=1
    Remind me that after merging I run `/openspec-archive-change <change name>` on main.
