package com.openblocks.core.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class XpUtilsTest {

    @ParameterizedTest
    @CsvSource({
        "-5, 0",
        "0, 0",
        "1, 7",
        "15, 315",
        "16, 352",
        "17, 394",
        "30, 1395",
        "31, 1507",
        "32, 1628",
        "50, 5345",
        "100, 30970"
    })
    void getXpForLevelMatchesVanillaFormula(int level, int expectedXp) {
        assertEquals(expectedXp, XpUtils.getXpForLevel(level));
    }

    @Test
    void roundTripLevelsFromZeroToOneHundred() {
        for (int level = 0; level <= 100; level++) {
            int xpAtLevel = XpUtils.getXpForLevel(level);
            assertEquals(level, XpUtils.getLevelForXp(xpAtLevel), "Exact XP for level " + level);
            if (level > 0) {
                assertEquals(
                    level - 1,
                    XpUtils.getLevelForXp(xpAtLevel - 1),
                    "One XP below level " + level
                );
            }
        }
    }

    @Test
    void barCapacityEqualsDeltaBetweenAdjacentLevels() {
        assertEquals(0, XpUtils.getXpBarCapacity(-1));
        for (int level = 0; level <= 100; level++) {
            int delta = XpUtils.getXpForLevel(level + 1) - XpUtils.getXpForLevel(level);
            assertEquals(delta, XpUtils.getXpBarCapacity(level), "Bar capacity at level " + level);
        }
    }

    @Test
    void getLevelForXpHandlesNonPositiveAndLargeValues() {
        assertEquals(0, XpUtils.getLevelForXp(-100));
        assertEquals(0, XpUtils.getLevelForXp(0));
        assertEquals(1, XpUtils.getLevelForXp(7));
        assertEquals(0, XpUtils.getLevelForXp(6));
        assertTrue(XpUtils.getLevelForXp(Integer.MAX_VALUE) > 1000);
    }

    @Test
    void liquidXpConversionRespectsRatioAndNonMultiples() {
        assertEquals(20, XpUtils.XP_TO_MB_RATIO);

        assertEquals(0, XpUtils.xpToLiquid(-10));
        assertEquals(0, XpUtils.xpToLiquid(0));
        assertEquals(20, XpUtils.xpToLiquid(1));
        assertEquals(7040, XpUtils.xpToLiquid(352));
        assertEquals(Integer.MAX_VALUE, XpUtils.xpToLiquid(Integer.MAX_VALUE));

        assertEquals(0, XpUtils.liquidToXp(-20));
        assertEquals(0, XpUtils.liquidToXp(0));
        assertEquals(0, XpUtils.liquidToXp(19));
        assertEquals(1, XpUtils.liquidToXp(20));
        assertEquals(1, XpUtils.liquidToXp(21));
        assertEquals(1, XpUtils.liquidToXp(39));
        assertEquals(2, XpUtils.liquidToXp(40));
        assertEquals(2, XpUtils.liquidToXp(55));

        assertEquals(0, XpUtils.liquidRemainder(-5));
        assertEquals(0, XpUtils.liquidRemainder(0));
        assertEquals(19, XpUtils.liquidRemainder(19));
        assertEquals(0, XpUtils.liquidRemainder(20));
        assertEquals(15, XpUtils.liquidRemainder(55));
    }
}
