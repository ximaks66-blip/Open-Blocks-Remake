package com.openblocks.feature.utility;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BallisticsMathTest {
    @Test
    void launchVelocityPointsTowardTargetWithGravityCompensation() {
        BallisticsMath.Vec3d v = BallisticsMath.computeLaunchVelocity(0.5, 64.0, 0.5, 10.5, 64.0, -5.5);
        assertTrue(v.x() > 0.0, "Expected positive X velocity toward target");
        assertTrue(v.z() < 0.0, "Expected negative Z velocity toward target");
        assertTrue(v.y() > 0.0, "Expected upward Y velocity to counter item gravity");
        assertFalse(Double.isNaN(v.x()) || Double.isNaN(v.y()) || Double.isNaN(v.z()));
    }

    @Test
    void zeroDistanceReturnsSafeUpwardImpulseWithoutNaN() {
        BallisticsMath.Vec3d v = BallisticsMath.computeLaunchVelocity(5.0, 70.0, 5.0, 5.0, 70.0, 5.0);
        assertTrue(v.y() > 0.0);
        assertFalse(Double.isNaN(v.x()) || Double.isNaN(v.y()) || Double.isNaN(v.z()));
    }

    @Test
    void extremeDistanceClampsLaunchSpeed() {
        BallisticsMath.Vec3d v = BallisticsMath.computeLaunchVelocity(0.0, 64.0, 0.0, 10000.0, 200.0, 10000.0);
        double speed = Math.sqrt(v.x() * v.x() + v.y() * v.y() + v.z() * v.z());
        assertTrue(speed <= 2.50001, "Launch speed must be clamped to MAX_LAUNCH_SPEED");
    }
}
