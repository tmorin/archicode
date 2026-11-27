package io.morin.archicode;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.cfg.EnumFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.dataformat.toml.TomlMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import io.morin.archicode.manifest.AliasExpandingYamlFactory;
import io.morin.archicode.resource.element.NodeDeserializer;
import jakarta.enterprise.context.ApplicationScoped;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@ApplicationScoped
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class MapperFactory {

    YAMLMapper yamlMapper = reading(
        YAMLMapper.builder(new AliasExpandingYamlFactory())
            .configure(EnumFeature.WRITE_ENUMS_TO_LOWERCASE, true)
            .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS)
            .serializationInclusion(JsonInclude.Include.NON_EMPTY)
            .build()
    );
    YAMLMapper yamlMapperLazy = reading(
        YAMLMapper.builder(new AliasExpandingYamlFactory())
            .configure(EnumFeature.WRITE_ENUMS_TO_LOWERCASE, true)
            .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .serializationInclusion(JsonInclude.Include.NON_EMPTY)
            .build()
    );
    TomlMapper tomlMapper = reading(
        TomlMapper.builder()
            .configure(EnumFeature.WRITE_ENUMS_TO_LOWERCASE, true)
            .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS)
            .serializationInclusion(JsonInclude.Include.NON_EMPTY)
            .build()
    );
    TomlMapper tomlMapperLazy = reading(
        TomlMapper.builder()
            .configure(EnumFeature.WRITE_ENUMS_TO_LOWERCASE, true)
            .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .serializationInclusion(JsonInclude.Include.NON_EMPTY)
            .build()
    );
    JsonMapper jsonMapper = reading(
        JsonMapper.builder()
            .configure(EnumFeature.WRITE_ENUMS_TO_LOWERCASE, true)
            .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS)
            .serializationInclusion(JsonInclude.Include.NON_EMPTY)
            .build()
    );
    JsonMapper jsonMapperLazy = reading(
        JsonMapper.builder()
            .configure(EnumFeature.WRITE_ENUMS_TO_LOWERCASE, true)
            .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .serializationInclusion(JsonInclude.Include.NON_EMPTY)
            .build()
    );

    /**
     * How a file is read, whatever its format (issue #80, so that the command line and the editor read the same input the same
     * way):
     * <ul>
     *   <li>a key with no value ({@code elements:}, {@code settings:}) is a key that is not there, and so is an item with no
     *       value in a list ({@code elements: [null]}): the reader leaves the default alone, it does not call the builder
     *       with a null (which failed with a null pointer, or with {@code qualifiers cannot be null});</li>
     *   <li>a number is no kind, no layer and no operator: a whole number is not the position of a value of an enum;</li>
     *   <li>a list is no node: the array form of a type id ({@code [kind, {...}]}) is not read ({@link NodeDeserializer}).</li>
     * </ul>
     */
    private static <M extends ObjectMapper> M reading(M mapper) {
        mapper.setDefaultSetterInfo(JsonSetter.Value.forValueNulls(Nulls.SKIP));
        for (val collection : List.<Class<?>>of(Set.class, List.class, Collection.class)) {
            mapper.configOverride(collection).setSetterInfo(JsonSetter.Value.forContentNulls(Nulls.SKIP));
        }
        mapper.enable(DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS);
        mapper.registerModule(NodeDeserializer.module());
        return mapper;
    }

    /**
     * Create a new {@link ObjectMapper} for the given {@link MapperFormat}.
     *
     * @param format the format of the mapper
     * @return the created {@link ObjectMapper}
     */
    public ObjectMapper create(MapperFormat format) {
        switch (format) {
            case YAML -> {
                return yamlMapper;
            }
            case TOML -> {
                return tomlMapper;
            }
            case JSON -> {
                return jsonMapper;
            }
            default -> throw new IllegalStateException("Unexpected value: " + format);
        }
    }

    /**
     * A mapper that writes a manifest read with the mapper of the same format: the same features as the reading mapper, a YAML
     * without the document start marker and with the items of an array indented under their key, a JSON that is indented, and
     * {@code NON_NULL} inclusion rather than {@code NON_EMPTY} (which would leave out an empty {@code content}, a key the reader
     * requires). The reading mappers are not touched.
     *
     * @param format the format of the file
     * @return a new mapper, to write with
     */
    public ObjectMapper forWriting(MapperFormat format) {
        return switch (format) {
            case YAML -> writing(
                YAMLMapper.builder(new AliasExpandingYamlFactory())
                    .disable(YAMLGenerator.Feature.WRITE_DOC_START_MARKER)
                    .enable(YAMLGenerator.Feature.INDENT_ARRAYS_WITH_INDICATOR)
                    .build()
            );
            case TOML -> writing(TomlMapper.builder().build());
            case JSON -> writing(JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build());
        };
    }

    private static <M extends ObjectMapper> M writing(M mapper) {
        mapper.configure(EnumFeature.WRITE_ENUMS_TO_LOWERCASE, true);
        mapper.enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS);
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        return reading(mapper);
    }

    /**
     * Create a new {@link ObjectMapper} with a lazy configuration for the given {@link MapperFormat}.
     *
     * @param format the format of the mapper
     * @return the created {@link ObjectMapper}
     */
    public ObjectMapper createLazy(MapperFormat format) {
        switch (format) {
            case YAML -> {
                return yamlMapperLazy;
            }
            case TOML -> {
                return tomlMapperLazy;
            }
            case JSON -> {
                return jsonMapperLazy;
            }
            default -> throw new IllegalStateException("Unexpected value: " + format);
        }
    }

    /**
     * Create a new {@link ObjectMapper} for the given {@link Path}.
     *
     * @param path the path to create the mapper for
     * @return the created {@link ObjectMapper}
     */
    public ObjectMapper create(Path path) {
        val format = MapperFormat.resolve(path).orElseThrow(() ->
            new ArchiCodeException("The path `%s` doesn't match a handled format.", path)
        );
        return create(format);
    }
}
