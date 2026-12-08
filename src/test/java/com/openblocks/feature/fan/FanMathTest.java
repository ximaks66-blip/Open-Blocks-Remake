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

    @Test
    void redstoneSignalScalesRangeAndForceProportionally() {
        assertEquals(0.0, FanMath.computeScaledRange(10.0, 0), 1e-6);
        assertEquals(10.0, FanMath.computeScaledRange(10.0, 15), 1e-6);
        assertEquals(10.0, FanMath.computeScaledRange(10.0, 20), 1e-6);
        assertEquals(5.0, FanMath.computeScaledRange(15.0, 5), 1e-6);

        assertEquals(0.0, FanMath.computeScaledForce(0.05, 0), 1e-6);
        assertEquals(0.05, FanMath.computeScaledForce(0.05, 15), 1e-6);
        assertEquals(0.02, FanMath.computeScaledForce(0.06, 5), 1e-6);
    }
}
