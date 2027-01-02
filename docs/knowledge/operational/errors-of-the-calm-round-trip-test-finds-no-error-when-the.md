---
type: Fact
title: "`errors()` of the CALM round-trip test finds no error when the official tool stops"
description: Read before comparing, in a test, what the official CALM tool says of two documents.
generated:
  by: runizer/0.6.0
  at: 2027-01-02T12:10:38.362Z
verified:
  - by: process:20270101-an-architect-opens-in-2a2e-L149
    at: 2027-01-02T12:10:38.362Z
sources:
  - resource: repo:src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java
    x-runizer-quote: if (line.startsWith("ERROR ")) {
  - resource: repo:src/test/java/io/morin/archicode/cli/CalmExportTest.java
    x-runizer-quote: Optional<List<String>> errors(Path document, Path report, Path folder) {
  - resource: repo:src/test/java/io/morin/archicode/cli/CalmExportTest.java
    x-runizer-quote: 'val kind = document.getFileName().toString().endsWith("timeline.json") ? "--timeline" : "-a";'
  - resource: command:node node_modules/@finos/calm-cli/dist/index.js validate -a src/test/resources/calm/official/conferences/qcon/scenario2/calm/trades-api.architecture.json -f pretty
    x-runizer-exit: 1
    x-runizer-output: An error occurred while validating
    x-runizer-in: .
    x-runizer-harmless: true
---
`errors(Path)` and `messages(Path)` of `CalmImportRoundTripTest` keep only the errors printed on lines that begin with `ERROR `. A tool that stops early, as when it cannot load the pattern that `$schema` names, prints no such line: both give an empty list, so two documents on which it stops compare as equal, with nothing judged. Assert that the list of the start is not empty before comparing. `CalmExportTest.CalmTool.errors(document, report, folder)` returns an empty `Optional` when there is no report. It judges a file whose name ends with `timeline.json` with `--timeline` and any other with `-a`, so a timeline under another name is judged as an architecture.
