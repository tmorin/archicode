---
form: 1
title: "The official tool reports an error on the export of a document that names a detail file"
from: 20270101-an-architect-opens-in-2a2e-r07
at: 2027-01-02T13:33:31.824Z
why: found-on-the-way
---
The export writes no detail file and gives no warning about it. Seen with the official `calm-3.json`: imported and exported, the export folder holds only `architecture.json` and `.archicode-calm.json`, and the official tool, run where no detail file is, reports `Could not load detailed-architecture 'calm-hub-detail.architecture.json'`. An architect can take this for a faulty export. A sentence in the manual, or a `warning:` line, could say that the named files must be put beside the export.
