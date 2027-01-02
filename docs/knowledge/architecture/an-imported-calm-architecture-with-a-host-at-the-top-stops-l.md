---
type: Fact
title: An imported CALM architecture with a host at the top stops loading once it has a plateau
description: Read before adding a plateau to an imported workspace, or changing where `import calm` places a node.
generated:
  by: runizer/0.6.0
  at: 2027-01-01T23:49:14.619Z
verified:
  - by: process:20270101-an-architect-opens-in-2a2e-L102
    at: 2027-01-02T03:39:47.785Z
sources:
  - resource: repo:src/main/java/io/morin/archicode/importer/CalmPlacement.java
    x-runizer-quote: 'return place.holder == null && !place.host ? "environment" : "node";'
  - resource: repo:src/main/java/io/morin/archicode/workspace/ElementIndexFactory.java
    x-runizer-quote: In a layered workspace a layer holds only the kinds its model class holds at its top
---
`import calm` of an architecture alone writes a host that nothing nests as a `node` at the top. A layered workspace holds only `environment` at the top of the technology layer, so after a first plateau is added the load fails with ``unknown kind `node` with no `header.parent` ``. The import of a timeline avoids it by not making such a host a host (its `deployed-in` stays in tags); the import of an architecture alone does not.
