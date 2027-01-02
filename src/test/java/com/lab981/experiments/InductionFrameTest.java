package com.lab981.experiments;

import com.lab981.model.Induction;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InductionFrameTest {
    private InductionFrame frame(double speed, int degrees, boolean closed) {
        var coil = new Induction(-.4, speed, 100, .02, Math.toRadians(degrees), .1, 10, closed);
        return InductionFrame.sample(1, coil, 0, 4, false);
    }

    @Test void compareAtTheSameInitialPosition() {
        var aligned = frame(.2, 0, true);
        assertTrue(aligned.editable());
        assertTrue(aligned.flux() > 0);
        assertEquals(-1, aligned.sense());
        var reverse = frame(-.2, 0, true);
        assertEquals(-aligned.emf(), reverse.emf());
        assertEquals(1, reverse.sense());
        var across = frame(.2, 90, true);
        assertEquals(0, across.flux());
        assertEquals(0, across.emf());
        assertEquals(0, across.sense());
        var open = frame(.2, 0, false);
        assertEquals(aligned.emf(), open.emf());
        assertEquals(0, open.current());
        assertEquals(0, open.sense());
        assertEquals(0, frame(0, 0, true).sense());
    }

    @Test void seekingResamplesTheModelAndLocksEdits() {
        var coil = new Induction(-.4, .2, 100, .02, 0, .1, 10, true);
        var later = InductionFrame.sample(7, coil, 3, 4, false);
        assertEquals(.2, later.position(), 1e-12);
        assertEquals(coil.emf(3), later.emf());
        assertEquals(1, later.sense());
        assertFalse(later.editable());
        assertFalse(InductionFrame.sample(8, coil, 0, 4, true).editable());
        assertEquals(-1, InductionFrame.sample(9, coil, 1, 4, false).sense());
        assertEquals(21, later.encode("-").split("\t").length);
    }

    @Test void onlyKnownFiniteEditsAreDecoded() {
        assertEquals("induction.position", InductionViewer.Edit.parse("E\t1\t4\tposition\t0.25").parameter());
        for (String bad : new String[]{"angle\tNaN", "position\tInfinity", "speed\t0", "angle\t0\textra"})
            assertThrows(IllegalArgumentException.class, () -> InductionViewer.Edit.parse("E\t1\t4\t" + bad));
    }
}
