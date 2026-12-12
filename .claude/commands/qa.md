---
description: Run the independent QA agent on a ticket and save its report
argument-hint: "<ticket id, e.g. LS-001>"
---
Use the `qa-engineer` subagent to test ticket $ARGUMENTS.
Save its report verbatim to `qa-report.md` in that ticket's change folder (`openspec/changes/<id lowercase>-*/`).
Show me the first line and the failures. Do not fix anything.
