---
okf_version: "0.3"
---
# Knowledge

- [An imported CALM architecture with a host at the top stops loading once it has a plateau](architecture/an-imported-calm-architecture-with-a-host-at-the-top-stops-l.md): Read before adding a plateau to an imported workspace, or changing where `import calm` places a node. (Fact)
- [`diff` loses a `replaces` that a plateau only inherits after a removal](architecture/diff-loses-a-replaces-that-a-plateau-only-inherits-after-a.md): Read before writing `replaces` in plateaus, or changing the comparison of plateaus or the import of a timeline. (Fact)
- [A test run can modify the tracked file jacoco-quarkus.exec](operational/a-test-run-can-modify-the-tracked-file-jacoco-quarkus-exec.md): Read before committing after a test run, or when git shows a change you did not make. (Fact)
- [Integration tests fail where JAVA_TOOL_OPTIONS is set](operational/integration-tests-fail-where-java-tool-options-is-set.md): Read before judging a failure of the `*IT` tests. (Fact)
