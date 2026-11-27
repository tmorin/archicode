package io.morin.archicode.cli;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.module.jsonSchema.jakarta.JsonSchema;
import com.fasterxml.jackson.module.jsonSchema.jakarta.JsonSchemaGenerator;
import io.morin.archicode.MapperFactory;
import io.morin.archicode.MapperFormat;
import io.morin.archicode.manifest.ManifestSchema;
import io.morin.archicode.resource.element.Element;
import io.morin.archicode.resource.element.Node;
import io.morin.archicode.resource.element.application.Application;
import io.morin.archicode.resource.element.technology.Technology;
import io.morin.archicode.resource.story.Story;
import io.morin.archicode.resource.workspace.Settings;
import io.morin.archicode.resource.workspace.Workspace;
import jakarta.inject.Inject;
import java.util.Locale;
import java.util.Set;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import picocli.CommandLine;

@Slf4j
@CommandLine.Command(name = "schemas", description = "Get JSON schemas related to the ArchiCode data model.")
public class GetSchemasQuery implements Runnable {

    @Inject
    QueryOutputWriter queryOutputWriter;

    @Inject
    MapperFactory mapperFactory;

    public enum SchemaType {
        WORKSPACE,
        MANIFEST
    }

    static class SchemaTypeConverter implements CommandLine.ITypeConverter<SchemaType> {

        @Override
        public SchemaType convert(String value) {
            return SchemaType.valueOf(value.toUpperCase(Locale.ROOT));
        }
    }

    @CommandLine.Parameters(
        description = "The type of the JSON Schema.",
        paramLabel = "TYPE",
        defaultValue = "workspace",
        showDefaultValue = CommandLine.Help.Visibility.ALWAYS,
        converter = SchemaTypeConverter.class
    )
    SchemaType type;

    @SneakyThrows
    @Override
    public void run() {
        val writer = sortedWriter(mapperFactory);
        val schema = generateSchema(type, writer);
        val schemaAsJson = writer.writeValueAsString(schema);
        queryOutputWriter.write(schemaAsJson);
    }

    /**
     * The JSON writer the schemas are generated and written with: the JSON mapper of the application, with the
     * properties of an object in alphabetical order.
     * <p>
     * The generator lists the properties of an object in the order Jackson finds them, and for a type that is an
     * interface (the elements, which are described by their getters) that is the order of {@code getDeclaredMethods},
     * which the JVM does not fix: about one run in three listed {@code description} before the other properties and
     * the others after them. Sorting them by name makes the schema the same from one run to the next, and from one
     * build to the next (a native image keeps the order its build saw).
     *
     * @return the writer, with a pretty printer
     */
    public static ObjectWriter sortedWriter(MapperFactory mapperFactory) {
        return mapperFactory
            .create(MapperFormat.JSON)
            .copy()
            .enable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
            .writerWithDefaultPrettyPrinter();
    }

    /**
     * Generate the JSON Schema for the given {@link SchemaType}.
     * <p>
     * Kept apart from the command so that a schema can be generated without writing it out.
     *
     * @param type   the type of schema to generate
     * @param mapper the JSON writer the schema is generated with
     * @return the generated schema: the tree of a {@link JsonSchema} for the workspace, the tree of {@link ManifestSchema} for the manifests
     */
    @SneakyThrows
    public Object generateSchema(SchemaType type, ObjectWriter mapper) {
        return switch (type) {
            case WORKSPACE -> workspaceSchema();
            case MANIFEST -> ManifestSchema.generate(mapperFactory.create(MapperFormat.JSON), mapper);
        };
    }

    /**
     * The schema of the workspace. The nodes of the two layers are described as what every element is (the accessors of
     * {@link Element}), and their {@code id} is the string the schema printed when the layers held an interface each, which no
     * longer exist: they are compatibility strings, kept so that this schema stays the one of the last release, byte for byte.
     */
    private ObjectNode workspaceSchema() throws JsonProcessingException {
        val mapper = withoutStepHighlight();
        val schema = (ObjectNode) mapper.valueToTree(new JsonSchemaGenerator(mapper).generateSchema(Workspace.class));
        val application = (ObjectNode) schema.at("/properties/application/properties/elements/items");
        // the generator describes a class once and points at it the next time: the description of the technology layer is the one of
        // the application layer, its relationships pointing at the description of the first
        val technology = (ObjectNode) schema.at("/properties/technology/properties/elements");
        val shared = application.deepCopy();
        val relationships = (ObjectNode) shared.at("/properties/relationships/items");
        val relationship = relationships.get("id").asText();
        relationships.removeAll();
        relationships.put("type", "object").put("$ref", relationship);
        technology.set("items", shared);
        application.put("id", "urn:jsonschema:io:morin:archicode:resource:element:application:ApplicationElement");
        shared.put("id", "urn:jsonschema:io:morin:archicode:resource:element:technology:TechnologyElement");
        return schema;
    }

    /**
     * The mapper the schema of the workspace is generated with: it does not see the {@code highlight} of a story step (wave 026,
     * run 0198), because that schema is the one of the last release, byte for byte (wave 022, T1); the schema of the manifests
     * lists the key.
     */
    private ObjectMapper withoutStepHighlight() {
        return mapperFactory
            .create(MapperFormat.JSON)
            .copy()
            .enable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
            .addMixIn(Story.Step.class, StepWithoutHighlight.class)
            .addMixIn(Settings.class, SettingsWithoutNodeTypes.class)
            .addMixIn(Application.class, LayerOfElements.class)
            .addMixIn(Technology.class, LayerOfElements.class)
            .addMixIn(Element.class, ElementWithoutTheNode.class);
    }

    /** The mix-in that hides the {@code highlight} of a step from the schema of the workspace. */
    private interface StepWithoutHighlight {
        @JsonIgnore
        JsonNode getHighlight();
    }

    /** The mix-in that hides the {@code node-types} of the settings from the schema of the workspace. */
    @JsonIgnoreProperties("node-types")
    private interface SettingsWithoutNodeTypes {}

    /** The mix-in that has the schema describe the nodes a layer holds as elements. */
    private interface LayerOfElements {
        @JsonSerialize(contentAs = Element.class)
        Set<Node> getElements();
    }

    /** The mix-in that leaves what only a node has out of the description of an element. */
    private interface ElementWithoutTheNode {
        @JsonIgnore
        String getKind();

        @JsonIgnore
        Set<Node> getElements();

        @JsonIgnore
        Set<String> getApplications();

        @JsonIgnore
        Set<String> getUses();
    }
}
