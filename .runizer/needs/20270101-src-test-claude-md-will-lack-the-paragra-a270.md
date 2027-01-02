---
form: 1
title: "`src/test/CLAUDE.md` will lack the paragraph on the official examples"
from: 20270101-an-architect-opens-in-2a2e-r02
at: 2027-01-02T13:33:31.750Z
why: found-on-the-way
---
The design asks for a short paragraph beside "The CALM import golden", but no task may edit a file that sets up an agent, and no check needs it. To add by hand after the run: the copy of the official examples is in `src/test/resources/calm/official/`, with `PROVENANCE.md`. To renew it, fetch finos/architecture-as-code, copy byte for byte, and update `PROVENANCE.md` and the figures that `shouldHoldTheOfficialExamplesAsTheProvenanceListsThem` pins. `calm/official-workspaces.json` is regenerated with `./mvnw test -Dtest=CalmImportTest#shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens -Darchicode.golden.regenerate=true`.
