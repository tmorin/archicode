package io.morin.archicode.resource.element;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.morin.archicode.MapperFactory;
import io.morin.archicode.MapperFormat;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.Test;

/**
 * The hash of one element of each kind and the text it writes, recorded as literals: the order of the outputs that
 * follow the hash and the keys of a written manifest do not change with the model of the nodes.
 */
class NodeModelGoldenTest {

    private static final ObjectMapper YAML = new MapperFactory().create(MapperFormat.YAML);

    private static final List<String> KINDS = List.of(
        "solution",
        "system",
        "container",
        "component",
        "person",
        "environment",
        "node"
    );

    private static Set<String> set(String... values) {
        return new LinkedHashSet<>(List.of(values));
    }

    @SneakyThrows
    private static String resource(String name) {
        try (InputStream in = NodeModelGoldenTest.class.getResourceAsStream("/node-model/" + name)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /** One element of each kind, every field set, children and applications included. */
    private static Map<String, Node> nodes() {
        val tags = new LinkedHashMap<String, String>();
        tags.put("shape", "box");
        tags.put("zone", "internal");
        val component = node(
            "component",
            "a_component",
            "A component",
            "The leaf of the application tree.",
            set("Java"),
            tags
        ).build();
        val container = node(
            "container",
            "a_container",
            "A container",
            "Holds components.",
            set("Quarkus", "REST"),
            tags
        )
            .elements(Set.of(component))
            .build();
        val system = node("system", "a_system", "A system", "Holds containers.", set("Internal"), tags)
            .elements(Set.of(container))
            .build();
        val solution = node("solution", "a_solution", "A solution", "Holds systems.", set("Core"), tags)
            .elements(Set.of(system))
            .build();
        val person = node("person", "a_person", "A person", "Uses the system.", set("Customer"), tags).build();
        val inner = Node.builder()
            .kind("node")
            .id("an_inner_node")
            .name("An inner node")
            .applications(set("a_container"))
            .build();
        val node = node("node", "a_node", "A node", "Hosts applications.", set("Linux"), tags)
            .applications(set("a_system", "a_container"))
            .elements(Set.of(inner))
            .build();
        val environment = node(
            "environment",
            "an_environment",
            "An environment",
            "Holds nodes.",
            set("Production"),
            tags
        )
            .uses(set("another_environment"))
            .elements(Set.of(node))
            .build();
        val all = new LinkedHashMap<String, Node>();
        all.put("solution", solution);
        all.put("system", system);
        all.put("container", container);
        all.put("component", component);
        all.put("person", person);
        all.put("environment", environment);
        all.put("node", node);
        return all;
    }

    private static Node.NodeBuilder<?, ?> node(
        String kind,
        String id,
        String name,
        String description,
        Set<String> qualifiers,
        Map<String, String> tags
    ) {
        return Node.builder().kind(kind).id(id).name(name).description(description).qualifiers(qualifiers).tags(tags);
    }

    @Test
    @SneakyThrows
    void theHashOfEachKindIsTheOneOfTheOldClasses() {
        val recorded = new ObjectMapper().readTree(resource("hashes.json"));
        val nodes = nodes();
        for (val kind : KINDS) {
            assertEquals(recorded.get(kind).asInt(), nodes.get(kind).hashCode(), "hash of " + kind);
        }
    }

    @Test
    @SneakyThrows
    void theTextEachKindWritesIsTheOneOfTheOldClasses() {
        val nodes = nodes();
        val actual = new StringBuilder();
        for (val kind : KINDS) {
            actual
                .append("# kind: ")
                .append(kind)
                .append('\n')
                .append(YAML.writerFor(Node.class).writeValueAsString(nodes.get(kind)));
        }
        assertEquals(resource("written.yaml"), actual.toString());
    }
}
