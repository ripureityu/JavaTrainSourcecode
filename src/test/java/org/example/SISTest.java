package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SISTest {
    @Test
    void calculateDistance() {
        assertEquals(
                1.0001965729312724E7,
                SIS.calculateDistance(0.000, 90.000, 90.000, 180.000)
        );

    }
}
