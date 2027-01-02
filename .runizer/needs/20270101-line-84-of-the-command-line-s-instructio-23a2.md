---
form: 1
title: "Line 84 of the command line's instruction file must be corrected before the next run"
from: 20270101-an-architect-opens-in-2a2e-r05
at: 2027-01-02T13:33:31.586Z
why: found-on-the-way
---
Line 84 of `src/main/java/io/morin/archicode/CLAUDE.md` still announces that `CalmTimelineMapper` refuses a node that moves or comes back. This run leaves it: it is corrected by hand after the run, and must be before the next run of the wave reads it. Line 94 of the same file also says that `metadata` holds `replaces` as written, which FR22 changes for an entry that names the same node of an imported workspace: correct it at the same time.
