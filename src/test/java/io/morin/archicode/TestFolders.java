package io.morin.archicode;

import java.nio.file.Files;
import java.nio.file.Path;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import lombok.val;

/** Folders of the tests. */
@UtilityClass
public class TestFolders {

    /** Copies the folder {@code from}, with all it holds, to {@code to}, which is created when it is missing. */
    @SneakyThrows
    public static void copyTree(Path from, Path to) {
        try (val files = Files.walk(from)) {
            for (val file : files.toList()) {
                val target = to.resolve(from.relativize(file).toString());
                if (Files.isDirectory(file)) {
                    Files.createDirectories(target);
                } else {
                    Files.copy(file, target);
                }
            }
        }
    }
}
