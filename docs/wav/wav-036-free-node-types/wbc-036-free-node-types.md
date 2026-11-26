---
type: wbc
wave: 036
status: proposed
date: 2026-11-24
related:
  - docs/wav/wav-035-maven-builds-kernel-and-page-likec4-import/wav-035-maven-builds-kernel-and-page-likec4-import.md
---

# Wave 036 — Free node types — Business Case

## Context

Both layers of the model have a fixed vocabulary today. The application layer knows `solution`, `system`, `container`, `component` and `person`; the technology layer knows `environment` and `node`. Each word is a Java class, the nesting each one may hold is read from Jackson annotations (`Nesting`), and the editor keeps a hand-written mirror of those rules (`core/read-schema.js`, checked by `EditorReadSchemaTest`). An author whose architecture says `domain`, `module`, `cluster` or `datacentre` has to bend it into the five and two words, or cannot write it.

Two read-only studies of the code found that the Rust kernel is nearly kind-agnostic (it reads references, `layer`, `applications` and `uses`, not the value of the kind), and that the depth of a view comes from the path of ids, not from the type. The fixed words are in Java (`ManifestKind`, `ManifestSchema`, `Nesting`, `Item.Kind`, `KernelGraph`, `RenderingShape`, `DanglingReferences`, `Removal`, `GetGraphQuery`, `LayerLoader`) and in the editor (`read-schema.js`, `manifest-kinds.js`, `element-index.js`, `left-panel.js`, `element-form.js`). About 437 shipped files name today's kinds.

Nothing in the registers covers this: the repository has no `docs/bkg` and no `docs/ana`, and no open issue names it.

## Problems / Opportunities

- The author cannot name the levels of their own architecture. The tool decides that the third level is a `container`.
- A new level needs a change of Java, of the editor mirror and of the shared contract cases, so it is never added.
- The technology layer has two words and no way to say a cluster is not a virtual machine.
- With free types, the model of ArchiCode, the samples and the importers (Structurizr, LikeC4) can keep the words of their source instead of mapping them to five.

## Options & Recommendation

1. **Declared types, optional (recommended).** `.archicode.yaml` may declare node types (label, shape, what each holds). A type that is not declared is accepted as a free word; today's seven kinds are the built-in types, so every shipped file reads as before. A warning, not an error, names a type that is not declared once the workspace declares at least one.
2. **Mandatory declaration.** Every type must be declared. Rejected: it breaks the 437 shipped files at once, or forces a migration of each, for a check that a warning gives.
3. **Free words, no declaration.** Rejected: nowhere to say that `person` is drawn as a person, or that a `cluster` holds only `vm`, and a typo goes unseen.
4. **Technology and application in one step.** Rejected: one wave-sized change with the editor in it. The registry is built on the technology layer first, where the rule that `uses` and `applications` are carried by the layer, not by a class, is the new idea; the application layer then reuses it, and a last run removes the duplicated tables.

The order is technology, application, unification, with `scripts/byte-identity.sh` green at each step.

## Vision

An author declares the types of their architecture in `.archicode.yaml`, nests nodes of those types as deep as they like in both layers, and gets the same sentences from the command line and from the editor. A file written for the earlier words reads and renders byte for byte as before. The views follow the depth of the tree and draw each node with the label and the shape its type declares.
