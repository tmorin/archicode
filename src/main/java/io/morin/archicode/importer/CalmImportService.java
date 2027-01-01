package io.morin.archicode.importer;

import io.morin.archicode.ArchiCodeException;
import io.morin.archicode.MapperFactory;
import io.morin.archicode.MapperFormat;
import io.morin.archicode.Warnings;
import jakarta.enterprise.context.ApplicationScoped;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

/**
 * Imports a CALM architecture or timeline into a folder: reads, maps, serializes the manifests and hands the bytes to
 * {@link ImportFiles}. The warnings are queued only once the folder is in place, so a failed write prints no list of what
 * the import weakened. It knows no command line.
 */
@ApplicationScoped
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CalmImportService {

    /** The number of code points that the YAML reader of a load takes at most. */
    private static final int LONGEST_MANIFEST = 3 * 1024 * 1024;

    MapperFactory mapperFactory;
    Warnings warnings;

    /**
     * What an import wrote.
     *
     * @param elements      the number of elements written
     * @param relationships the number of relationships written
     */
    public record Imported(int elements, int relationships) {}

    /**
     * Import an architecture, or a timeline with its architectures.
     *
     * @param input   the CALM document
     * @param mapping the file that maps the URLs of a timeline to local files, or null; not read for an architecture
     * @param output  the folder to write, absent or empty
     * @param files   the writer
     * @return what was written
     * @throws ArchiCodeException with one sentence, nothing is written
     */
    public Imported importDocument(Path input, Path mapping, Path output, ImportFiles files) {
        val file = input.toString();
        val document = CalmReader.document(input, file);
        // each import its own id, which tells one workspace from another that was imported from the same document
        val workspaceId = UUID.randomUUID().toString();
        val mapped = CalmReader.isTimeline(document)
            ? CalmTimelineMapper.map(document, CalmTimelineReader.read(document, input, mapping), file, workspaceId)
            : CalmImportMapper.map(CalmReader.architecture(document, file), workspaceId);
        val written = new LinkedHashMap<String, byte[]>();
        val yaml = mapperFactory.forWriting(MapperFormat.YAML);
        written.put(ImportSupport.WORKSPACE_FILE, ImportSupport.serialize(yaml, mapped.workspace()));
        for (val planned : mapped.manifests()) {
            val bytes = ImportSupport.serialize(yaml, planned.manifest());
            // an import that wrote a longer one would give a workspace that does not load
            val text = new String(bytes, StandardCharsets.UTF_8);
            if (text.codePointCount(0, text.length()) > LONGEST_MANIFEST) {
                throw new ArchiCodeException(
                    "%s holds too much to keep on one element: `%s` would be longer than a load reads",
                    input,
                    planned.path()
                );
            }
            written.put(planned.path(), bytes);
        }
        ImportFiles.commit(files, output, written);
        warnings.warnAll(mapped.warnings());
        return new Imported(mapped.elements(), mapped.relationships());
    }
}
