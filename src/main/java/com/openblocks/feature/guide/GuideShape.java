package com.openblocks.feature.guide;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Pure Java geometry generator for Building Guide shapes (decoupled from Minecraft for JUnit testing).
 */
public enum GuideShape {
    SPHERE,
    HOLLOW_SPHERE,
    CYLINDER,
    DOME,
    CUBOID,
    TRIANGLE,
    HEXAGON,
    AXES;

    public record Vec3iPos(int x, int y, int z) {}

    public GuideShape next() {
        GuideShape[] values = values();
        return values[(ordinal() + 1) % values.length];
    }

    public List<Vec3iPos> generatePoints(int rx, int ry, int rz) {
        int sizeX = Math.max(1, rx);
        int sizeY = Math.max(1, ry);
        int sizeZ = Math.max(1, rz);

        return switch (this) {
            case SPHERE -> generateEllipsoid(sizeX, sizeY, sizeZ, false, false);
            case HOLLOW_SPHERE -> generateEllipsoid(sizeX, sizeY, sizeZ, true, false);
            case DOME -> generateEllipsoid(sizeX, sizeY, sizeZ, true, true);
            case CYLINDER -> generateCylinder(sizeX, sizeY, sizeZ);
            case CUBOID -> generateCuboid(sizeX, sizeY, sizeZ);
            case TRIANGLE -> generatePolygon(sizeX, sizeZ, 3);
            case HEXAGON -> generatePolygon(sizeX, sizeZ, 6);
            case AXES -> generateAxes(sizeX, sizeY, sizeZ);
        };
    }

    private static List<Vec3iPos> generateEllipsoid(int rx, int ry, int rz, boolean hollow, boolean dome) {
        List<Vec3iPos> points = new ArrayList<>();
        double rx2 = (rx + 0.5) * (rx + 0.5);
        double ry2 = (ry + 0.5) * (ry + 0.5);
        double rz2 = (rz + 0.5) * (rz + 0.5);

        int minY = dome ? 0 : -ry;
        for (int x = -rx; x <= rx; x++) {
            for (int y = minY; y <= ry; y++) {
                for (int z = -rz; z <= rz; z++) {
                    if (x == 0 && y == 0 && z == 0) {
                        continue;
                    }
                    double dist = (x * x) / rx2 + (y * y) / ry2 + (z * z) / rz2;
                    if (dist <= 1.0) {
                        if (!hollow) {
                            points.add(new Vec3iPos(x, y, z));
                        } else {
                            boolean edge = isOutsideEllipsoid(x + 1, y, z, rx2, ry2, rz2)
                                || isOutsideEllipsoid(x - 1, y, z, rx2, ry2, rz2)
                                || isOutsideEllipsoid(x, y + 1, z, rx2, ry2, rz2)
                                || isOutsideEllipsoid(x, y - 1, z, rx2, ry2, rz2)
                                || isOutsideEllipsoid(x, y, z + 1, rx2, ry2, rz2)
                                || isOutsideEllipsoid(x, y, z - 1, rx2, ry2, rz2);
                            if (edge) {
                                points.add(new Vec3iPos(x, y, z));
                            }
                        }
                    }
                }
            }
        }
        return points;
    }

    private static boolean isOutsideEllipsoid(int x, int y, int z, double rx2, double ry2, double rz2) {
        return (x * x) / rx2 + (y * y) / ry2 + (z * z) / rz2 > 1.0;
    }

    private static List<Vec3iPos> generateCylinder(int rx, int ry, int rz) {
        List<Vec3iPos> points = new ArrayList<>();
        double rx2 = (rx + 0.5) * (rx + 0.5);
        double rz2 = (rz + 0.5) * (rz + 0.5);
        for (int x = -rx; x <= rx; x++) {
            for (int z = -rz; z <= rz; z++) {
                double dist = (x * x) / rx2 + (z * z) / rz2;
                if (dist <= 1.0) {
                    boolean edge = ((x + 1) * (x + 1)) / rx2 + (z * z) / rz2 > 1.0
                        || ((x - 1) * (x - 1)) / rx2 + (z * z) / rz2 > 1.0
                        || (x * x) / rx2 + ((z + 1) * (z + 1)) / rz2 > 1.0
                        || (x * x) / rx2 + ((z - 1) * (z - 1)) / rz2 > 1.0;
                    if (edge) {
                        for (int y = -ry; y <= ry; y++) {
                            points.add(new Vec3iPos(x, y, z));
                        }
                    }
                }
            }
        }
        return points;
    }

    private static List<Vec3iPos> generateCuboid(int rx, int ry, int rz) {
        List<Vec3iPos> points = new ArrayList<>();
        for (int x = -rx; x <= rx; x++) {
            for (int y = -ry; y <= ry; y++) {
                for (int z = -rz; z <= rz; z++) {
                    if (x == 0 && y == 0 && z == 0) {
                        continue;
                    }
                    if (Math.abs(x) == rx || Math.abs(y) == ry || Math.abs(z) == rz) {
                        points.add(new Vec3iPos(x, y, z));
                    }
                }
            }
        }
        return points;
    }

    private static List<Vec3iPos> generatePolygon(int rx, int rz, int sides) {
        Set<Vec3iPos> unique = new LinkedHashSet<>();
        int[] vx = new int[sides];
        int[] vz = new int[sides];
        for (int i = 0; i < sides; i++) {
            double angle = (2.0 * Math.PI * i) / sides;
            vx[i] = (int) Math.round(Math.cos(angle) * rx);
            vz[i] = (int) Math.round(Math.sin(angle) * rz);
        }
        for (int i = 0; i < sides; i++) {
            int next = (i + 1) % sides;
            plotLine2D(vx[i], vz[i], vx[next], vz[next], unique);
        }
        return new ArrayList<>(unique);
    }

    private static void plotLine2D(int x0, int z0, int x1, int z1, Set<Vec3iPos> out) {
        int steps = Math.max(Math.abs(x1 - x0), Math.abs(z1 - z0));
        if (steps == 0) {
            out.add(new Vec3iPos(x0, 0, z0));
            return;
        }
        for (int s = 0; s <= steps; s++) {
            double t = (double) s / (double) steps;
            int x = (int) Math.round(x0 + t * (x1 - x0));
            int z = (int) Math.round(z0 + t * (z1 - z0));
            out.add(new Vec3iPos(x, 0, z));
        }
    }

    private static List<Vec3iPos> generateAxes(int rx, int ry, int rz) {
        List<Vec3iPos> points = new ArrayList<>();
        for (int x = -rx; x <= rx; x++) {
            if (x != 0) points.add(new Vec3iPos(x, 0, 0));
        }
        for (int y = -ry; y <= ry; y++) {
            if (y != 0) points.add(new Vec3iPos(0, y, 0));
        }
        for (int z = -rz; z <= rz; z++) {
            if (z != 0) points.add(new Vec3iPos(0, 0, z));
        }
        return points;
    }
}
