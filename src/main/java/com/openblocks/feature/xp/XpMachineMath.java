package com.openblocks.feature.xp;

/**
 * Pure Java math helpers for XP machines (Auto Anvil & Auto Enchantment Table)
 * decoupled from Minecraft classes for JUnit testing.
 */
public final class XpMachineMath {
    public static final int XP_TO_MB = 20;
    public static final int MAX_BOOKSHELVES = 15;

    private XpMachineMath() {}

    /**
     * Exact vanilla XP points required to reach {@code level} from level 0.
     */
    public static int xpForLevel(int level) {
        if (level <= 0) {
            return 0;
        }
        if (level <= 16) {
            return level * level + 6 * level;
        }
        if (level <= 31) {
            return (5 * level * level - 81 * level + 720) / 2;
        }
        long xp = (9L * level * level - 325L * level + 4440L) / 2L;
        return (int) Math.min(Integer.MAX_VALUE, xp);
    }

    /**
     * Converts anvil level cost into Liquid XP (mB).
     */
    public static int anvilCostMb(int levels) {
        if (levels <= 0) {
            return 0;
        }
        long mb = (long) xpForLevel(levels) * XP_TO_MB;
        return (int) Math.min(Integer.MAX_VALUE, mb);
    }

    /**
     * Converts enchantment table level requirement and lapis slot index (1..3) into Liquid XP (mB).
     * Matches vanilla spending of {@code slotCost} levels from an effective level of {@code requiredLevel}.
     */
    public static int enchantmentCostMb(int requiredLevel, int slotIndex) {
        int clampedLevel = Math.max(1, requiredLevel);
        int levelsSpent = Math.clamp(slotIndex + 1, 1, 3);
        int afterLevel = Math.max(0, clampedLevel - levelsSpent);
        int xpDelta = Math.max(1, xpForLevel(clampedLevel) - xpForLevel(afterLevel));
        long mb = (long) xpDelta * XP_TO_MB;
        return (int) Math.min(Integer.MAX_VALUE, mb);
    }

    /**
     * Clamps raw bookshelf power to vanilla enchanting cap (0..15).
     */
    public static int clampBookshelfPower(float rawPower) {
        return Math.clamp(Math.round(rawPower), 0, MAX_BOOKSHELVES);
    }
}
