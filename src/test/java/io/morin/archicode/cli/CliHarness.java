package io.morin.archicode.cli;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import lombok.val;
import picocli.CommandLine;

/**
 * Runs the command line of the application the way a shell does: the error path of {@link ErrorOutput} installed, the
 * standard output and the error output captured, and the exit code returned.
 */
public final class CliHarness {

    public record Result(int exit, String out, String err) {}

    private CliHarness() {}

    public static Result run(CommandLine.IFactory factory, ErrorOutput errorOutput, String... args) {
        val out = new ByteArrayOutputStream();
        val err = new ByteArrayOutputStream();
        val previousOut = System.out;
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
        try {
            val commandLine = commandLine(factory, errorOutput);
            commandLine.setErr(new PrintWriter(err, true, StandardCharsets.UTF_8));
            val exit = commandLine.execute(args);
            return new Result(exit, out.toString(StandardCharsets.UTF_8), err.toString(StandardCharsets.UTF_8));
        } finally {
            System.setOut(previousOut);
        }
    }

    /** The command line of the application, with no error path and no capture. */
    public static CommandLine commandLine(CommandLine.IFactory factory) {
        return new CommandLine(ArchiCode.class, factory);
    }

    /** The command line of the application with the error path installed, for a test that runs it on its own thread. */
    public static CommandLine commandLine(CommandLine.IFactory factory, ErrorOutput errorOutput) {
        val commandLine = commandLine(factory);
        errorOutput.install(commandLine);
        return commandLine;
    }
}
