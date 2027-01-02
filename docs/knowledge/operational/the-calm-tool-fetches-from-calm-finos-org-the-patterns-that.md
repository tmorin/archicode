---
type: Fact
title: The CALM tool fetches from calm.finos.org the patterns that the qcon examples name
description: Read before judging a failure of `shouldGiveBackEveryOfficialExample`, or an error of the official CALM tool on an official example.
generated:
  by: runizer/0.6.0
  at: 2027-01-02T10:57:22.400Z
verified:
  - by: process:20270101-an-architect-opens-in-2a2e-L149
    at: 2027-01-02T12:10:38.362Z
sources:
  - resource: command:node node_modules/@finos/calm-cli/dist/index.js validate -a src/test/resources/calm/official/conferences/qcon/scenario2/calm/trades-api.architecture.json -f pretty
    x-runizer-exit: 1
    x-runizer-output: Direct URL request was not authorized for https://calm.finos.org/qcon/trades-api.pattern.json (HTTP 403)
    x-runizer-in: .
    x-runizer-harmless: true
  - resource: repo:src/test/resources/calm/official/conferences/qcon/scenario2/calm/trades-api.architecture.json
    x-runizer-quote: '"$schema": "https://calm.finos.org/qcon/trades-api.pattern.json"'
  - resource: repo:src/test/java/io/morin/archicode/cli/CalmExportTest.java
    x-runizer-quote: Empty when it writes no report, as when it cannot load the schema that the document names.
---
Nine qcon documents of `src/test/resources/calm/official/` name in `$schema` a pattern on calm.finos.org, which `calm validate` tries to fetch. Where the host is refused, the tool stops with no report, and `CalmImportRoundTripTest.shouldGiveBackEveryOfficialExample` then judges the export against the start under the CALM 1.4 `$schema`. Where the host answers, the tool can judge them against their pattern: that verdict was not measured when the test was written. So a failure there can come from the network: check what the tool loaded before blaming your change.
