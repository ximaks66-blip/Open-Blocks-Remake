package com.openblocks.feature.fan;

/**
 * Pure airflow math helpers for {@link FanBlockEntity}, decoupled from Minecraft classes for JUnit testing.
 */
public final class FanMath {
    private FanMath() {}

    public static double computePushForce(double distance, double effectiveRange, double maxForce) {
        if (effectiveRange <= 0.0 || maxForce <= 0.0 || distance < 0.0) {
            return 0.0;
        }
        double factor = 1.0 - (distance / (effectiveRange + 1.0));
        return factor > 0.0 ? factor * maxForce : 0.0;
    }
}
