package io.morin.archicode;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import java.util.concurrent.Callable;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import lombok.val;

@UtilityClass
public class Utilities {

    /**
     * Call a {@link Callable} and throw any exception as a {@link RuntimeException}.
     *
     * @param callable the callable to call
     * @param <V>      the return type of the callable
     * @return the result of the callable
     */
    @SneakyThrows
    public static <V> V call(Callable<V> callable) {
        return callable.call();
    }

    /**
     * Write next to the target, then move over it: a reader, a crash or a full disk never leaves half a file.
     *
     * @param target the file to write, which the move replaces even when it is a link
     * @param bytes  what it holds
     */
    @SneakyThrows
    public static void replace(Path target, byte[] bytes) {
        val temporary = target.resolveSibling(".archicode-" + UUID.randomUUID() + ".tmp");
        try {
            Files.write(temporary, bytes, StandardOpenOption.CREATE_NEW);
            Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
