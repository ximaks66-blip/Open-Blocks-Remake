package com.openblocks.feature.fan;

/**
 * Pure airflow math helpers for {@link FanBlockEntity}, decoupled from Minecraft classes for JUnit testing.
 */
public final class FanMath {
    private FanMath() {}

    public static double computeScaledRange(double baseMaxRange, int redstoneSignal) {
        if (baseMaxRange <= 0.0 || redstoneSignal <= 0) {
            return 0.0;
        }
        int clamped = Math.min(15, redstoneSignal);
        return baseMaxRange * (clamped / 15.0);
    }

    public static double computeScaledForce(double baseForce, int redstoneSignal) {
        if (baseForce <= 0.0 || redstoneSignal <= 0) {
            return 0.0;
        }
        int clamped = Math.min(15, redstoneSignal);
        return baseForce * (clamped / 15.0);
    }

    public static double computePushForce(double distance, double effectiveRange, double maxForce) {
        if (effectiveRange <= 0.0 || maxForce <= 0.0 || distance < 0.0) {
            return 0.0;
        }
        double factor = 1.0 - (distance / (effectiveRange + 1.0));
        return factor > 0.0 ? factor * maxForce : 0.0;
    }
}
