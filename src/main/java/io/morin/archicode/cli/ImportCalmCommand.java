package io.morin.archicode.cli;

import io.morin.archicode.importer.CalmImportService;
import io.morin.archicode.importer.ImportFiles;
import jakarta.inject.Inject;
import java.nio.file.Path;
import lombok.val;
import picocli.CommandLine;

/**
 * {@code archicode import calm <architecture> --output <folder>}: writes an ArchiCode workspace from a CALM 1.4
 * architecture. It loads no workspace ({@code -w} is not read). All of it is {@link CalmImportService}'s.
 */
@CommandLine.Command(
    name = "calm",
    description = {
        "Import a CALM 1.4 architecture into a new ArchiCode workspace.",
        "What CALM holds and ArchiCode has no place for is kept in the tags of the elements and of the relationships, under names that start with `calm.`. A timeline is not imported yet. The folder must be absent or empty; a file that cannot be read as an architecture, or a folder that is not empty, is one error line and nothing is written."
    }
)
public class ImportCalmCommand implements Runnable {

    @CommandLine.ParentCommand
    ImportGroup importGroup;

    @Inject
    CalmImportService service;

    @CommandLine.Parameters(index = "0", paramLabel = "<architecture>", description = "The CALM architecture to read.")
    Path input;

    @CommandLine.Option(
        names = { "-o", "--output" },
        required = true,
        paramLabel = "<folder>",
        description = "The folder to write the workspace in: absent or empty."
    )
    Path output;

    @Override
    public void run() {
        val imported = service.importArchitecture(input, output, ImportFiles.disk());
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
