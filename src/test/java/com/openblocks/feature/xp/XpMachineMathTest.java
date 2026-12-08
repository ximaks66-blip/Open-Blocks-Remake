package com.openblocks.feature.xp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class XpMachineMathTest {
    @Test
    void anvilCostMbMatchesVanillaXpCurve() {
        assertEquals(0, XpMachineMath.anvilCostMb(0));
        assertEquals(7 * 20, XpMachineMath.anvilCostMb(1));
        assertEquals(55 * 20, XpMachineMath.anvilCostMb(5));
        assertEquals(1395 * 20, XpMachineMath.anvilCostMb(30));
    }

    @Test
    void enchantmentCostMbIncreasesWithSlotAndLevel() {
        int slot0 = XpMachineMath.enchantmentCostMb(30, 0);
        int slot2 = XpMachineMath.enchantmentCostMb(30, 2);
        assertTrue(slot0 > 0);
        assertTrue(slot2 > slot0, "Slot 2 (3 levels) must cost more mB than slot 0 (1 level)");
    }

    @Test
    void bookshelfPowerClampsBetweenZeroAndFifteen() {
        assertEquals(0, XpMachineMath.clampBookshelfPower(-3.0F));
        assertEquals(10, XpMachineMath.clampBookshelfPower(10.2F));
        assertEquals(15, XpMachineMath.clampBookshelfPower(24.0F));
    }
}
