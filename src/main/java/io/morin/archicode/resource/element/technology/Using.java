package io.morin.archicode.resource.element.technology;

import java.util.Set;

/**
 * What an element of the technology layer that uses other elements says: the references of the elements it uses.
 */
public interface Using {
    Set<String> getUses();
}
