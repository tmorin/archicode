package io.morin.archicode.doc;

import io.quarkus.test.junit.QuarkusTest;
import java.util.List;

@QuarkusTest
class MistakeSweepModelTest extends MistakeSweep {

    @Override
    List<String> owned() {
        return MODEL;
    }
}
