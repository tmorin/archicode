---
type: Fact
title: "`diff` loses a `replaces` that a plateau only inherits after a removal"
description: Read before writing `replaces` in plateaus, or changing the comparison of plateaus or the import of a timeline.
generated:
  by: runizer/0.6.0
  at: 2027-01-02T03:39:47.785Z
verified:
  - by: process:20270101-an-architect-opens-in-2a2e-L102
    at: 2027-01-02T03:39:47.785Z
sources:
  - resource: repo:src/main/java/io/morin/archicode/importer/CalmLineage.java
    x-runizer-quote: The comparison of two plateaus does not follow what an element only inherits
  - resource: repo:src/main/rust/viewpoint-kernel/src/compare.rs
    x-runizer-quote: one that a layer in between removed ends its own
---
An element removed by a plateau and back under another reference with `replaces` is a `moved` row of `diff` in the plateau that adds it. A plateau above that only inherits it shows it `removed` and `new` against a plateau before the removal, in a workspace written by hand too. It stays `moved` when that plateau sets `replaces` itself, with another value than the plateau it overrides: the import of a CALM timeline says it again in every plateau after a return (`importer/CalmLineage`). `diff` can then warn that an entry is ignored.
