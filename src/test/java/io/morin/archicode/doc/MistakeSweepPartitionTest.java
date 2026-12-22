package io.morin.archicode.doc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;

/** The groups of the mistake sweep together are the shipped workspaces, each in one group. */
class MistakeSweepPartitionTest {

    @Test
    void shouldSweepEveryShippedWorkspaceInExactlyOneClass() {
        var all = new ArrayList<String>();
        all.addAll(MistakeSweep.EXAMPLES);
        all.addAll(MistakeSweep.BRIGHTCART);
        all.addAll(MistakeSweep.MODEL);
        assertEquals(ShippedFilesTest.workspaces(), all.stream().sorted().toList());
    }
}
