package io.morin.archicode.cli;

import io.morin.archicode.export.CalmExportService;
import jakarta.inject.Inject;
import java.nio.file.Path;
import picocli.CommandLine;

/**
 * {@code archicode export calm [--output PATH]}: writes the workspace as CALM architectures and, for a workspace with
 * plateaus, their CALM timeline. All of it is {@link CalmExportService}'s.
 */
@CommandLine.Command(
    name = "calm",
    description = {
        "Write the workspace as CALM architectures.",
        "A workspace with plateaus also gets timeline.json, the CALM timeline of its plateaus.",
        "The tools of CALM check them, and CALM 1.4 is the version aimed at. The files go to the folder named after the views folder with `-calm` (views-calm), beside the workspace file: one architecture.json for a workspace with no plateau, or <plateau>.architecture.json for each plateau. No file is deleted, so the file of a plateau that was renamed or removed stays."
    }
)
public class ExportCalmCommand implements Runnable {

    @CommandLine.ParentCommand
    ExportGroup exportGroup;

    @Inject
    CalmExportService calmExportService;

    @CommandLine.Option(
        names = { "-o", "--output" },
        paramLabel = "PATH",
        description = {
            "The folder to write in (default: views-calm).",
            "A folder listed in `settings.manifests.paths`, or below a `/**` manifests path and not a views folder, is read as manifests.",
            "A relative PATH starts at the folder of the workspace file."
        }
    )
    Path output;

    @Override
    public void run() {
        calmExportService.export(exportGroup.archiCode.workspaceFilePath.toAbsolutePath(), output);
    }
}
