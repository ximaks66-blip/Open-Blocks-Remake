package com.openblocks.core.util;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.world.entity.player.Player;

/**
 * Exact vanilla Minecraft 1.21.1 experience math and Fabric Liquid XP conversion utilities.
 *
 * <p>Ecosystem exchange rates:
 * <ul>
 *   <li>{@code 1 Bucket = 1,000 mB = 81,000 droplets} ({@link FluidConstants#BUCKET})</li>
 *   <li>{@code 1 mB = 81 droplets} ({@link #DROPLETS_PER_MB})</li>
 *   <li>{@code 1 XP = 20 mB = 1,620 droplets} ({@link #XP_TO_DROPLETS_RATIO})</li>
 * </ul>
 */
public final class XpUtils {
    public static final int XP_TO_MB_RATIO = 20;
    public static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000L;
    public static final long XP_TO_DROPLETS_RATIO = FluidConstants.BUCKET / 50L;

    private static final int MAX_SAFE_LEVEL = 21863;
    private static final int XP_AT_LEVEL_16 = 352;
    private static final int XP_AT_LEVEL_31 = 1507;

    private XpUtils() {}

    /**
     * Returns the XP required to advance from {@code level} to {@code level + 1},
     * matching {@link Player#getXpNeededForNextLevel()}.
     */
    public static int getXpBarCapacity(int level) {
        if (level < 0) {
            return 0;
        }
        long capacity;
        if (level >= 30) {
            capacity = 112L + (long) (level - 30) * 9L;
        } else if (level >= 15) {
            capacity = 37L + (long) (level - 15) * 5L;
        } else {
            capacity = 7L + (long) level * 2L;
        }
        return (int) Math.min(Integer.MAX_VALUE, capacity);
    }

    /**
     * Returns the cumulative experience points required to reach {@code level} from level 0.
     */
    public static int getXpForLevel(int level) {
        if (level <= 0) {
            return 0;
        }
        if (level <= 16) {
            return (int) ((long) level * level + 6L * level);
        }
        if (level <= 31) {
            return (int) ((5L * level * level - 81L * level + 720L) / 2L);
        }
        if (level > MAX_SAFE_LEVEL) {
            return Integer.MAX_VALUE;
        }
        long xp = (9L * level * level - 325L * level + 4440L) / 2L;
        return (int) Math.min(Integer.MAX_VALUE, xp);
    }

    /**
     * Returns the exact player level corresponding to {@code totalXp}.
     */
    public static int getLevelForXp(int totalXp) {
        if (totalXp <= 0) {
            return 0;
        }
        int level;
        if (totalXp < XP_AT_LEVEL_16) {
            level = (int) Math.floor((-6.0 + Math.sqrt(36.0 + 4.0 * totalXp)) / 2.0);
        } else if (totalXp < XP_AT_LEVEL_31) {
            level = (int) Math.floor((81.0 + Math.sqrt(6561.0 - 20.0 * (720.0 - 2.0 * totalXp))) / 10.0);
        } else {
            double discriminant = 105625.0 - 36.0 * (4440.0 - 2.0 * totalXp);
            level = (int) Math.floor((325.0 + Math.sqrt(Math.max(0.0, discriminant))) / 18.0);
        }

        level = Math.clamp(level, 0, MAX_SAFE_LEVEL);
        while (level > 0 && getXpForLevel(level) > totalXp) {
            level--;
        }
        while (level < MAX_SAFE_LEVEL && getXpForLevel(level + 1) <= totalXp) {
            level++;
        }
        return level;
    }

    /**
     * Computes a player's exact total XP from {@code experienceLevel} and {@code experienceProgress}.
     */
    public static int getPlayerTotalXp(Player player) {
        int base = getXpForLevel(player.experienceLevel);
        int barCapacity = getXpBarCapacity(player.experienceLevel);
        int progressXp = Math.round(Math.clamp(player.experienceProgress, 0.0F, 1.0F) * barCapacity);
        return (int) Math.min(Integer.MAX_VALUE, (long) base + progressXp);
    }

    /**
     * Safely adds or subtracts {@code amount} XP from {@code player} without floating-point level drift.
     */
    public static void addPlayerXp(Player player, int amount) {
        long current = getPlayerTotalXp(player);
        int target = (int) Math.clamp(current + amount, 0L, Integer.MAX_VALUE);
        int newLevel = getLevelForXp(target);
        int remainder = target - getXpForLevel(newLevel);
        int barCapacity = getXpBarCapacity(newLevel);

        player.experienceLevel = newLevel;
        player.experienceProgress = barCapacity > 0
            ? Math.clamp((float) remainder / (float) barCapacity, 0.0F, 1.0F)
            : 0.0F;
        player.totalExperience = target;
    }

    /**
     * Converts experience points into Liquid XP millibuckets ({@code 1 XP = 20 mB}).
     */
    public static int xpToLiquid(int xp) {
        if (xp <= 0) {
            return 0;
        }
        return (int) Math.min(Integer.MAX_VALUE, (long) xp * XP_TO_MB_RATIO);
    }

    /**
     * Converts Liquid XP millibuckets into whole experience points (floor division).
     */
    public static int liquidToXp(int mb) {
        if (mb <= 0) {
            return 0;
        }
        return mb / XP_TO_MB_RATIO;
    }

    /**
     * Returns the leftover millibuckets after converting {@code mb} into whole experience points.
     */
    public static int liquidRemainder(int mb) {
        if (mb <= 0) {
            return 0;
        }
        return mb % XP_TO_MB_RATIO;
    }

    /**
     * Converts experience points into Fabric fluid droplets ({@code 1 XP = 1,620 droplets}).
     */
    public static long xpToDroplets(int xp) {
        if (xp <= 0) {
            return 0L;
        }
        return (long) xp * XP_TO_DROPLETS_RATIO;
    }

    /**
     * Converts Fabric fluid droplets into whole experience points (floor division, clamped to {@link Integer#MAX_VALUE}).
     */
    public static int dropletsToXp(long droplets) {
        if (droplets <= 0L) {
            return 0;
        }
        return (int) Math.min(Integer.MAX_VALUE, droplets / XP_TO_DROPLETS_RATIO);
    }

    /**
     * Converts Fabric fluid droplets into display millibuckets ({@code 81 droplets = 1 mB}).
     */
    public static long dropletsToMb(long droplets) {
        if (droplets <= 0L) {
            return 0L;
        }
        return droplets / DROPLETS_PER_MB;
    }

    /**
     * Converts millibuckets into Fabric fluid droplets with overflow clamping.
     */
    public static long mbToDroplets(long mb) {
        if (mb <= 0L) {
            return 0L;
        }
        if (mb > Long.MAX_VALUE / DROPLETS_PER_MB) {
            return Long.MAX_VALUE;
        }
        return mb * DROPLETS_PER_MB;
    }
}
