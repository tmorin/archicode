package io.morin.archicode.resource.workspace;

import io.morin.archicode.MapperFactory;
import io.morin.archicode.MapperFormat;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class NodeTypeReadTest {

    private final MapperFactory mapperFactory = new MapperFactory();

    @Test
    @SneakyThrows
    void shouldReadTheDeclaredNodeTypes() {
        val yaml = """
        node-types:
          cluster:
            label: Cluster
            shape: cloud
            holds: [vm, datacentre]
            layer: technology
          vm:
            label: VM
        """;
        val settings = mapperFactory.create(MapperFormat.YAML).readValue(yaml, Settings.class);
        val cluster = settings.getNodeTypes().get("cluster");
        Assertions.assertEquals("Cluster", cluster.getLabel());
        Assertions.assertEquals("cloud", cluster.getShape());
        Assertions.assertEquals(java.util.List.of("vm", "datacentre"), java.util.List.copyOf(cluster.getHolds()));
        Assertions.assertEquals(Settings.NodeType.Layer.TECHNOLOGY, cluster.getLayer());
        Assertions.assertNull(settings.getNodeTypes().get("vm").getHolds());
    }

    @Test
    @SneakyThrows
    void shouldNotFailOnAnAbsentLabel() {
        val settings = mapperFactory
            .create(MapperFormat.YAML)
            .readValue("node-types:\n  cluster:\n    shape: cloud\n", Settings.class);
        Assertions.assertNull(settings.getNodeTypes().get("cluster").getLabel());
    }

    @Test
    @SneakyThrows
    void shouldNotWriteTheBlockWhenThereIsNone() {
        val tree = mapperFactory.create(MapperFormat.YAML).valueToTree(Settings.builder().build());
        Assertions.assertFalse(tree.has("node-types"));
    }

    @Test
    @SneakyThrows
    void shouldReadTheTypeOfAnElement() {
        val yaml = """
        kind: "node"
        id: "grid"
        name: "Grid"
        type: "cluster"
        """;
        val node = read(yaml);
        Assertions.assertEquals("cluster", node.getType());
        val untyped = read("kind: \"node\"\nid: \"a\"\n");
        Assertions.assertNull(untyped.getType());
    }

    @SneakyThrows
    private io.morin.archicode.resource.element.Node read(String yaml) {
        return mapperFactory
            .create(MapperFormat.YAML)
            .readerFor(io.morin.archicode.resource.element.Node.class)
            .withAttribute(
                io.morin.archicode.resource.element.NodeDeserializer.LAYER,
                io.morin.archicode.resource.element.NodeDeserializer.ANY
            )
            .readValue(yaml);
    }
}
