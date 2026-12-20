package com.lab981.model;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MeasurementTest {
    @Test void comparesRulerReadings() {
        BigDecimal length = new BigDecimal("2.537");
        assertEquals(new BigDecimal("2.5"), Measurement.reading(length, new BigDecimal("0.1")));
        assertEquals(new BigDecimal("2.54"), Measurement.reading(length, new BigDecimal("0.01")));
        assertEquals(new BigDecimal("0.005"), Measurement.uncertainty(new BigDecimal("0.01")));
    }

    @Test void prefixesAndMagnitude() {
        assertEquals(0, new BigDecimal("2500").compareTo(Measurement.secondsToMilliseconds(new BigDecimal("2.5"))));
        assertEquals(-3, Measurement.orderOfMagnitude(new BigDecimal("0.002")));
        assertEquals(1, Measurement.orderOfMagnitude(new BigDecimal("3.2")));
        assertThrows(IllegalArgumentException.class, () -> Measurement.orderOfMagnitude(BigDecimal.ZERO));
    }
}
