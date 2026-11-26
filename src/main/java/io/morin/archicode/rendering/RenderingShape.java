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
        return valueOf(
            item
                .getElement()
                .getTags()
                .getOrDefault(ViewRenderer.TAG_RENDERING_SHAPE, declared == null ? getDefault(item).name() : declared)
                .toUpperCase(Locale.ROOT)
        );
    }
}
