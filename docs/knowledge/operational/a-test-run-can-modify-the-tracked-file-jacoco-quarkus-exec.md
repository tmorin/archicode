---
type: Fact
title: A test run can modify the tracked file jacoco-quarkus.exec
description: Read before committing after a test run, or when git shows a change you did not make.
generated:
  by: runizer/0.6.0
  at: 2027-01-01T23:49:14.619Z
verified:
  - by: process:20270101-an-architect-opens-in-2a2e-L102
    at: 2027-01-02T03:39:47.785Z
sources:
  - resource: command:git ls-files "*.exec"
    x-runizer-exit: 0
    x-runizer-output: jacoco-quarkus.exec
    x-runizer-in: .
    x-runizer-harmless: true
  - resource: repo:src/test/resources/application.properties
    x-runizer-quote: quarkus.jacoco.data-file=jacoco-quarkus.exec
---
`jacoco-quarkus.exec`, at the root, is coverage data and is tracked by git. A Maven test run can leave it modified, also with `-Djacoco.skip=true`. That change is no part of your work: keep it out of the commit.
