---
type: Fact
title: Integration tests fail where JAVA_TOOL_OPTIONS is set
description: Read before judging a failure of the `*IT` tests.
generated:
  by: runizer/0.6.0
  at: 2027-01-01T23:49:14.619Z
verified:
  - by: process:20270101-an-architect-opens-in-2a2e-L102
    at: 2027-01-02T03:39:47.785Z
sources:
  - resource: command:java -version
    x-runizer-exit: 0
    x-runizer-output: Picked up JAVA_TOOL_OPTIONS
    x-runizer-in: .
  - resource: repo:src/test/java/io/morin/archicode/it/VersionIT.java
    x-runizer-quote: assertEquals("", result.getErrorOutput().strip(), () -> said(result));
---
When `JAVA_TOOL_OPTIONS` is set, as it can be in an agent's shell, every JVM writes `Picked up JAVA_TOOL_OPTIONS: …` on its error output, the packaged jar that the `*IT` classes launch included. The tests that expect an empty error output, or the program's message first, then fail. Such a failure says nothing of your change, and hides what the test asserts after it: judge these tests in a shell without the variable.
