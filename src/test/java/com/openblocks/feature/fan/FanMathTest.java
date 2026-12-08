package com.openblocks.feature.fan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FanMathTest {

    @Test
    void pushForceDecreasesWithDistanceAndRespectsBounds() {
        double maxForce = 0.05;
        double range = 10.0;

        assertEquals(maxForce, FanMath.computePushForce(0.0, range, maxForce), 1e-6);

        double midForce = FanMath.computePushForce(5.0, range, maxForce);
        assertTrue(midForce > 0.0 && midForce < maxForce);

        double farForce = FanMath.computePushForce(10.0, range, maxForce);
        assertTrue(farForce > 0.0 && farForce < midForce);

        assertEquals(0.0, FanMath.computePushForce(11.0, range, maxForce), 1e-6);
        assertEquals(0.0, FanMath.computePushForce(-1.0, range, maxForce), 1e-6);
        assertEquals(0.0, FanMath.computePushForce(1.0, 0.0, maxForce), 1e-6);
        assertEquals(0.0, FanMath.computePushForce(1.0, range, 0.0), 1e-6);
    }
}
