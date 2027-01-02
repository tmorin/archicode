package io.morin.archicode.export;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.morin.archicode.workspace.Removal;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CalmMapperTest {

    @Test
    void shouldTellADeclaredReferenceThatHasNoNodeAndWasNotRemoved() {
        // `shop` has its node, `bank` was removed in its layer only, and `lost` has neither
        assertEquals(
            Set.of("application:lost", "technology:bank"),
            CalmMapper.unwritten(
                Map.of("application", Set.of("shop", "bank", "lost"), "technology", Set.of("bank")),
                Set.of("application:shop"),
                Set.of(new Removal.Ref("application", "bank"))
            )
        );
    }
}
