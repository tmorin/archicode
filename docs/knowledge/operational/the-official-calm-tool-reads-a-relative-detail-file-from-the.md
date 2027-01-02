---
type: Fact
title: The official CALM tool reads a relative detail file from the folder it runs in
description: Read before judging with the official CALM tool a document whose nodes name a `detailed-architecture`, an export included.
generated:
  by: runizer/0.6.0
  at: 2027-01-02T12:10:38.362Z
verified:
  - by: process:20270101-an-architect-opens-in-2a2e-L149
    at: 2027-01-02T12:10:38.362Z
sources:
  - resource: command:node node_modules/@finos/calm-cli/dist/index.js validate -a src/test/resources/calm/official/calm/architecture/calm-3.json
    x-runizer-exit: 1
    x-runizer-output: Could not load detailed-architecture 'calm-hub-detail.architecture.json'
    x-runizer-in: .
    x-runizer-harmless: true
  - resource: repo:src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java
    x-runizer-quote: The tool runs in the folder of the example, which holds the files that the example names.
---
`calm validate` looks for a relative `details.detailed-architecture` from its working folder, not from the folder of the document. Run from elsewhere, it reports `Could not load detailed-architecture` on a document that has no such error in its own folder. An export writes no detail file, so the export of such a document gets this error in its export folder too. Judge the start and the export from one folder that holds the detail files.
