package com.openblocks.feature.utility;

/**
 * Pure Java ballistic velocity solver for {@link ItemCannonBlockEntity}
 * decoupled from Minecraft classes for JUnit testing.
 */
public final class BallisticsMath {
    private static final double ITEM_GRAVITY = 0.04;
    private static final double MAX_LAUNCH_SPEED = 2.5;

    private BallisticsMath() {}

    public record Vec3d(double x, double y, double z) {}

    /**
     * Computes an initial launch velocity vector from {@code source} to {@code target}
     * compensating for Minecraft item gravity (~0.04 blocks/tick^2) and clamping speed.
     */
    public static Vec3d computeLaunchVelocity(
            double sx, double sy, double sz,
            double tx, double ty, double tz) {
        double dx = tx - sx;
        double dy = ty - sy;
        double dz = tz - sz;
        double horizDist = Math.hypot(dx, dz);
        double totalDist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (totalDist < 1.0E-4) {
            return new Vec3d(0.0, 0.25, 0.0);
        }

        double flightTicks = Math.clamp(horizDist * 1.15 + 6.0, 6.0, 60.0);
        double vx = dx / flightTicks;
        double vz = dz / flightTicks;
        double vy = (dy / flightTicks) + 0.5 * ITEM_GRAVITY * flightTicks;

        double speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (speed > MAX_LAUNCH_SPEED) {
            double scale = MAX_LAUNCH_SPEED / speed;
            vx *= scale;
            vy *= scale;
            vz *= scale;
        }
        return new Vec3d(vx, vy, vz);
    }
}
