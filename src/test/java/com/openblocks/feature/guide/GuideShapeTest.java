package com.openblocks.feature.guide;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class GuideShapeTest {
    @Test
    void nextCyclesThroughAllShapes() {
        GuideShape current = GuideShape.SPHERE;
        for (int i = 0; i < GuideShape.values().length; i++) {
            current = current.next();
        }
        assertEquals(GuideShape.SPHERE, current);
    }

    @Test
    void sphereGeneratesSymmetricPointsAndExcludesOrigin() {
        List<GuideShape.Vec3iPos> points = GuideShape.SPHERE.generatePoints(2, 2, 2);
        assertFalse(points.isEmpty());
        assertFalse(points.contains(new GuideShape.Vec3iPos(0, 0, 0)));
        assertTrue(points.contains(new GuideShape.Vec3iPos(2, 0, 0)));
        assertTrue(points.contains(new GuideShape.Vec3iPos(-2, 0, 0)));
        assertTrue(points.contains(new GuideShape.Vec3iPos(0, 2, 0)));
        assertTrue(points.contains(new GuideShape.Vec3iPos(0, -2, 0)));
    }

    @Test
    void domeOnlyGeneratesUpperHemisphere() {
        List<GuideShape.Vec3iPos> points = GuideShape.DOME.generatePoints(3, 3, 3);
        assertFalse(points.isEmpty());
        assertTrue(points.stream().allMatch(pos -> pos.y() >= 0));
    }

    @Test
    void axesGenerateThreeOrthogonalRays() {
        List<GuideShape.Vec3iPos> points = GuideShape.AXES.generatePoints(2, 3, 4);
        assertTrue(points.contains(new GuideShape.Vec3iPos(2, 0, 0)));
        assertTrue(points.contains(new GuideShape.Vec3iPos(-2, 0, 0)));
        assertTrue(points.contains(new GuideShape.Vec3iPos(0, 3, 0)));
        assertTrue(points.contains(new GuideShape.Vec3iPos(0, -3, 0)));
        assertTrue(points.contains(new GuideShape.Vec3iPos(0, 0, 4)));
        assertTrue(points.contains(new GuideShape.Vec3iPos(0, 0, -4)));
        assertFalse(points.contains(new GuideShape.Vec3iPos(0, 0, 0)));
    }
}
