---
form: 1
title: "The export folder lacks the files that nodes name by a relative path"
from: 20270101-an-architect-opens-in-2a2e-r07
at: 2027-01-02T13:33:31.799Z
why: found-on-the-way
---
The export writes a relative `detailed-architecture` as it was (the official `calm-3`, `calm-4` and `calm-5` name `calm-hub-detail.architecture.json` or `calm-hub-5-detail.architecture.json`) and does not put that file beside the export, and no warning says so. The official tool accepts the export when run from a folder that holds the file, and reports `Could not load detailed-architecture` when run from one that does not. An architect who runs it from the export folder would meet that error until they copy the files there (supposed from the runs from other folders, not run from the export folder itself).
