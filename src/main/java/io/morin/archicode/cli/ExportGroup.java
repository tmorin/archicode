package io.morin.archicode.cli;

import picocli.CommandLine;

@CommandLine.Command(
    name = "export",
    description = "Write the workspace in the form of another tool.",
    subcommands = { ExportCalmCommand.class }
)
public class ExportGroup {

    @CommandLine.ParentCommand
    ArchiCode archiCode;
}
