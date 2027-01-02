---
okf_version: "0.3"
---
# Knowledge

- [An imported CALM architecture with a host at the top stops loading once it has a plateau](architecture/an-imported-calm-architecture-with-a-host-at-the-top-stops-l.md): Read before adding a plateau to an imported workspace, or changing where `import calm` places a node. (Fact)
- [`diff` loses a `replaces` that a plateau only inherits after a removal](architecture/diff-loses-a-replaces-that-a-plateau-only-inherits-after-a.md): Read before writing `replaces` in plateaus, or changing the comparison of plateaus or the import of a timeline. (Fact)
- [A test run can modify the tracked file jacoco-quarkus.exec](operational/a-test-run-can-modify-the-tracked-file-jacoco-quarkus-exec.md): Read before committing after a test run, or when git shows a change you did not make. (Fact)
- [`errors()` of the CALM round-trip test finds no error when the official tool stops](operational/errors-of-the-calm-round-trip-test-finds-no-error-when-the.md): Read before comparing, in a test, what the official CALM tool says of two documents. (Fact, doubtful)
- [Integration tests fail where JAVA_TOOL_OPTIONS is set](operational/integration-tests-fail-where-java-tool-options-is-set.md): Read before judging a failure of the `*IT` tests. (Fact)
- [The CALM tool fetches from calm.finos.org the patterns that the qcon examples name](operational/the-calm-tool-fetches-from-calm-finos-org-the-patterns-that.md): Read before judging a failure of `shouldGiveBackEveryOfficialExample`, or an error of the official CALM tool on an official example. (Fact)
- [The official CALM tool reads a relative detail file from the folder it runs in](operational/the-official-calm-tool-reads-a-relative-detail-file-from-the.md): Read before judging with the official CALM tool a document whose nodes name a `detailed-architecture`, an export included. (Fact)
