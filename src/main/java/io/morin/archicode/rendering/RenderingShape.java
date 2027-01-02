package io.morin.archicode.rendering;

import io.morin.archicode.viewpoint.Item;
import java.util.Locale;
import lombok.val;

public enum RenderingShape {
    DATABASE,
    RECTANGLE,
    PERSON,
    QUEUE,
    NODE;

    public static RenderingShape getDefault() {
        return RECTANGLE;
    }

    public static RenderingShape getDefault(Item item) {
        if (item.getKind() == Item.Kind.PERSON) {
            return PERSON;
        }
        return getDefault();
    }

    /**
     * The shape of an atomic box: the tag {@code rendering-shape} of its element, else the shape its type declares, else the
     * default of its kind.
     *
     * @param item the item
     * @return the shape
     * @throws IllegalArgumentException for a tag that is not the name of a shape
     */
    public static RenderingShape of(Item item) {
        val declared = item.getLook().shape();
        // a tag with no value (`rendering-shape:`) chooses no shape
        val tagged = item.getElement().getTags().get(ViewRenderer.TAG_RENDERING_SHAPE);
        val byType = declared == null ? getDefault(item).name() : declared;
        return valueOf((tagged == null ? byType : tagged).toUpperCase(Locale.ROOT));
    }
}
