package io.morin.archicode.importer;

import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.Map;

/**
 * A CALM architecture as it was read: nothing of it is left aside, so that what the model of ArchiCode has no place for can be
 * kept.
 *
 * @param document      the whole document
 * @param nodes         the nodes by their {@code unique-id}, in the order of the document
 * @param relationships the relationships by their {@code unique-id}, in the order of the document
 */
public record CalmModel(ObjectNode document, Map<String, ObjectNode> nodes, Map<String, ObjectNode> relationships) {}
