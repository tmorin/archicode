# An architect who describes a system in ArchiCode must be able to have it…: result

Run `20261229-an-architect-who-describes-a-fbcb-r03`, of a [wave](../../wave.md). Also: [needs](needs.md), [design](design.md), [plan](plan.md).

**Done.**

Full form, profile LOW, with claude-code. It started from `runizer/20261229-an-architect-who-describes-a-fbcb` at ea3cc91c02f83833ed3627ad789afc2ded833bec: the initial state of every file is there.

Chosen without you, not confirmed: 8 in [needs](needs.md), 19 in [design](design.md).

## Not proven

- K32 is read by an agent, not by a test: Does the test of C4 take the keys from the classes the program reads (builders and accepted spellings, hidden from a schema or not) rather than from a list kept by hand, fail for a key it does not class, and list each loading-only key by name?
- K33 is read by an agent, not by a test: Does the manual's section on the export say which keys are carried, weakened (with their `metadata` names), left out or only loading, and what each new line counts, with nothing it says now contradicting the program?

## Each demand, and its proof

- **C4. For a workspace that sets every key the program reads from the manifests and the workspace file, `settings.node-types` and the other keys a printed schema hides included, each value is in the CALM documents as written or a `warning:` line says that its kind is left out or weakened, while a plain workspace from which nothing is lost or weakened gets no warning**
  - FR12, required: A relationship with a label has that text, as written, as its CALM `description`. With no label, or an empty one, it has no `description`
    - K27. `shop` has `kind: system`, `type: service`, `qualifiers: [b, a]`, a tag `critical` with no value, a tag `zone: public`, `replaces: [old]` and a relationship to `bank` labelled `pays` with a qualifier and a tag; `bank` has a relationship to `shop` with nothing. Does the node of `shop` have `metadata` with `kind`, `qualifiers` in order `a, b`, `tags` (`critical` null) and `replaces`; does the first relationship have `description: pays` and its `qualifiers` and `tags` in `metadata`; do `bank` and the second relationship have neither; is each `unique-id` the one of today; and does the official tool report no error? **yes**, the script saw a test pass that has this name: `shouldKeepWhatCalmHasNoFieldForAsMetadataTheOfficialToolAccepts` (T1)
    - K28. A workspace with no plateau has names and descriptions everywhere, a labelled relationship, a container declared by a manifest with `header.parent`, an environment node that hosts it, `settings.manifests.paths` and `settings.views.path` written, and no styles or formatters. Is the error output empty, and is the label the relationship's `description`? **yes**, the script saw a test pass that has this name: `shouldGiveNoWarningForAPlainWorkspace` (T3)
  - FR13, required: What CALM has no field for is in `metadata`: `qualifiers` and `tags` of a node or a relationship, and `replaces` and `kind` of a node, `kind` only when the `node-type` is not the kind. A tag with no value is there with the value null. A node or relationship with nothing to keep has no `metadata`. Every `unique-id` stays as today
    - K27, above
  - FR14, required: For each of views, stories, styles, formatters, facets and settings of which the author writes something, one `warning:` line names the kind, says it is left out of CALM and gives its count, as D66 counts. The exit code stays 0
    - K26. For a workspace that sets every key the program reads from the workspace file and the manifests (`settings.node-types`, the `highlight` of a story step, `applications`, `uses`, `replaces`, patches and the singular `qualifier` included), does the export exit 0, and is each value in the CALM documents as written, or told by a `warning:` line with the count of its kind (views, stories, styles, formatters, facets, settings left out; kind, qualifiers, tags, replaces kept only as metadata; horizons as today), or one of the loading keys that FR17 names? **yes**, the script saw a test pass that has this name: `shouldSayEveryThingItLeavesOutOrWeakens` (T5)
    - K29. A workspace has two plateaus, the second with a patch and an element of its own; one element with a qualifier is in both; one view id is declared in `.archicode.yaml` and in a manifest; `styles.composite` is written with its default values; `formatters: {}`, an empty list of facets and a `name:` with nothing after it are written. Does the error output hold, besides the lines of today, exactly one line for 1 view, one for 1 style and one for qualifiers on 1 element, and nothing for the rest, the patch and `header.plateau` included? **yes**, the script saw a test pass that has this name: `shouldCountWhatItLeavesOutOrWeakensOnce` (T3)
  - FR15, required: For each of kind, qualifiers, tags and replaces that goes into `metadata`, one `warning:` line names it, says it is kept only as metadata and gives the number of nodes and relationships that hold it, each counted once whatever the number of plateaus. Horizons keep the line of today as their only one. The lines of today keep their words and order, and the new lines follow them
    - K26, above
    - K29, above
  - FR16, required: An empty text written as a name, a type, a label, a qualifier, a tag value, an entry of `replaces`, or the name or horizon of a plateau is in no document, and one `warning:` line gives the number of such values, each counted once whatever the number of plateaus. An empty description is told by the description lines of today only. A key with nothing after it, an empty list and an empty map are as not written and get no line, except that a tag with no value is a tag (FR13)
    - K29, above
    - K30. In a workspace with two plateaus, an empty name, type, label, qualifier, tag value and entry of `replaces`, each on an element or link of both plateaus, and an empty name and horizon of a plateau, are written with one empty description. Is none of them in a document, does one line give 8 empty values, is the empty description told by the description lines only, and does the official tool report no error? **yes**, the script saw a test pass that has this name: `shouldSayEachEmptyValueItDoesNotWrite` (T2)
  - FR17, required: No line is said for a key that only shapes the loading (`header.kind`, `header.version`, `header.parent`, `header.plateau`, `patches` with all their keys, `settings.manifests.paths`, `settings.views.path`), nor for a default that the author did not write
    - K28, above
    - K29, above
  - FR19, required: When a class that the program reads the workspace file or a manifest into gains a key that the test does not class as carried, weakened, left out or only loading, the test of C4 fails
    - K32. Does the test of C4 take the keys from the classes the program reads (builders and accepted spellings, hidden from a schema or not) rather than from a list kept by hand, fail for a key it does not class, and list each loading-only key by name? **yes**, judged by an agent (L61), who read `` src/test/java/io/morin/archicode/cli/CalmExportTest.java:1634-1677 takes the keys from the readers' refusal of an unknown key, adding only `Node.kind` and the manifest kinds; lines 1716-1725 fail on any key not classed in FATES; lines 1625-1631 list each loading-only key by name `` (T5)
- **Tied to no criterion that this run promises**
  - FR18, required: When two declarations of one layer of a loaded plateau give one reference and differ, so that one of them is in no document, a `warning:` line names the layer and the reference, once whatever the number of plateaus. Declarations that do not differ get no line
    - K31. `.archicode.yaml` gives a system two different containers `web` and two identical containers `api`, and declares a system `bank` that a manifest declares again with another description. Does the export exit 0 and warn once of application `shop.web` and once of application `bank`, and not of `shop.api`? **yes**, the script saw a test pass that has this name: `shouldSayWhichElementIsLeftOutWhenTwoGiveOneReference` (T7)
  - FR20, required: The manual's section on the export says which keys are carried, which are weakened and under what `metadata` names, which are left out, which only shape the loading, and what each new `warning:` line counts
    - K33. Does the manual's section on the export say which keys are carried, weakened (with their `metadata` names), left out or only loading, and what each new line counts, with nothing it says now contradicting the program? **yes**, judged by an agent (L61), who read `` src/doc/README.adoc:2619-2661 says what is carried, weakened (with the `metadata` names), left out and only loading, and what each line counts or names, in the order of `sentences()` at src/main/java/io/morin/archicode/export/CalmMapper.java:150-196; the bullet at line 2707 agrees `` (T6)
  - NFR1, required: The official tool reports no error on documents that carry relationship descriptions and `metadata`, for a workspace with empty texts and a tag with no value too
    - K27, above
    - K30, above
  - X6, **left out**: Naming each view, story, style, facet or setting that is left out, or each element whose value is weakened or empty (the run asks for one line for each kind with its count)
  - X7, **left out**: Deriving a CALM field such as `protocol` from qualifiers or tags (it would invent what the author did not say)
  - X8, **left out**: Changing how the other commands read two declarations of one reference (this run is about what the CALM documents lose)

## Tests

Before the change: 6014 passed, 2 failed; on the change: 6022 passed, 2 failed. Run by `cargo nextest run --profile ci`, then `npm run editor:build && node --test --test-reporter=junit --test-reporter-destination=target/junit-node.xml "src/test/javascript/**/*.test.js"`, then `npm run kernel:build && ARCHICODE_TIMING=1 node --test --test-reporter=junit --test-reporter-destination=target/junit-timing.xml --test-name-pattern="#125: the first" src/test/javascript/viewpoint-kernel/performance-budget.test.js`, then `./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true`, then `./mvnw -o verify -B -q -DskipITs=false -Dtest=NoUnitTest -Dsurefire.failIfNoSpecifiedTests=false -Dplugin.asciidoctor.skip=true -Djacoco.skip=true -Dpmd.skip=true`: a test that is not among them was seen by nobody.

All the tests: about 9 min 11 s before, 7 min 16 s now; 8 names more.

## What changed

In the words of its authors:

- T1: Design: `CalmMapper` adds `description` and `metadata` to the entries it already builds, and `Findings` keeps, for each metadata key, the `unique-id`s of the nodes and relationships that hold it, over all plateaus. Subject of the commit: `feat: keep in export calm what CALM has no field for and say it`.
- \*\*Did:\*\* a labelled relationship now has its label as `description`. Nodes and relationships have `metadata` in the shape of D72, with no empty text in it. `export calm` prints one `kept only as metadata` line each for `kind`, `qualifiers`, `tags` and `replaces`, after the lines of today. No `unique-id` changes. No class was added, so `reflect-config.json` is unchanged.
- \*\*Tests written:\*\* `CalmExportTest › shouldKeepWhatCalmHasNoFieldForAsMetadataTheOfficialToolAccepts`, and `CalmExportTest › shouldWriteNoEmptyTextInTheMetadata`. The second is beyond the task: it covers an empty qualifier and a `replaces` that is not a list or holds empty things at depth, which no other test saw. Extended: `shouldGiveEveryElementAndEveryLinkOfTheWorkspace` (descriptions and `metadata`) and `shouldGiveTheKindToAnActorThatHoldsAndSayIt` (one more line). No expectation was removed or loosened.
- \*\*Seen failing first:\*\* all four failed before the code.
- \*\*Seen passing:\*\* `CalmExportTest` (20, the official tool accepting every shipped workspace and hard case), `NativeReflectionConfigTest`, `ArchitectureDriftTest`, `ArchitectureImpactTest`, `test-compile pmd:check`, and Prettier on the two files.
- \*\*Not run:\*\* the other Java tests, the node suite and `lint` (no JavaScript changed), the integration tests, `jacoco:check` and the native image.
- \*\*Documents:\*\* the manual's section `export-calm` and the Java `CLAUDE.md` do not yet speak of the descriptions, the metadata or the new lines. I left them to T6, which covers them.
- T2: Design: `CalmMapper.Findings` gains one set, `emptyValues`, with the place of each empty text (its owner, then the key and the tag name or the path inside `replaces`), filled by `add`, `qualify`, `pruned` and `toTimeline`, and `sentences()` adds its size as the last line. No identifier, document or service code changes. Subject of the commit: `feat: say how many empty values export calm does not write`.
- \*\*Did:\*\* `export calm` now prints `warning: empty values not written in CALM: <n>`, after the `kept only as metadata` lines.
- \*\*Tests written:\*\* `CalmExportTest › shouldSayEachEmptyValueItDoesNotWrite`. Its second plateau has a patch, so the empty texts are also written and read again there, and it holds the cases that give no count (a key with nothing after it, an empty list and map, a tag with no value, an empty description). Extended: `shouldKeepAHorizonThatIsNoDateAsTextAndSayIt` (one more line, 2) and `shouldWriteNoEmptyTextInTheMetadata` (the count 7, since no other test counts empty texts at different depths of `replaces`). No expectation was removed or loosened.
- \*\*Seen failing first:\*\* the new test and the horizon test failed only for the missing line. The assertion added to the metadata test was written after the code: with the depth taken out of the path for a moment it failed (4 instead of 7), and the line is restored.
- \*\*Seen passing:\*\* all Java unit tests (2052, 5 skipped) with one error, `ManifestDiscoveryTest.shouldRunTheCaseTheEditorRunsToo`, already red; then `CalmExportTest` again on the restored code (21, the official tool included); `test-compile pmd:check`; Prettier on both files.
- \*\*Not run:\*\* the node suite and `lint` (no JavaScript changed), the integration tests, `jacoco:check` and the native image. No class was added, so `reflect-config.json` is unchanged.
- \*\*Documents:\*\* the manual's section `export-calm` does not yet name this line; T6 covers it. Nothing it says now became false.
- \*\*Refused:\*\* a Python script that would have made the source edits needed approval. I made the edits with the editing tool.
- \*\*Limit, read in the code and not tried:\*\* an empty entry of `replaces` is told apart by its position, so a patch that sets the list again with the empty entry elsewhere would have it counted twice.
- T3: Design: `export/WrittenKeys` reads the raw tree of the workspace file, prunes what is empty and counts styles, formatters, facets and settings. `CalmExportService` counts views and stories by id over every loaded plateau, and `CalmMapper.Findings` words the six lines between the horizons line and the `kept only as metadata` lines. Subject of the commit: `feat: say what export calm leaves out`.
- \*\*Did:\*\* `export calm` now prints `warning: <kind> left out of CALM: <n>` for `views`, `stories`, `styles`, `formatters`, `facets` and `settings`, each only when above 0, and still exits 0. Everything is read before the first file is written. `WrittenKeys` is in `reflect-config.json`.
- \*\*Tests written:\*\* `CalmExportTest › shouldCountWhatItLeavesOutOrWeakensOnce`, `CalmExportTest › shouldGiveNoWarningForAPlainWorkspace`. The first also has a second workspace beyond the one the task describes: it sets every counted key of D66, so that stories, formatters, facets and each setting are checked too. No existing test or expectation changed.
- \*\*Seen failing first:\*\* the count test failed only on the missing `views` and `styles` lines. The plain-workspace test passed before the code, since it expects no line; with `settings.views.path` counted as a setting for a moment it failed, and the code is restored.
- \*\*Seen passing:\*\* all Java unit tests (2054, 5 skipped) with one error, `ManifestDiscoveryTest.shouldRunTheCaseTheEditorRunsToo` \[17\], already red. After formatting `WrittenKeys`: `CalmExportTest` (the official tool over every shipped workspace included), `NativeReflectionConfigTest`, `test-compile pmd:check` and `format:check`.
- \*\*Not run:\*\* the node suite and `lint` (no JavaScript changed), the integration tests, `jacoco:check` and the native image.
- \*\*Documents:\*\* the manual's section `export-calm` and the Java `CLAUDE.md` do not yet name these lines; T6 covers them. I found no sentence in them that this change makes false.
- T4: Design: `CalmMapper` keeps what each architecture holds and, as scratch nodes and links, the declarations that a layer's tree holds beside the indexed one; `findLost` then compares them after the last plateau, together with the `type` and `replaces` of declarations (`WrittenKeys.declarations` and the parsed manifests) and the declared references. Subject of the commit: `feat: say when a declaration of an element is in no CALM document`.
- \*\*Did:\*\* `export calm` now prints \`\`warning: not every declaration of \<layer\> `<reference>` is written in CALM\`\`, once per reference, after the `empty values` line, and still exits 0. The loading is unchanged and no identifier changes. `CalmMapper$Entries` and `WrittenKeys$Declaration` are in `reflect-config.json`. In the model, `export` now imports `manifest`, its description follows, and Q06 expects it.
- \*\*Tests written:\*\* `CalmExportTest › shouldSayWhichElementIsLeftOutWhenTwoGiveOneReference` (cases a to h of the task, the workspace of F13, and the order of the lines over both layers), `CalmMapperTest › shouldTellADeclaredReferenceThatHasNoNodeAndWasNotRemoved`. No existing test or expectation changed.
- \*\*Seen failing first:\*\* the export test failed only for the missing lines. The data test was written with the code; with the filter on removed references taken out for a moment it failed, and the line is restored.
- \*\*Shipped workspaces:\*\* no line of this kind on any workspace of `SHIPPED` (seen with a temporary print, since removed).
- \*\*Seen passing:\*\* all Java unit tests (2056, 5 skipped) with one error, `ManifestDiscoveryTest.shouldRunTheCaseTheEditorRunsToo`, already red; the node suite (3742 tests, 0 failures, 14 skipped); `test-compile pmd:check`; `format:check`.
- \*\*Not run:\*\* the integration tests, the native image, `jacoco:check`, `lint` (no JavaScript changed), the end-to-end suite and `byte-identity.sh`.
- \*\*To know:\*\* as D76 words it, a declaration that only holds less than the written one (no description where the other gives one) is told too, since no architecture has an equal node.
- \*\*Limit, read in the code and the Java `CLAUDE.md`, not tried:\*\* D71 reads the workspace file as a raw tree, where a number or a YAML boolean may be spelled otherwise than the model reads it. An `id` written so, declared twice, is then not checked for its `type` and `replaces`. A `type` written so (`1.50`), on a reference declared twice, would be told although it is written.
- \*\*For T6:\*\* the manual and the Java `CLAUDE.md` do not yet name this line or `WrittenKeys`.
- T7: Design: after each architecture, `CalmMapper.findUnheld` keeps in `Findings.unheld` each node written under a holder's reference with no `composed-of` from that holder. `sentences()` tells them last, sorted by identifier, so each comes once, application before technology. Subject of the commit: `feat: say when export calm writes an element with nothing that holds it`.
- \*\*Did:\*\* `export calm` now prints \`\`warning: \<layer\> `<reference>` is declared under `<parent>`, and a CALM document writes it with nothing that holds it\`\`. It still exits 0. No document, identifier or loading changes. No class was added, so `reflect-config.json` is unchanged.
- \*\*Tests written:\*\* none new. `CalmExportTest › shouldSayWhichElementIsLeftOutWhenTwoGiveOneReference` is extended. The renamed `bank` case expects `bank.core`. The orphan case expects `retial.payments` and nothing for its container, and also holds a system at the top whose `id` has a dot, which gets no line. The order case also holds a lost nesting in each layer, repeated in a third plateau: each is told once, after every other line, application first. No expectation was removed or loosened.
- \*\*Seen failing first:\*\* the test failed on the missing `bank.core` line.
- \*\*Shipped workspaces:\*\* no line of this kind on any of them, so there is no true loss to name and no defect to correct.
- \*\*Seen passing:\*\* all Java unit tests (2056, 5 skipped) with one error, `ManifestDiscoveryTest.shouldRunTheCaseTheEditorRunsToo`, already red; `CalmExportTest`, with `shouldGiveNoWarningForAPlainWorkspace` and the official tool, is among them. `test-compile pmd:check` passes, and Prettier accepts both files.
- \*\*Not run:\*\* the node suite and `lint` (no JavaScript changed), the integration tests, `jacoco:check` and the native image.
- \*\*Documents:\*\* the manual's section `export-calm` and the Java `CLAUDE.md` do not yet name this line; T6 covers them.
- T5: Design: one test takes the `class.key` names from the refusals of the readers, holds them to a table of four fates (`FATES`), then exports a workspace it writes that sets them all, and compares the whole error output, every field of every node and relationship of the three architectures, and the moments of the timeline. Subject of the commit: `test: hold export calm to every key the program reads`.
- \*\*Did:\*\* added `CalmExportTest › shouldSayEveryThingItLeavesOutOrWeakens`, with its helpers. The sort-and-ends rendering of a relationship was moved out of the existing helper `links` into `link`, so that both use it. No file of the program changed, and no file was added under `src/test/resources`.
- \*\*Tests written:\*\* `CalmExportTest › shouldSayEveryThingItLeavesOutOrWeakens`
- \*\*Seen failing:\*\* this is a characterization test, so it passed on the export as it was. It failed with `Settings.node-types` taken out of the table for a moment, and again with node types no longer counted in `WrittenKeys` (7 settings instead of 9). Both were restored.
- \*\*Seen passing:\*\* all Java unit tests (2057, 5 skipped) with one error, `ManifestDiscoveryTest.shouldRunTheCaseTheEditorRunsToo`, already red. `Styles` and `Formatters` were added to the test after that run; then `CalmExportTest` (25 tests, 0 failures) and PMD passed, and Prettier accepts the file.
- \*\*Not run:\*\* the node suite and `lint` (no JavaScript changed), the integration tests, `jacoco:check` and the native image.
- \*\*Limit:\*\* the table makes a new key visible and the workspace has to set it, but a new key classed as left out is not proven to be counted: whoever classes it has to raise the expected count.
- \*\*For T6:\*\* besides the classes the task names, the test reads `Styles` and `Formatters`.
- T6: Design: the manual's `export calm` section now sorts the keys into carried, weakened, left out and only loading, then lists every `warning:` line in printed order with what it counts or names. The Java `CLAUDE.md` follows the code. Subject of the commit: `docs: say what export calm carries, weakens and leaves out`.
- \*\*Did:\*\* in `src/doc/README.adoc`, section `export-calm`, the text now says that a label is the relationship's `description`, names the `metadata` keys, and covers empty values and all the warning lines. I corrected "a relationship with no label gets no text" and the `export calm` bullet of the warnings list. `timeline.json`, `--timeline` and `each architecture is checked on its own` are still there, and the generated command reference is untouched. In the `export calm` section of the Java `CLAUDE.md`: what the documents hold, `export/WrittenKeys` and why it reads the workspace file again, and the two rules.
- \*\*Tests written:\*\* none; this task's check (K33) is a reading.
- \*\*Seen passing:\*\* the five node test files of the manual, the site and the CI change map (86 tests), then `CalmExportTest › shouldBeListedInTheGuideAndTheManual`, `CommandReferenceTest` and `ShippedFilesTest`.
- \*\*Not run:\*\* the other tests. The manual was not rendered with Asciidoctor.
- \*\*Limits the manual does not mention, taken from the words of T2 and T4 and not tried:\*\* a patch that moves an empty entry of `replaces` to another position would have it counted as two places; an `id` or `type` written in `.archicode.yaml` as a number or a YAML boolean may be spelled otherwise in the raw tree than in the model, so the check of `type` and `replaces` on twice-declared references could miss one or tell one wrongly.

Seen by the script:

- `docs/architecture/manifests/archicode.yaml`, changed, planned for T4
- `src/doc/README.adoc`, changed, planned for T6
- `src/main/java/io/morin/archicode/CLAUDE.md`, changed, planned for T6
- `src/main/java/io/morin/archicode/export/CalmExportService.java`, changed, planned for T3, T4, T5
- `src/main/java/io/morin/archicode/export/CalmMapper.java`, changed, planned for T1, T2, T3, T4, T7, T5
- `src/main/java/io/morin/archicode/export/WrittenKeys.java`, added, planned for T3, T4, T5
- `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, changed, planned for T1, T2, T3, T4, T7, T5
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java`, changed, planned for T1, T2, T3, T4, T7, T5
- `src/test/java/io/morin/archicode/export/CalmMapperTest.java`, added, planned for T4
- `src/test/javascript/architecture/impact-questions.json`, changed, planned for T4

One commit, on the branch `runizer/20261229-an-architect-who-describes-a-fbcb`; its last line is `Runizer: 20261229-an-architect-who-describes-a-fbcb-r03 run`.

## Refused on the way, and noted by the readers

- L47, review-plan: **refused**
  - F8, serious: D76, and T4 after it, compare declarations without regard to plateaus. A manifest of a later plateau may declare again an element of `.archicode.yaml`. Nothing refuses it, and both are written: I tried it, and `baseline.architecture.json` says `Old bank` while `next.architecture.json` says `New bank`. The planned line `only one is written in CALM` would be false there, against FR18 (`so that one of them is in no document`). The same case does lose something else: with a container `core` under the `.archicode.yaml` system, `next` writes `application:bank.core` and nothing holds it. Right when D76 and T4 say which declarations are compared for each loaded plateau, what line, if any, is said of one replaced in a later plateau only (in words that are then true), and the test of K31 has such a case. (design, D76 and approach point 3; planning, T4)
  - F9, serious: D76 takes nulls, then empty maps, out before comparing, so `tags: { critical: }` compares equal to no tags. Take a system declared in `.archicode.yaml` with that tag and again in a manifest without it: the index keeps the manifest's (`ElementIndexFactory.create` indexes the candidates after the root), `critical` is in no document and no line is said. This goes against C4, FR16 (`a tag with no value is a tag`) and FR18, and T4 repeats the rule word for word. Right when the comparison keeps an entry of `tags` whose value is null, T4 says so, and the test of K31 has that case. (design, D76; planning, T4; src/main/java/io/morin/archicode/workspace/ElementIndexFactory.java:170)
  - F10, noted: A `header.parent` that names nothing loses the nesting without a word. I tried it in a workspace with no plateau (`parent: shp` for `shop`): the container is written as `application:shp.web`, nothing holds it, and there is no `warning:` line. FR17 classes `header.parent` as loading only, so every check passes while a nesting the author wrote is lost, and CALM rules on containment do not see it. The design only keeps it in `other_needs`. Right when this run says it with a line, or the needs name it as left for later. (needs, FR17; src/main/java/io/morin/archicode/workspace/ElementIndexFactory.java:185-206)
- L50, review-plan: **refused**
  - F11, serious: D76 builds each reference from the walk of the tree, and this is wrong for one case. In a workspace with no plateau, take an element of a kind that its layer holds at the top (person, solution, system, environment) whose `header.parent` names nothing. It is added to the root of the tree, while the index, and so the document, holds it as `<parent>.<id>` (ElementIndexFactory.java:171 and 204-205; E65 misses that it joins the tree). The walk then looks for `application:payments` where the document holds `application:retial.payments`. So a misspelt parent on a system would print \`\`not every declaration of application `payments` is written in CALM\`\`, and one such line for each element under it, though all are written. These are false lines naming references that do not exist, against FR18. The planned test can pass with a container, which does not join the tree, so nothing would see it. This is read in the code, not run: removing my earlier trial files, needed to set up this trial, was refused. Right when such an element, and what it holds, is compared under the reference the document writes, so that only the `declared under` line comes, and the test of K31 has a system or an environment whose `header.parent` names nothing. (design, D76 and approach point 2; planning, T4 and T7; src/main/java/io/morin/archicode/workspace/ElementIndexFactory.java:204)
  - F12, noted: D78 never looks for `actor` among the written types, so one loss stays silent. `.archicode.yaml` declares a system with no `type`, and a manifest of a later plateau declares it again with only `type: actor` added. The two are equal, the tree keeps the first, and D76 and D80 see nothing. I tried it with the current export: both architectures say `system`. On the other side, an empty `type: ""` in a declaration made twice is a written type that no node can have, so the declaration line would be told although only an empty value is lost. Right when `actor` is excused only where the written node of that reference holds or hosts something, and an empty `type` is not looked for. (design, D78; planning, T4)
- L53, review-plan: passed
  - F13, noted: D80 can be proven from files, although T4 asks for data only. I tried this with the built program, in four files: `.archicode.yaml` declares a system `bank`; `manifests/bank.yaml` declares the same system; `manifests/core.yaml` declares a container `core` with `header.parent: bank`; `manifests/next.yaml` declares a plateau `next`. `baseline.architecture.json` holds `application:bank` only, and nothing is said of `bank.core`. No patch is involved, unlike what T4 says of this case. `CalmMapperTest` proves only the comparison step, so a `CalmExportService` that never hands it the declared and removed references passes every planned test, and the container still vanishes in silence. Right when the test of T4 also holds this workspace and expects the line \`\`not every declaration of application `bank.core` is written in CALM\`\`. (planning, T4 point (3) and its test; design, D80)
- L61, verification: passed

## Met on the way, not done when it was said

- A second declaration of one reference is dropped by every command: In `.archicode.yaml`, two children with one id, or an element that a manifest declares again, load with no word and only one is kept, although a reference declared twice in manifests is refused. This run only makes `export calm` say it.
- The model still says export writes one CALM architecture: `docs/architecture/manifests/archicode.yaml` describes the container `export` as writing a CALM architecture, while it now writes one for each plateau and a timeline (left open by the readers of r02).
- In a layered workspace, a later manifest that changes only the `type` of an element of `.archicode.yaml` is ignored: Tried with `export calm`: a system declared again with `type: actor` by a manifest of a later plateau is still a `system` in that plateau's architecture. The two declarations are equal, so the tree keeps the first. `export calm` will say it (D78); by a reading of the code, the drawings and queries read the old type and say nothing.
- In a layered workspace, a child added by `header.parent` may vanish: Read in the code, not tried. When a manifest declares again, identically, a system of `.archicode.yaml`, and another puts a child under that system by `header.parent`, the child can be added to the copy that the tree does not keep, depending on the order of a hash set. `export calm` will say it (D80); the other commands say nothing.
- A `header.parent` that names nothing is accepted in a workspace with no plateau: Tried with `export calm`: a system under `parent: retial`, which no element declares, loads and is referenced as `retial.payments` with no word about the parent. `export calm` will say that nothing holds it (D79); by a reading of the code, the other commands say nothing.
- A cause seen for one of the tests already red: `ManifestDiscoveryTest.shouldRunTheCaseTheEditorRunsToo` fails here with `InvalidPath Malformed input or input contains unmappable characters: manifests/😀.yaml`. I suppose the JVM of this environment does not encode file names as UTF-8 (its locale); not checked.
- A container can vanish from a workspace with plateaus, with no patch: Now tried from files with `export calm`: `.archicode.yaml` and a manifest declare a system `bank` identically, another manifest declares a container `core` under it, and a plateau exists. The architecture holds `bank` only. `export calm` now says so. By a reading of the code, the drawings and queries load the same way and say nothing.

## Also

- L60: 14756 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `node_modules/.bin/acorn`, `node_modules/.bin/calm`, `node_modules/.bin/csv2json`…

## Time and tokens

L: an agent. P: tests, run by the script.

| | What | Time | Tokens read | Tokens written |
| --- | --- | --- | --- | --- |
| L44 | needs | 4 min 56 s | 2,733,696 | 46,257 |
| L45 | design | 5 min 23 s | 1,672,736 | 48,964 |
| L46 | planning | 2 min 4 s | 635,700 | 20,550 |
| L47 | review-plan | 4 min 40 s | 3,517,286 | 42,161 |
| L48 | design | 5 min 37 s | 2,369,771 | 49,662 |
| L49 | planning | 3 min 18 s | 1,505,702 | 32,044 |
| L50 | review-plan | 4 min 6 s | 3,123,591 | 35,728 |
| L51 | design | 4 min 52 s | 2,660,819 | 46,477 |
| L52 | planning | 3 min 0 s | 1,830,299 | 29,132 |
| L53 | review-plan | 3 min 2 s | 2,977,699 | 26,540 |
| L54 | T1, task | 5 min 48 s | 2,318,908 | 24,020 |
| P36 | T1, `shouldKeepWhatCalmHasNoFieldForAsMetadataTheOfficialToolAccepts`, seen to pass | 31 s | | |
| L55 | T2, task | 10 min 26 s | 3,464,000 | 27,409 |
| P37 | T2, `shouldSayEachEmptyValueItDoesNotWrite`, seen to pass | 31 s | | |
| L56 | T3, task | 11 min 13 s | 3,798,748 | 22,626 |
| P38 | T3, `shouldGiveNoWarningForAPlainWorkspace`, seen to pass | 34 s | | |
| P39 | T3, `shouldCountWhatItLeavesOutOrWeakensOnce`, seen to pass | 31 s | | |
| L57 | T4, task | 17 min 29 s | 6,642,507 | 55,334 |
| P40 | T4, `shouldSayWhichElementIsLeftOutWhenTwoGiveOneReference`, seen to pass | 27 s | | |
| L58 | T7, task | 7 min 24 s | 1,617,930 | 16,961 |
| P41 | T7, `shouldSayWhichElementIsLeftOutWhenTwoGiveOneReference`, seen to pass | 27 s | | |
| L59 | T5, task | 11 min 43 s | 5,295,214 | 47,757 |
| P42 | T5, `shouldSayEveryThingItLeavesOutOrWeakens`, seen to pass | 32 s | | |
| L60 | T6, task | 2 min 30 s | 1,654,672 | 19,149 |
| P43 | all the tests: 6022 passed, 2 failed | 7 min 16 s | | |
| L61 | verification | 4 min 34 s | 4,589,987 | 39,150 |

- T1: 6 min 19 s; 2,318,908 tokens read, 24,020 written
- T2: 10 min 58 s; 3,464,000 tokens read, 27,409 written
- T3: 12 min 17 s; 3,798,748 tokens read, 22,626 written
- T4: 17 min 56 s; 6,642,507 tokens read, 55,334 written
- T7: 7 min 52 s; 1,617,930 tokens read, 16,961 written
- T5: 12 min 15 s; 5,295,214 tokens read, 47,757 written
- T6: 2 min 30 s; 1,654,672 tokens read, 19,149 written

In all: 122 min 56 s; 52,409,265 tokens read, 629,921 written.

## What this version does not do

No retrospective, no knowledge. An agent that gives no result, or a wrong form, is asked once more. All the tests are run each time. Tests made weaker are not looked for by the script: the reader judges them, as well as a change of what the test command runs. Files that git ignores are neither put back nor committed.
