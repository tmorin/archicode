package io.morin.archicode.doc;

import io.quarkus.test.junit.QuarkusTest;
import java.util.List;

@QuarkusTest
class MistakeSweepBrightcartTest extends MistakeSweep {

    @Override
    List<String> owned() {
        return BRIGHTCART;
    }
}
