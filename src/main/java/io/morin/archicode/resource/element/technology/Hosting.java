package io.morin.archicode.resource.element.technology;

import java.util.Set;

/**
 * What an element of the technology layer that hosts applications says: the references of the applications deployed on it.
 */
public interface Hosting {
    Set<String> getApplications();
}
