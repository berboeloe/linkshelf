---
description: Review docs/prd.md, ask about gaps, then split it into LS-NNN tickets as OpenSpec changes
argument-hint: "[optional focus, e.g. a PRD section]"
---
Goal: turn `docs/prd.md` into reviewed, numbered tickets. Focus (optional): $ARGUMENTS

Phase 1, review:
1. Check `docs/prd.md` exists. If not, stop and tell me to write it first (`/openspec-explore` can help).
2. Use the `prd-reviewer` subagent to review the PRD.
3. Show me its "Gaps and questions" list and its "Proposed tickets" list.
4. STOP and wait for my answers. Do not create anything yet.

Phase 2, after I answer:
5. Update `docs/prd.md` with my answers (add a "Decisions" section with the date).
6. Adjust the ticket list to my answers and show the final list. Wait for me to say "go".
7. For each ticket, in order, create an OpenSpec change named `ls-NNN-<slug>` (lowercase) by following the
   `openspec-propose` skill workflow: proposal.md, specs with WHEN/THEN scenarios, design.md, tasks.md.
   The scenarios in the spec are the ticket's acceptance criteria. Do not write any code.
8. Run `openspec validate --all` and fix any problems in the files you created.
9. Write or update `docs/tickets.md`: a table of ID | title | change folder | depends on | status (todo).
10. Commit on a branch `docs/prd-tickets` with message `docs: PRD review and tickets LS-xxx..LS-yyy`
    and tell me to review and merge it.
