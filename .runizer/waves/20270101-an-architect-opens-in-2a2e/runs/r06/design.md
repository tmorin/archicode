# An architect opens in ArchiCode an architecture written in CALM, without…: design

Run `20270101-an-architect-opens-in-2a2e-r06`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [plan](plan.md).

Only the export changes what it does. The import writes two more things for a timeline. No new class, dependency or setting; nothing that cannot be undone.

Today's state is not enough: one added plateau makes the export drop every imported moment (E99), an added plateau takes `baseline`'s values (E91, E92), and once the holder of the records is gone nothing says what was there (E100, E101).

1. `export/CalmMoments` becomes what the import kept, by plateau, for a timeline and for an architecture that has plateaus (D117).

- `tags()`: for a timeline, the names of every record found on `baseline`, plus one for each plateau id, so that a broken one is still refused (D122). The condition `tree.isLayered()` goes.

- `read()`: records are `calm.moment.baseline` of an architecture, or each `calm.moment.*` with a `moment`. Parts are `calm.imported.moments.<plateau>`, or the whole `calm.imported` of an architecture, as `baseline`'s.

- `moment(plateau)`: the nearest plateau at or under it with a record. When a timeline has no record left, the nearest with a part, with a null record (D119). Else null, which is today's path.

2. `export/CalmExportService`: builds it from the load of `baseline` only when that load has `calm.` tags, and the workspace has plateaus or records. A workspace that no import wrote keeps today's path. The timeline comes from the records when `baseline`'s has a `moment`, else from `toTimeline`, with the D119 line if `calm.imported` had `moments`.

3. `CalmMoments.timeline`, in this order:

- imported plateaus by `position`, then the added ones (D116);

- `unique-id`: the imported ones keep theirs; an added id that one of them has takes `-2`, `-3` by `CalmOverlay.free`, with a line (FR26);

- order by date unless nothing changed an unsorted import (D120);

- predecessors by D121, with the `unique-id` written for the overridden plateau;

- lines for records with no plateau, and for `current-moment` (D122, D123).

4. `export/CalmMapper`: extract `toMoment` and the date ordering from `toTimeline`, whose output does not change.

5. `export/CalmOverlay`: `Moment.record` may be null. It then adds no document values and no line on them (D119). The shape check of a record accepts `unsorted` only as an object of texts.

6. `importer/CalmTimelineMapper`: an entry under `calm.imported.moments` for every plateau (D118), and `unsorted` on the record of `baseline` (D120).

Data: both additions are in tags, the same in every plateau, so `diff` shows nothing new. A timeline workspace imported by an earlier commit of this wave lacks them: its unsorted dates would be put in order with a line, and it is imported again to get them. Going back is a revert: the older export ignores `unsorted` and accepts `{}`.

Failure: every text is still built before the first file is written, and a broken tag is one `error:` line. Plateau ids keep their restricted characters, so new file names stay in the folder.

7. `src/doc/README.adoc`: in `[[export-calm]]`, what a changed imported timeline keeps and loses, and the D123 lines, in place of the sentences on silent loss; in `[[import-calm]]`, the two additions and that a host at the top must be put under an environment before the first plateau (D115).

Files beyond those of the run's line: `export/CalmMoments`, `export/CalmOverlay`, `importer/CalmTimelineMapper`, `CalmImportTest`, and `src/main/java/io/morin/archicode/CLAUDE.md`. Its lines on `calm.imported` and on a timeline with an added plateau become false (E105). The human's earlier answer was on another line in another run: planning should give this file to a task, or ask again.

## How each check is answered

- **K46.** The records are those of an unchanged import, so the moments are written as before (D116, D121). The edit of `baseline` is inherited by the plateaus as today (E98). The test gains this timeline case
- **K47.** `calm.imported` of the remaining elements has `moments` (D118), and no record is left: `toTimeline`, with the D119 line. The imported architecture with a plateau reads its record from `baseline` (D117) and has no `moments`, so no line is about moments. The case must be added, since it is not true today (E104)
- **K48.** The three imported moments come from their records. `four` is built by `toMoment` and listed last (D116). It has no record, so predecessors are named, with the predecessor line (D121). Only `four` is noted as undescribed. Its architecture takes the record of `three` (D117)
- **K49.** The root keeps `one` from its record. The added plateau `one` is written as `one-2` with the D123 line, and `one.architecture.json` does not clash with `baseline.architecture.json`
- **K50.** With no imported predecessor, `three` on `baseline` is not on the plateau one position before it: all name predecessors, with the line. With imported predecessors they are rewritten from the plateaus, with no line (D121)
- **K51.** A sorted import has no `unsorted`, so the re-dated plateau is sorted among the dated places. Two imported moments change places: the order line, predecessors and their line (D120, D121). The official tool accepts a predecessor listed later (E103). An unchanged unsorted import equals its `unsorted` and keeps its order with no line
- **K52.** The record with no plateau is still read, so its tag is in no document; it gives the line on the moment, and `current-moment` is dropped with its line (D122). The other moments come from their records. With a fixture that names predecessors, the follower's is rewritten with no further line
- **K53.** `moment(plateau)` gives the record and parts of the plateau it overrides, read from `baseline`, so removing the holder in the added plateau changes neither values, grouping nor dangling names, and no line says they are gone (D117)
- **K54.** The imported architecture's record of `baseline` serves both plateaus, so the added one keeps the document values and the recorded members; the shells with their descriptions are on their containers. The timeline is `toTimeline`'s, with only the description lines. `architecture.json` is left, and the new files are recorded. The fixture holds its host inside a `composed-of` (D115)
- **K55.** Point 7 of the approach: each line of D123 as the program writes it, the limit of a host at the top, and the sentences on silent loss replaced

## Chosen, not confirmed

- **D116.** The timeline is made from the records whenever that of `baseline` holds a `moment`; `CalmMoments.covers` goes. A plateau with no record gets the moment that `toTimeline` builds, by one package method `CalmMapper.toMoment(plateau, findings)` that both use, so only such plateaus are told as undescribed or undated. Added moments follow the imported ones, in the order of `plateau list`, before the dates are put in order
  - from FR24, FR25, D112, E99
  - set aside: a second builder of added moments in `CalmMoments`: the rule of a moment would be written twice
- **D117.** `CalmMoments` also serves an imported architecture that has plateaus: the record and `calm.imported` of `baseline` are those of every plateau. `moment(plateau)` gives the record and parts of the nearest plateau at or under it that has them. Costs: a plateau given another id is treated as added, so a relationship that tags kept and that its own moment had removed can be told as gone, beside the line on the moment left out
  - from FR30, FR33, E91, E92
  - set aside: writing the record on more elements: the wave keeps it on one
  - set aside: a second path in the overlay for added plateaus
- **D118.** Contract of the tags: for a timeline, `calm.imported` is always written, with one entry under `moments` for every plateau, `{}` when there is nothing to keep. This changes D82. The expected value in `CalmImportTest › shouldMakeAPlateauOfEachMomentOfATimeline` gains `"baseline": {}` and still proves that every element holds one same text
  - from FR31, E95, E100
  - set aside: `"moments": {}` only when no plateau has anything: an imported plateau with nothing to keep could not be told from an added one
  - set aside: a tag of its own for the origin: one more reserved name for what this tag can say
- **D119.** When `calm.imported` of `baseline` has `moments` and no record is left, the timeline is that of `toTimeline`, and one line says what is gone. Each plateau is still overlaid with the part of the nearest plateau at or under it (`tagged`, `dangling`, `absent`), so a lost relationship is named and what named nothing at the start is kept. The line on the values of the whole document is not printed beside the new one
  - from FR31, C8, E101
  - set aside: the new line alone, with the parts unread: a relationship kept in tags would be lost without being named
  - set aside: both lines: the same loss told twice
- **D120.** Contract of the record: that of `baseline` gains `unsorted`, `{"<plateau>": "<valid-from>"}` for each dated moment, written only when the dated moments of the imported array are not in date order. The export keeps the imported order without sorting only while the plateaus are exactly those with a record and their dated horizons equal `unsorted`. In every other case the dated plateaus take, in date order, the places of dated plateaus, by the function `toTimeline` uses
  - from FR29, D111, E102, E93
  - set aside: every imported date in its record: it changes the record of every dated moment, for a case the official tool refuses at the start
  - set aside: guessing from `earlier`: it compares a moment with the one it follows, not with the array
- **D121.** Each moment but that of `baseline` names its predecessor when a record has a `predecessor`, or a plateau has no record, or a plateau overrides another than the one whose `position` is just before its own, or the sort by date changed the order. A follower moved down because a plateau was removed is so a re-parented one. The line on predecessors is printed when they are named, no record had one and there is more than one moment
  - from FR27, FR28, D110, D111, E96
  - set aside: recording each imported parent: the positions already say it when no predecessor was written
- **D122.** In a workspace imported from a timeline, every `calm.moment.` tag of an element of `baseline` that holds a `moment` is a record, whether or not a plateau has its id: it is read, never written under `metadata.tags`, and told when no plateau has it. A workspace left with no plateau at all has no timeline, and every moment is then told. `current-moment` is left out only when it names a moment left out in this way
  - from FR32, D113, E94
  - set aside: leaving out any `current-moment` that names no written moment: one that named nothing at the start is written as it was
- **D123.** The new lines, each after `warning: ` and in the sorted set of what cannot be put back: \`\`the moment `<unique-id>` is left out of CALM: there is no plateau `<plateau>` \`\`; \`\` `current-moment` is left out of CALM: the moment `<unique-id>` is not written \`\`; \`\`the added plateau `<plateau>` is written as the moment `<unique-id>`: an imported moment has that `unique-id` \`\`; `the moments now name their predecessors`; `the dated moments are written in the order of their dates` (when two imported moments change places); `what the moments, the timeline and the whole documents said is gone with the element that held it`
  - from FR26, FR28, FR29, FR31, FR32
  - set aside: one line for a changed timeline: it would name no loss

## Ways set aside

- keep the timeline from the plateaus when one is added, and only warn of what is dropped
  - FR24 asks that the imported moments keep what they said
- write the record of the nearest moment into the manifests of an added plateau
  - the architect adds plateaus by hand, and an export does not write in the workspace
- the records on every element, so that none can be lost
  - the wave keeps them on one element (D10), and they would be repeated on every element of every plateau
- a key in the settings or a file beside the workspace to say that a timeline was imported
  - the need keeps this in tags

## Chosen while coding, not confirmed

- **D133.** Every plateau is loaded before any is overlaid. While `baseline` has a record, the `calm.imported` parts are read from `baseline` alone, as before. With no record, they are read from the elements of every plateau, so the loss of the moments and each relationship that tags kept are told even when only a later plateau still holds an element of the import
  - by T9
  - from E113, FR31, D119
  - set aside: reading the other plateaus only when the load of `baseline` has no `calm.` tag: an element of `baseline` with a `calm.` tag written by hand would hide the same loss
  - set aside: reading the parts of every plateau while a record is there: it would change what an intact import reads

## Facts

- **E99.** The export makes the timeline from the imported moments only when every plateau has a record, and reads records only for the ids of the plateaus, so one added plateau drops every imported moment and the record of a removed plateau stays a tag
  - repo:src/main/java/io/morin/archicode/export/CalmMoments.java “return plateaus.stream().allMatch(plateau -\> records.containsKey(plateau.id()));”, repo:src/main/java/io/morin/archicode/export/CalmMoments.java “return isOfATimeline ? tree.ids().stream().map(CalmTags::moment).collect(Collectors.toSet()) : Set.of();”
- **E100.** A plateau with nothing to keep has no entry in `calm.imported`, and a timeline where no plateau has one gets no tag, so once the records are gone nothing says which plateaus were imported, or even that a timeline was. A trial import of two moments wrote on an element an entry for `baseline` only
  - repo:src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java “if (!own.isEmpty()) \{”, repo:src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java “if (!ofMoments.isEmpty()) \{”, command:java -jar target/quarkus-app/quarkus-run.jar import calm .runizer/local/try/gone/timeline.js…
- **E101.** Without a record, the overlay reads `tagged`, `dangling`, `document` and `absent` at the top of `calm.imported`, where a timeline has only `moments`. So when the element that holds the moments is removed, a relationship that its tags kept is lost with no line. Read in the code; the trial removal was not run, as the shell refused the command that moves the manifest
  - repo:src/main/java/io/morin/archicode/export/CalmOverlay.java “tagged.addAll(texts(imported.path("tagged")));”, repo:src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java “imported.set("moments", ofMoments);”
- **E102.** The import keeps no `valid-from` that is a date in the record of its moment: the horizon of the plateau alone holds it. The export therefore cannot tell dates that were out of order at the import from dates edited since
  - repo:src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java “case "valid-from" -\> CalmMapper.isDate(value.textValue()) ? null : value;”
- **E103.** The official tool accepts a timeline in date order in which a moment is listed before the predecessor it names (moments dated 2026-01-01, 2026-03-01, 2026-06-01; the second follows the third)
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate --timeline .runizer/local/try/order…
- **E104.** K47 is marked as already true, but today no line says that the values of the moments are gone (E95, and the manual): the test it names has no such case yet. Its timeline case must be added and seen to fail
  - repo:src/doc/README.adoc “and no `warning:` line names what is gone with it.”
- **E105.** The project's instruction file says how the export treats a timeline with an added plateau, which this change makes false
  - repo:src/main/java/io/morin/archicode/CLAUDE.md “Otherwise (a plateau added since) the timeline is that of `toTimeline`.”
- **E113.** With `box` and `shop` removed from `baseline` while a later plateau still held `web`, the export printed only the three lines on plateaus with no description: neither the loss of the moments nor the relationship `deployed-in-box` kept by tags. The case added to the test failed on this before the fix
  - by T9
  - command:./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true -Djacoco.skip=true -Dsurefire.failIfNoSp…, repo:src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java “// `baseline` may be left with no element of the import: what those of a later plateau keep still tells it”

## Architecture

Written in `src/main/java/io/morin/archicode/CLAUDE.md`, in the project.
