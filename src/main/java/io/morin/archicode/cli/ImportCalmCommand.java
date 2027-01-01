package io.morin.archicode.cli;

import io.morin.archicode.importer.CalmImportService;
import io.morin.archicode.importer.ImportFiles;
import jakarta.inject.Inject;
import java.nio.file.Path;
import lombok.val;
import picocli.CommandLine;

/**
 * {@code archicode import calm <file> --output <folder>}: writes an ArchiCode workspace from a CALM 1.4 architecture or
 * timeline. It loads no workspace ({@code -w} is not read). All of it is {@link CalmImportService}'s.
 */
@CommandLine.Command(
    name = "calm",
    description = {
        "Import a CALM 1.4 architecture or timeline into a new ArchiCode workspace.",
        "What CALM holds and ArchiCode has no place for is kept in the tags of the elements and of the relationships, under names that start with `calm.`. Each moment of a timeline becomes a plateau: its architecture is read from its path, from the folder of the timeline, or for a URL from the local file that --url-to-local-file-mapping gives; nothing is fetched. What is kept only in tags or written another way is told in `warning:` lines. The folder must be absent or empty; a file that cannot be read, a folder that is not empty, an architecture or a first moment with no node, or, for now, a timeline in which a node moves or comes back, is one error line and nothing is written."
    }
)
public class ImportCalmCommand implements Runnable {

    @CommandLine.ParentCommand
    ImportGroup importGroup;

    @Inject
    CalmImportService service;

    @CommandLine.Parameters(
        index = "0",
        paramLabel = "<file>",
        description = "The CALM architecture or timeline to read."
    )
    Path input;

    @CommandLine.Option(
        names = "--url-to-local-file-mapping",
        paramLabel = "<json>",
        description = "For a timeline: a JSON object of URL to file, read from its own folder."
    )
    Path mapping;

    @CommandLine.Option(
        names = { "-o", "--output" },
        required = true,
        paramLabel = "<folder>",
        description = "The folder to write the workspace in: absent or empty."
    )
    Path output;

    @Override
    public void run() {
        val imported = service.importDocument(input, mapping, output, ImportFiles.disk());
        // printed to System.out: application.properties sets quarkus.log.level=ERROR
        System.out.println(
            "imported %d elements and %d relationships into %s".formatted(
                imported.elements(),
                imported.relationships(),
                output
            )
        );
    }
}
