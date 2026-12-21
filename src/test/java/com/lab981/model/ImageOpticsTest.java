package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ImageOpticsTest {
    @Test void realVirtualAndFocalLimit() {
        var lens=new ImageOptics(ImageOptics.Type.CONVERGING_LENS,.2,.1,.04);
        assertEquals(.2,lens.imageDistance().orElseThrow(),1e-12);
        assertEquals(-1,lens.magnification().orElseThrow(),1e-12);
        var magnifier=new ImageOptics(ImageOptics.Type.CONVERGING_LENS,.05,.1,.04);
        assertEquals(-.1,magnifier.imageDistance().orElseThrow(),1e-12);
        assertEquals(2,magnifier.magnification().orElseThrow(),1e-12);
        assertTrue(new ImageOptics(ImageOptics.Type.CONVERGING_LENS,.1,.1,.04).imageDistance().isEmpty());
        assertTrue(new ImageOptics(ImageOptics.Type.CONCAVE_MIRROR,.1,.1,.04).imageDistance().isEmpty());
        for(var type : new ImageOptics.Type[]{ImageOptics.Type.DIVERGING_LENS,ImageOptics.Type.CONVEX_MIRROR}) {
            assertTrue(new ImageOptics(type,.2,.1,.04).imageDistance().orElseThrow()<0);
        }
    }
}
