package com.lab981.model;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PhysicsTest {
    private static BigDecimal n(String value) { return new BigDecimal(value); }

    private static void equal(String expected, BigDecimal actual) {
        assertEquals(0, n(expected).compareTo(actual));
    }

    @Test void convertsMeters() {
        equal("250", Unit.CENTIMETERS.convert(n("2.5")));
        equal("2500", Unit.MILLIMETERS.convert(n("2.5")));
        equal("2.5", Unit.METERS.convert(n("2.5")));
    }

    @Test void measuresIdenticalAndReversedMarkers() {
        MeasureModel model = new MeasureModel();
        model.setFirst(n("3.5"));
        equal("0", model.distance());
        model.setSecond(n("1"));
        equal("2.5", model.distance());
        model.setFirst(n("1"));
        model.setSecond(n("3.5"));
        equal("2.5", model.distance());
        model.reset();
        equal("2.5", model.distance());
    }

    @Test void preservesTinyIntervals() {
        MeasureModel model = new MeasureModel();
        model.setFirst(n("0"));
        model.setSecond(n("1e-300"));
        equal("1e-300", model.distance());
    }

    @Test void walksBackAndReturnsToOrigin() {
        WalkModel model = new WalkModel();
        model.move(n("3"));
        model.move(n("-3"));
        equal("6", model.distance());
        equal("0", model.displacement());
        assertTrue(model.challengeComplete());
        model.move(n("-2"));
        equal("-2", model.current());
        equal("-2", model.displacement());
        equal("8", model.distance());
    }

    @Test void invalidMoveLeavesStateIntact() {
        WalkModel model = new WalkModel();
        model.reset(n("-9"));
        assertThrows(IllegalArgumentException.class, () -> model.move(n("-2")));
        equal("-9", model.current());
        equal("0", model.distance());
        assertEquals(1, model.positions().size());
    }

    @Test void tinyMoveAtNonzeroPositionIsPreserved() {
        WalkModel model = new WalkModel();
        model.reset(n("5"));
        model.move(n("1e-300"));
        equal("1e-300", model.distance());
        equal("1e-300", model.displacement());
    }

    @Test void parsesDecimalsAndScientificNotation() {
        equal("-0.025", Numbers.parse(" -2.5e-2 ", n("-10"), n("10")));
        equal("0", Numbers.parse("-0", n("-10"), n("10")));
        equal("1e-300", Numbers.parse("1e-300", n("-10"), n("10")));
    }

    @Test void rejectsMalformedAndExtremeInputs() {
        for (String value : new String[]{"", "NaN", "Infinity", "1e309", "1e-400", "1e9999999999",
                "abc", "2,5", "3.2.1", "0x1p0", "11", "-11"}) {
            assertThrows(IllegalArgumentException.class, () -> Numbers.parse(value, n("-10"), n("10")), value);
        }
    }
}
