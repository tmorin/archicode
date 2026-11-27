package io.morin.archicode.resource.element;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.SerializableString;
import com.fasterxml.jackson.core.util.JsonParserDelegate;
import com.fasterxml.jackson.core.util.JsonParserSequence;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.deser.BeanDeserializerModifier;
import com.fasterxml.jackson.databind.deser.std.DelegatingDeserializer;
import com.fasterxml.jackson.databind.exc.InvalidTypeIdException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.BeanPropertyWriter;
import com.fasterxml.jackson.databind.ser.BeanSerializerModifier;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.databind.util.TokenBuffer;
import io.morin.archicode.resource.element.application.Application;
import io.morin.archicode.resource.element.technology.Technology;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import lombok.val;

/**
 * Reads a {@link Node}: the kind is checked against what the parent holds (or against what the layer holds at its top), the
 * keys against the table of the kind ({@link NodeKinds}), and the rest is read as a bean by the deserializer Jackson builds for
 * the class. The refusals are the ones Jackson gave when each kind was a class, so that {@code ArchiCodeException} says the
 * same sentences: an {@link InvalidTypeIdException} for a kind that is missing, unknown or not held, an
 * {@link UnrecognizedPropertyException} for a key the kind does not take. Both carry the place of the token, and the path is
 * added by the readers of the fields and of the lists that hold the node.
 * <p>
 * The parent reaches the children by an attribute of the call ({@link #PARENT}), set around the reading of the bean and put
 * back after it; the layer, which says what the top holds, is an attribute the caller of the call sets ({@link #LAYER}). The
 * deserializer is put around the default one by {@link #module()}, which also keeps the writer from writing a key the kind of
 * a node does not take.
 */
public class NodeDeserializer extends DelegatingDeserializer {

    /** The attribute that holds the layer, {@code application} or {@code technology}, when no parent is being read. */
    public static final String LAYER = NodeDeserializer.class.getName() + ".layer";

    /** The value of {@link #LAYER} for a node read on its own, a manifest: any kind of the table is held. */
    public static final String ANY = "*";

    /** The attribute that holds the kind of the node whose children are being read. */
    public static final String PARENT = NodeDeserializer.class.getName() + ".parent";

    private static final String KIND = "kind";

    /** The keys every element takes. */
    private static final List<String> ELEMENT_KEYS = List.of(
        "id",
        "type",
        "name",
        "description",
        "qualifiers",
        "tags",
        "relationships",
        "replaces"
    );

    NodeDeserializer(JsonDeserializer<?> delegate) {
        super(delegate);
    }

    /**
     * The module that puts this deserializer around the one of {@link Node}.
     *
     * @return the module, to register on a mapper
     */
    public static SimpleModule module() {
        val module = new SimpleModule("node-deserializer");
        module.setDeserializerModifier(
            new BeanDeserializerModifier() {
                @Override
                public JsonDeserializer<?> modifyDeserializer(
                    DeserializationConfig config,
                    BeanDescription beanDesc,
                    JsonDeserializer<?> deserializer
                ) {
                    // the bean of a class that has a builder is read by the builder, which is the class Jackson describes here
                    val type = beanDesc.getBeanClass();
                    if (Node.NodeBuilder.class.isAssignableFrom(type)) {
                        return new NodeDeserializer(deserializer);
                    }
                    if (Application.ApplicationBuilder.class.isAssignableFrom(type)) {
                        return new OfLayer(deserializer, "application");
                    }
                    if (Technology.TechnologyBuilder.class.isAssignableFrom(type)) {
                        return new OfLayer(deserializer, "technology");
                    }
                    return deserializer;
                }
            }
        );
        module.setSerializerModifier(
            new BeanSerializerModifier() {
                @Override
                public List<BeanPropertyWriter> changeProperties(
                    SerializationConfig config,
                    BeanDescription beanDesc,
                    List<BeanPropertyWriter> properties
                ) {
                    if (beanDesc.getBeanClass() == Node.class) {
                        properties.replaceAll(
                            property ->
                                switch (property.getName()) {
                                    case "elements", "applications", "uses" -> new OfTheKind(property);
                                    default -> property;
                                }
                        );
                    }
                    return properties;
                }
            }
        );
        return module;
    }

    @Override
    protected JsonDeserializer<?> newDelegatingInstance(JsonDeserializer<?> newDelegatee) {
        return new NodeDeserializer(newDelegatee);
    }

    /** A node is an object whose kind is a field of it: the type information the class declares is for the writer. */
    @Override
    public Object deserializeWithType(JsonParser p, DeserializationContext ctxt, TypeDeserializer typeDeserializer)
        throws IOException {
        return deserialize(p, ctxt);
    }

    @Override
    public Object deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        var token = p.currentToken();
        if (token == JsonToken.VALUE_NULL) {
            return null;
        }
        // a YAML tag (`!<system>`) is the kind of the node when it is written, and read the same way
        String kind = null;
        var tagged = false;
        if (token == JsonToken.START_OBJECT) {
            if (p.canReadTypeId() && p.getTypeId() != null) {
                kind = String.valueOf(p.getTypeId());
                tagged = true;
            }
            token = p.nextToken();
        } else if (token == JsonToken.START_ARRAY) {
            // a list is no node (the array form of a type id is not read)
            return ctxt.handleUnexpectedToken(Node.class, p);
        }
        val parent = (String) ctxt.getAttribute(PARENT);
        val held = parent == null ? atTheTop((String) ctxt.getAttribute(LAYER)) : sorted(NodeKinds.holds(parent));
        val type = TypeFactory.defaultInstance().constructType(Node.class);
        if (token != null && !token.isStructStart() && token != JsonToken.FIELD_NAME) {
            // a text, a number: it has no kind
            throw missingKind(p, type, held);
        }

        TokenBuffer buffer = ctxt.bufferForInputBuffering(p);
        for (; kind == null && token == JsonToken.FIELD_NAME; token = p.nextToken()) {
            val name = p.currentName();
            p.nextToken();
            if (KIND.equals(name)) {
                kind = p.getValueAsString();
                if (kind != null) {
                    break;
                }
            }
            buffer.writeFieldName(name);
            buffer.copyCurrentStructure(p);
        }
        if (kind == null) {
            throw missingKind(p, type, held);
        }
        if (!held.contains(kind)) {
            throw InvalidTypeIdException.from(
                p,
                "Could not resolve type id '" +
                    kind +
                    "' as a subtype of `" +
                    Node.class.getName() +
                    "`: known type ids = " +
                    held,
                type,
                kind
            );
        }
        buffer.writeFieldName(KIND);
        buffer.writeString(kind);
        if (!tagged) {
            p.clearCurrentToken();
        }
        val keys = keysOf(kind);
        val fail = ctxt.isEnabled(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        val keyed = new KeyFilter(JsonParserSequence.createFlattened(true, buffer.asParser(p), p), p, keys, fail);
        keyed.nextToken();
        ctxt.setAttribute(PARENT, kind);
        try {
            return _delegatee.deserialize(keyed, ctxt);
        } finally {
            ctxt.setAttribute(PARENT, parent);
        }
    }

    private static InvalidTypeIdException missingKind(JsonParser p, JavaType type, List<String> held) {
        return InvalidTypeIdException.from(
            p,
            "Could not resolve subtype of " +
                type +
                ": missing type id property '" +
                KIND +
                "'; known type ids = " +
                held,
            type,
            null
        );
    }

    private static List<String> atTheTop(String layer) {
        if (ANY.equals(layer)) {
            return sorted(new ArrayList<>(NodeKinds.kinds().keySet()));
        }
        if (layer != null) {
            return sorted(NodeKinds.heldAtTheTop(layer));
        }
        return sorted(
            NodeKinds.kinds()
                .keySet()
                .stream()
                .filter(kind -> NodeKinds.kinds().get(kind).top())
                .toList()
        );
    }

    private static List<String> sorted(List<String> kinds) {
        return kinds.stream().sorted().toList();
    }

    /** The keys a node of the kind takes: those of every element, its children if it holds any, and its own. */
    private static List<String> keysOf(String kind) {
        return Stream.of(
            ELEMENT_KEYS.stream(),
            NodeKinds.holdsAnything(kind) ? Stream.of("elements") : Stream.<String>empty(),
            NodeKinds.keysOf(kind).stream()
        )
            .flatMap(keys -> keys)
            .toList();
    }

    /** Writes a key of a node only for the kinds whose row of the table takes it, even when the mapper writes the empty sets. */
    private static final class OfTheKind extends BeanPropertyWriter {

        OfTheKind(BeanPropertyWriter base) {
            super(base);
        }

        @Override
        public void serializeAsField(Object bean, JsonGenerator generator, SerializerProvider provider)
            throws Exception {
            if (takes(((Node) bean).getKind())) {
                super.serializeAsField(bean, generator, provider);
            }
        }

        private boolean takes(String kind) {
            return switch (getName()) {
                case "elements" -> NodeKinds.holdsAnything(kind);
                case "applications" -> NodeKinds.hostsApplications(kind);
                default -> NodeKinds.usesElements(kind);
            };
        }
    }

    /** Reads a layer: the nodes it holds at its top are those its table row says, which the reader of a node is told by {@link #LAYER}. */
    private static final class OfLayer extends DelegatingDeserializer {

        private final String layer;

        OfLayer(JsonDeserializer<?> delegate, String layer) {
            super(delegate);
            this.layer = layer;
        }

        @Override
        protected JsonDeserializer<?> newDelegatingInstance(JsonDeserializer<?> newDelegatee) {
            return new OfLayer(newDelegatee, layer);
        }

        @Override
        public Object deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            val before = ctxt.getAttribute(LAYER);
            ctxt.setAttribute(LAYER, layer);
            try {
                return _delegatee.deserialize(p, ctxt);
            } finally {
                ctxt.setAttribute(LAYER, before);
            }
        }
    }

    /**
     * The tokens of the node, as the bean reads them, without a key the kind does not take: such a key is refused when the
     * reader fails on unknown keys, and left out, value included, when it does not. The kind goes through, it is a field of the
     * bean.
     */
    private static final class KeyFilter extends JsonParserDelegate {

        private final JsonParser source;
        private final List<String> keys;
        private final boolean fail;
        private int depth = 1;

        /** {@code source} is the parser the tokens come from: a key read before the kind is reported where it is, as the reader of a type id does. */
        KeyFilter(JsonParser delegate, JsonParser source, List<String> keys, boolean fail) {
            super(delegate);
            this.source = source;
            this.keys = keys;
            this.fail = fail;
        }

        @Override
        public JsonToken nextToken() throws IOException {
            JsonToken token = delegate.nextToken();
            while (token != null && skipsForeignKey(token)) {
                token = delegate.nextToken();
            }
            return token;
        }

        /** Follows the depth of the token; true when the token is a key of the node that this reader leaves out (its value is skipped), or refused when {@code fail}. */
        private boolean skipsForeignKey(JsonToken token) throws IOException {
            if (token == JsonToken.START_OBJECT || token == JsonToken.START_ARRAY) {
                depth++;
            } else if (token == JsonToken.END_OBJECT || token == JsonToken.END_ARRAY) {
                depth--;
            } else if (token == JsonToken.FIELD_NAME && depth == 1) {
                val name = delegate.currentName();
                if (!KIND.equals(name) && !keys.contains(name)) {
                    delegate.nextToken();
                    if (fail) {
                        throw UnrecognizedPropertyException.from(source, Node.class, name, new ArrayList<Object>(keys));
                    }
                    delegate.skipChildren();
                    return true;
                }
            }
            return false;
        }

        @Override
        public JsonParser skipChildren() throws IOException {
            val token = currentToken();
            if (token == JsonToken.START_OBJECT || token == JsonToken.START_ARRAY) {
                delegate.skipChildren();
                depth--;
            }
            return this;
        }

        @Override
        public String nextFieldName() throws IOException {
            return nextToken() == JsonToken.FIELD_NAME ? currentName() : null;
        }

        @Override
        public boolean nextFieldName(SerializableString str) throws IOException {
            return nextToken() == JsonToken.FIELD_NAME && str.getValue().equals(currentName());
        }

        @Override
        public JsonToken nextValue() throws IOException {
            val token = nextToken();
            return token == JsonToken.FIELD_NAME ? nextToken() : token;
        }

        @Override
        public String nextTextValue() throws IOException {
            return nextToken() == JsonToken.VALUE_STRING ? getText() : null;
        }

        @Override
        public int nextIntValue(int defaultValue) throws IOException {
            return nextToken() == JsonToken.VALUE_NUMBER_INT ? getIntValue() : defaultValue;
        }

        @Override
        public long nextLongValue(long defaultValue) throws IOException {
            return nextToken() == JsonToken.VALUE_NUMBER_INT ? getLongValue() : defaultValue;
        }

        @Override
        public Boolean nextBooleanValue() throws IOException {
            val token = nextToken();
            return token == JsonToken.VALUE_TRUE ? Boolean.TRUE : token == JsonToken.VALUE_FALSE ? Boolean.FALSE : null;
        }
    }
}
