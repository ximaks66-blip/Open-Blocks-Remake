package com.openblocks;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Common configuration and feature-flag registry for OpenBlocks Modern.
 *
 * <p>Disabling a feature flag never unregisters blocks/items (protecting existing worlds),
 * but suppresses recipes, creative tab visibility, and gameplay event handlers.
 */
public final class Config {
    public static final ModConfigSpec COMMON_SPEC;

    private static final Map<String, ModConfigSpec.BooleanValue> FEATURE_FLAGS;

    // Stage 1: MVP
    public static final ModConfigSpec.BooleanValue ENABLE_ELEVATOR;
    public static final ModConfigSpec.BooleanValue ENABLE_SPONGE;
    public static final ModConfigSpec.BooleanValue ENABLE_SPONGE_ON_A_STICK;
    public static final ModConfigSpec.BooleanValue ENABLE_FAN;
    public static final ModConfigSpec.BooleanValue ENABLE_BEAR_TRAP;
    public static final ModConfigSpec.BooleanValue ENABLE_BIG_BUTTON;
    public static final ModConfigSpec.BooleanValue ENABLE_TARGET;
    public static final ModConfigSpec.BooleanValue ENABLE_PATH;
    public static final ModConfigSpec.BooleanValue ENABLE_ROPE_LADDER;
    public static final ModConfigSpec.BooleanValue ENABLE_VACUUM_HOPPER;

    // Stage 2: Liquid XP & Storage
    public static final ModConfigSpec.BooleanValue ENABLE_LIQUID_XP;
    public static final ModConfigSpec.BooleanValue ENABLE_TANK;
    public static final ModConfigSpec.BooleanValue ENABLE_XP_DRAIN;
    public static final ModConfigSpec.BooleanValue ENABLE_XP_SHOWER;
    public static final ModConfigSpec.BooleanValue ENABLE_XP_BOTTLER;
    public static final ModConfigSpec.BooleanValue ENABLE_AUTO_ANVIL;
    public static final ModConfigSpec.BooleanValue ENABLE_AUTO_ENCHANTMENT_TABLE;

    // Stage 3: Complex Mechanics
    public static final ModConfigSpec.BooleanValue ENABLE_GRAVE;
    public static final ModConfigSpec.BooleanValue ENABLE_HANG_GLIDER;
    public static final ModConfigSpec.BooleanValue ENABLE_LUGGAGE;
    public static final ModConfigSpec.BooleanValue ENABLE_SLEEPING_BAG;
    public static final ModConfigSpec.BooleanValue ENABLE_DEV_NULL;
    public static final ModConfigSpec.BooleanValue ENABLE_CURSOR;
    public static final ModConfigSpec.BooleanValue ENABLE_GOLDEN_EGG;

    // Stage 4: Building, Paint & Misc
    public static final ModConfigSpec.BooleanValue ENABLE_BUILDING_GUIDE;
    public static final ModConfigSpec.BooleanValue ENABLE_CANVAS;
    public static final ModConfigSpec.BooleanValue ENABLE_SKY_BLOCKS;
    public static final ModConfigSpec.BooleanValue ENABLE_TROPHY;
    public static final ModConfigSpec.BooleanValue ENABLE_SONIC_GLASSES;
    public static final ModConfigSpec.BooleanValue ENABLE_HEIGHT_MAP;
    public static final ModConfigSpec.BooleanValue ENABLE_ITEM_CANNON;
    public static final ModConfigSpec.BooleanValue ENABLE_SPRINKLER;
    public static final ModConfigSpec.BooleanValue ENABLE_BLOCK_BREAKER;
    public static final ModConfigSpec.BooleanValue ENABLE_BLOCK_PLACER;
    public static final ModConfigSpec.BooleanValue ENABLE_SLIMALIZER;
    public static final ModConfigSpec.BooleanValue ENABLE_HEAL_BLOCK;

    // Stage 1 Balance Settings
    public static final ModConfigSpec.IntValue ELEVATOR_MAX_SEARCH_DISTANCE;
    public static final ModConfigSpec.IntValue ELEVATOR_MAX_PASS_THROUGH_BLOCKS;
    public static final ModConfigSpec.BooleanValue ELEVATOR_REQUIRE_SAME_COLOR;
    public static final ModConfigSpec.BooleanValue ELEVATOR_CENTER_ON_BLOCK;
    public static final ModConfigSpec.IntValue ELEVATOR_XP_DRAIN;
    public static final ModConfigSpec.IntValue ELEVATOR_COOLDOWN_TICKS;

    public static final ModConfigSpec.IntValue SPONGE_RADIUS;
    public static final ModConfigSpec.IntValue SPONGE_STICK_RADIUS;
    public static final ModConfigSpec.BooleanValue SPONGE_TRIGGER_BLOCK_UPDATES;

    public static final ModConfigSpec.DoubleValue FAN_MAX_RANGE;
    public static final ModConfigSpec.DoubleValue FAN_FORCE;

    public static final ModConfigSpec.DoubleValue BEAR_TRAP_DAMAGE;

    // Stage 2 Balance Settings
    public static final ModConfigSpec.IntValue TANK_CAPACITY_BUCKETS;
    public static final ModConfigSpec.IntValue TANK_EQUALIZE_INTERVAL;
    public static final ModConfigSpec.IntValue TANK_SYNC_THRESHOLD_MB;

    public static final ModConfigSpec.DoubleValue VACUUM_HOPPER_RADIUS;
    public static final ModConfigSpec.IntValue VACUUM_HOPPER_SCAN_INTERVAL;

    public static final ModConfigSpec.IntValue XP_SHOWER_INTERVAL;
    public static final ModConfigSpec.IntValue XP_SHOWER_MB_PER_CYCLE;

    // Stage 3 Balance Settings
    public static final ModConfigSpec.IntValue GRAVE_MAX_BACKUPS_PER_PLAYER;
    public static final ModConfigSpec.IntValue GRAVE_SEARCH_RADIUS;

    public static final ModConfigSpec.DoubleValue GLIDER_VERTICAL_SPEED;
    public static final ModConfigSpec.DoubleValue GLIDER_SNEAK_VERTICAL_SPEED;
    public static final ModConfigSpec.DoubleValue GLIDER_HORIZONTAL_SPEED;

    public static final ModConfigSpec.DoubleValue LUGGAGE_PICKUP_RADIUS;

    // Stage 4 Balance Settings
    public static final ModConfigSpec.IntValue GUIDE_MAX_RADIUS;
    public static final ModConfigSpec.IntValue PAINT_BRUSH_MAX_CHARGES;
    public static final ModConfigSpec.IntValue PAINT_CAN_CAPACITY;
    public static final ModConfigSpec.IntValue TROPHY_COOLDOWN_TICKS;

    // Stage 5 Balance Settings
    public static final ModConfigSpec.IntValue XP_BOTTLER_MB_PER_BOTTLE;
    public static final ModConfigSpec.IntValue SPRINKLER_INTERVAL_TICKS;
    public static final ModConfigSpec.IntValue SPRINKLER_RADIUS;
    public static final ModConfigSpec.IntValue CURSOR_MAX_DISTANCE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        Map<String, ModConfigSpec.BooleanValue> flags = new LinkedHashMap<>();

        builder.comment("Feature flags for OpenBlocks Modern. Disabling a feature disables its recipes, creative tab entries, and behavior while keeping registry IDs intact.")
            .push("features");

        ENABLE_ELEVATOR = defineFlag(builder, flags, "elevator", "Enable Elevator blocks");
        ENABLE_SPONGE = defineFlag(builder, flags, "sponge", "Enable Sponge block");
        ENABLE_SPONGE_ON_A_STICK = defineFlag(builder, flags, "sponge_on_a_stick", "Enable Sponge on a Stick");
        ENABLE_FAN = defineFlag(builder, flags, "fan", "Enable Fan block");
        ENABLE_BEAR_TRAP = defineFlag(builder, flags, "bear_trap", "Enable Bear Trap block");
        ENABLE_BIG_BUTTON = defineFlag(builder, flags, "big_button", "Enable Big Button block");
        ENABLE_TARGET = defineFlag(builder, flags, "target", "Enable Target block");
        ENABLE_PATH = defineFlag(builder, flags, "path", "Enable Path block");
        ENABLE_ROPE_LADDER = defineFlag(builder, flags, "rope_ladder", "Enable Rope Ladder block");
        ENABLE_VACUUM_HOPPER = defineFlag(builder, flags, "vacuum_hopper", "Enable Vacuum Hopper block");

        ENABLE_LIQUID_XP = defineFlag(builder, flags, "liquid_xp", "Enable Liquid XP fluid and bucket");
        ENABLE_TANK = defineFlag(builder, flags, "tank", "Enable Tank block");
        ENABLE_XP_DRAIN = defineFlag(builder, flags, "xp_drain", "Enable XP Drain block");
        ENABLE_XP_SHOWER = defineFlag(builder, flags, "xp_shower", "Enable XP Shower block");
        ENABLE_XP_BOTTLER = defineFlag(builder, flags, "xp_bottler", "Enable XP Bottler block");
        ENABLE_AUTO_ANVIL = defineFlag(builder, flags, "auto_anvil", "Enable Auto Anvil block");
        ENABLE_AUTO_ENCHANTMENT_TABLE = defineFlag(builder, flags, "auto_enchantment_table", "Enable Auto Enchantment Table block");

        ENABLE_GRAVE = defineFlag(builder, flags, "grave", "Enable Player Graves");
        ENABLE_HANG_GLIDER = defineFlag(builder, flags, "hang_glider", "Enable Hang Glider");
        ENABLE_LUGGAGE = defineFlag(builder, flags, "luggage", "Enable Luggage companion");
        ENABLE_SLEEPING_BAG = defineFlag(builder, flags, "sleeping_bag", "Enable Sleeping Bag");
        ENABLE_DEV_NULL = defineFlag(builder, flags, "dev_null", "Enable /dev/null item");
        ENABLE_CURSOR = defineFlag(builder, flags, "cursor", "Enable Cursor item");
        ENABLE_GOLDEN_EGG = defineFlag(builder, flags, "golden_egg", "Enable Golden Egg");

        ENABLE_BUILDING_GUIDE = defineFlag(builder, flags, "building_guide", "Enable Building Guide blocks");
        ENABLE_CANVAS = defineFlag(builder, flags, "canvas", "Enable Canvas and Paint system");
        ENABLE_SKY_BLOCKS = defineFlag(builder, flags, "sky_blocks", "Enable Sky Blocks");
        ENABLE_TROPHY = defineFlag(builder, flags, "trophy", "Enable Mob Trophies");
        ENABLE_SONIC_GLASSES = defineFlag(builder, flags, "sonic_glasses", "Enable Sonic Glasses");
        ENABLE_HEIGHT_MAP = defineFlag(builder, flags, "height_map", "Enable Height Map and Projector");
        ENABLE_ITEM_CANNON = defineFlag(builder, flags, "item_cannon", "Enable Item Cannon");
        ENABLE_SPRINKLER = defineFlag(builder, flags, "sprinkler", "Enable Sprinkler block");
        ENABLE_BLOCK_BREAKER = defineFlag(builder, flags, "block_breaker", "Enable Block Breaker");
        ENABLE_BLOCK_PLACER = defineFlag(builder, flags, "block_placer", "Enable Block Placer");
        ENABLE_SLIMALIZER = defineFlag(builder, flags, "slimalizer", "Enable Slimalizer");
        ENABLE_HEAL_BLOCK = defineFlag(builder, flags, "heal_block", "Enable Creative-only Heal Block");

        builder.pop();

        builder.comment("Elevator settings").push("elevator");
        ELEVATOR_MAX_SEARCH_DISTANCE = builder
            .comment("Maximum vertical search distance in blocks between elevators")
            .defineInRange("maxSearchDistance", 20, 1, 256);
        ELEVATOR_MAX_PASS_THROUGH_BLOCKS = builder
            .comment("Maximum number of solid non-air blocks an elevator can pass through")
            .defineInRange("maxPassThroughBlocks", 4, 0, 256);
        ELEVATOR_REQUIRE_SAME_COLOR = builder
            .comment("Whether elevators only connect to elevators of the same color")
            .define("requireSameColor", true);
        ELEVATOR_CENTER_ON_BLOCK = builder
            .comment("Center player horizontally on the destination elevator block")
            .define("centerOnBlock", true);
        ELEVATOR_XP_DRAIN = builder
            .comment("XP points consumed per elevator teleport (0 disables XP cost)")
            .defineInRange("xpDrain", 0, 0, 1000);
        ELEVATOR_COOLDOWN_TICKS = builder
            .comment("Server-side anti-spam cooldown in ticks between elevator teleports")
            .defineInRange("cooldownTicks", 5, 0, 100);
        builder.pop();

        builder.comment("Sponge settings").push("sponge");
        SPONGE_RADIUS = builder
            .comment("Cube radius drained around a placed Sponge block")
            .defineInRange("spongeRadius", 3, 1, 8);
        SPONGE_STICK_RADIUS = builder
            .comment("Cube radius drained around the target/player when using Sponge on a Stick")
            .defineInRange("spongeStickRadius", 3, 1, 8);
        SPONGE_TRIGGER_BLOCK_UPDATES = builder
            .comment("Whether draining fluids triggers full neighbor block updates")
            .define("triggerBlockUpdates", false);
        builder.pop();

        builder.comment("Fan settings").push("fan");
        FAN_MAX_RANGE = builder
            .comment("Maximum push range of a Fan at redstone strength 15")
            .defineInRange("maxRange", 10.0, 1.0, 32.0);
        FAN_FORCE = builder
            .comment("Base push acceleration applied by a Fan at redstone strength 15")
            .defineInRange("force", 0.05, 0.01, 1.0);
        builder.pop();

        builder.comment("Bear Trap settings").push("bear_trap");
        BEAR_TRAP_DAMAGE = builder
            .comment("Damage dealt when a Bear Trap snaps shut on a living entity")
            .defineInRange("damage", 2.0, 0.0, 20.0);
        builder.pop();

        builder.comment("Tank settings").push("tank");
        TANK_CAPACITY_BUCKETS = builder
            .comment("Capacity of a single Tank block in buckets (1 bucket = 1000 mB)")
            .defineInRange("capacityBuckets", 16, 1, 64);
        TANK_EQUALIZE_INTERVAL = builder
            .comment("Tick interval between Tank fluid equalization passes")
            .defineInRange("equalizeInterval", 4, 1, 40);
        TANK_SYNC_THRESHOLD_MB = builder
            .comment("Minimum fluid volume delta (mB) required to trigger a client sync packet during equalization")
            .defineInRange("syncThresholdMb", 50, 1, 1000);
        builder.pop();

        builder.comment("Vacuum Hopper settings").push("vacuum_hopper");
        VACUUM_HOPPER_RADIUS = builder
            .comment("Attraction and pickup radius in blocks for Vacuum Hopper")
            .defineInRange("radius", 3.0, 1.0, 12.0);
        VACUUM_HOPPER_SCAN_INTERVAL = builder
            .comment("Tick interval between entity attraction scans")
            .defineInRange("scanInterval", 3, 1, 20);
        builder.pop();

        builder.comment("XP Shower settings").push("xp_shower");
        XP_SHOWER_INTERVAL = builder
            .comment("Tick interval between XP orb spawns from XP Shower")
            .defineInRange("intervalTicks", 3, 1, 40);
        XP_SHOWER_MB_PER_CYCLE = builder
            .comment("Maximum Liquid XP (mB) drained per XP Shower cycle")
            .defineInRange("mbPerCycle", 100, 20, 2000);
        builder.pop();

        builder.comment("Grave settings").push("grave");
        GRAVE_MAX_BACKUPS_PER_PLAYER = builder
            .comment("Maximum number of compressed NBT inventory backups retained per player")
            .defineInRange("maxBackupsPerPlayer", 10, 1, 100);
        GRAVE_SEARCH_RADIUS = builder
            .comment("Search radius in blocks when finding a safe position to place a Grave")
            .defineInRange("searchRadius", 6, 1, 16);
        builder.pop();

        builder.comment("Hang Glider settings").push("glider");
        GLIDER_VERTICAL_SPEED = builder
            .comment("Maximum downward vertical velocity (blocks/tick) while gliding")
            .defineInRange("verticalSpeed", -0.12, -0.5, -0.01);
        GLIDER_SNEAK_VERTICAL_SPEED = builder
            .comment("Maximum downward vertical velocity (blocks/tick) while sneaking with glider")
            .defineInRange("sneakVerticalSpeed", -0.24, -0.8, -0.02);
        GLIDER_HORIZONTAL_SPEED = builder
            .comment("Horizontal glide speed along look direction")
            .defineInRange("horizontalSpeed", 0.35, 0.05, 1.5);
        builder.pop();

        builder.comment("Luggage settings").push("luggage");
        LUGGAGE_PICKUP_RADIUS = builder
            .comment("Item scan and pickup radius in blocks for Luggage entity")
            .defineInRange("pickupRadius", 5.0, 1.0, 16.0);
        builder.pop();

        builder.comment("Building Guide settings").push("guide");
        GUIDE_MAX_RADIUS = builder
            .comment("Maximum allowed guide shape radius along any axis (clamped server-side)")
            .defineInRange("maxRadius", 32, 1, 32);
        builder.pop();

        builder.comment("Paint and Canvas settings").push("paint");
        PAINT_BRUSH_MAX_CHARGES = builder
            .comment("Number of canvas faces a Paint Brush can paint per dip")
            .defineInRange("brushMaxCharges", 24, 1, 256);
        PAINT_CAN_CAPACITY = builder
            .comment("Number of brush dips held by a full Paint Can")
            .defineInRange("canCapacity", 30, 1, 1000);
        builder.pop();

        builder.comment("Trophy settings").push("trophy");
        TROPHY_COOLDOWN_TICKS = builder
            .comment("Cooldown in ticks between Trophy right-click drops/actions")
            .defineInRange("cooldownTicks", 200, 0, 12000);
        builder.pop();

        builder.comment("Stage 5 XP & Utility settings").push("stage5");
        XP_BOTTLER_MB_PER_BOTTLE = builder
            .comment("Liquid XP (mB) required per Bottle o' Enchanting (8 XP = 160 mB)")
            .defineInRange("xpBottlerMbPerBottle", 160, 20, 2000);
        SPRINKLER_INTERVAL_TICKS = builder
            .comment("Tick interval between Sprinkler growth attempts")
            .defineInRange("sprinklerIntervalTicks", 20, 1, 200);
        SPRINKLER_RADIUS = builder
            .comment("Horizontal radius in blocks affected by Sprinkler")
            .defineInRange("sprinklerRadius", 4, 1, 12);
        CURSOR_MAX_DISTANCE = builder
            .comment("Maximum remote interaction distance in blocks for Cursor")
            .defineInRange("cursorMaxDistance", 64, 4, 256);
        builder.pop();

        COMMON_SPEC = builder.build();
        FEATURE_FLAGS = Collections.unmodifiableMap(flags);
    }

    private Config() {}

    private static ModConfigSpec.BooleanValue defineFlag(
        ModConfigSpec.Builder builder,
        Map<String, ModConfigSpec.BooleanValue> flags,
        String key,
        String comment
    ) {
        ModConfigSpec.BooleanValue value = builder.comment(comment).define(key, true);
        flags.put(key, value);
        return value;
    }

    public static boolean isFeatureEnabled(String key) {
        ModConfigSpec.BooleanValue flag = FEATURE_FLAGS.get(key);
        if (flag == null) {
            return false;
        }
        return COMMON_SPEC.isLoaded() ? flag.get() : flag.getDefault();
    }

    public static boolean hasFeature(String key) {
        return FEATURE_FLAGS.containsKey(key);
    }

    public static Optional<ModConfigSpec.BooleanValue> getFeatureFlag(String key) {
        return Optional.ofNullable(FEATURE_FLAGS.get(key));
    }

    public static int getTankCapacityMb() {
        int buckets = COMMON_SPEC.isLoaded() ? TANK_CAPACITY_BUCKETS.get() : TANK_CAPACITY_BUCKETS.getDefault();
        return buckets * 1000;
    }
}
