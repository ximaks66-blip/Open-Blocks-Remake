package com.openblocks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Zero-dependency Gson configuration and feature-flag registry for OpenBlocks Modern (Fabric).
 *
 * <p>Persisted at {@code config/openblocks.json}. Disabling a feature flag never skips
 * {@code Registry.register(...)} calls (protecting existing worlds), but suppresses recipes via
 * {@code openblocks:feature_enabled}, creative tab visibility, and gameplay event handlers.
 */
public final class OpenBlocksConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "openblocks.json";

    private static final Map<String, Boolean> DEFAULT_FEATURE_FLAGS = createDefaultFeatureFlags();
    private static final Map<String, Boolean> TEST_OVERRIDES = new ConcurrentHashMap<>();

    private static volatile ConfigData data = ConfigData.createDefaults();
    private static volatile boolean loaded = false;

    private OpenBlocksConfig() {}

    public static synchronized void load() {
        Path configPath = getConfigPath();
        ConfigData loadedData = ConfigData.createDefaults();

        if (Files.exists(configPath)) {
            try (Reader reader = Files.newBufferedReader(configPath, StandardCharsets.UTF_8)) {
                ConfigData parsed = GSON.fromJson(reader, ConfigData.class);
                if (parsed != null) {
                    loadedData.mergeFrom(parsed);
                }
            } catch (IOException | JsonParseException ex) {
                OpenBlocks.LOGGER.error("Failed to read {}; falling back to defaults", configPath, ex);
                loadedData = ConfigData.createDefaults();
            }
        } else {
            data = loadedData;
            save();
        }

        data = loadedData;
        loaded = true;
    }

    public static synchronized void save() {
        Path configPath = getConfigPath();
        try {
            Files.createDirectories(configPath.getParent());
            try (Writer writer = Files.newBufferedWriter(configPath, StandardCharsets.UTF_8)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException ex) {
            OpenBlocks.LOGGER.error("Failed to write {}", configPath, ex);
        }
    }

    public static Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
    }

    public static boolean isLoaded() {
        return loaded;
    }

    public static boolean isFeatureEnabled(String key) {
        if (key == null || !DEFAULT_FEATURE_FLAGS.containsKey(key)) {
            return false;
        }
        Boolean override = TEST_OVERRIDES.get(key);
        if (override != null) {
            return override;
        }
        Boolean configured = data.features.get(key);
        return configured != null ? configured : DEFAULT_FEATURE_FLAGS.get(key);
    }

    public static boolean hasFeature(String key) {
        return key != null && DEFAULT_FEATURE_FLAGS.containsKey(key);
    }

    public static Map<String, Boolean> getFeatureFlagsView() {
        return Collections.unmodifiableMap(data.features);
    }

    public static ConfigData getData() {
        return data;
    }

    /**
     * Applies an in-memory override for automated tests without mutating the on-disk config file.
     */
    public static void setFeatureOverride(String key, Boolean enabled) {
        if (key == null) {
            return;
        }
        if (enabled == null) {
            TEST_OVERRIDES.remove(key);
        } else {
            TEST_OVERRIDES.put(key, enabled);
        }
    }

    public static void clearFeatureOverrides() {
        TEST_OVERRIDES.clear();
    }

    private static Map<String, Boolean> createDefaultFeatureFlags() {
        Map<String, Boolean> flags = new LinkedHashMap<>();

        // Stage 1: MVP
        flags.put("elevator", true);
        flags.put("sponge", true);
        flags.put("sponge_on_a_stick", true);
        flags.put("fan", true);
        flags.put("bear_trap", true);
        flags.put("big_button", true);
        flags.put("target", true);
        flags.put("path", true);
        flags.put("rope_ladder", true);
        flags.put("vacuum_hopper", true);

        // Stage 2: Liquid XP & Storage
        flags.put("liquid_xp", true);
        flags.put("tank", true);
        flags.put("xp_drain", true);
        flags.put("xp_shower", true);
        flags.put("xp_bottler", true);
        flags.put("auto_anvil", true);
        flags.put("auto_enchantment_table", true);

        // Stage 3: Complex Mechanics
        flags.put("grave", true);
        flags.put("hang_glider", true);
        flags.put("luggage", true);
        flags.put("sleeping_bag", true);
        flags.put("dev_null", true);
        flags.put("cursor", true);
        flags.put("golden_egg", true);

        // Stage 4 & 5: Rendering, Building, Paint & Gadgets
        flags.put("building_guide", true);
        flags.put("canvas", true);
        flags.put("paint_mixer", true);
        flags.put("sky_blocks", true);
        flags.put("trophy", true);
        flags.put("sonic_glasses", true);
        flags.put("height_map", true);
        flags.put("item_cannon", true);
        flags.put("sprinkler", true);
        flags.put("block_breaker", true);
        flags.put("block_placer", true);
        flags.put("slimalizer", true);
        flags.put("heal_block", true);

        return Collections.unmodifiableMap(flags);
    }

    public static final class ConfigData {
        public Map<String, Boolean> features = new LinkedHashMap<>(DEFAULT_FEATURE_FLAGS);

        // Stage 1 Balance Settings
        public int elevatorMaxSearchDistance = 20;
        public int elevatorMaxPassThroughBlocks = 4;
        public boolean elevatorRequireSameColor = true;
        public boolean elevatorCenterOnBlock = true;
        public int elevatorXpDrain = 0;
        public int elevatorCooldownTicks = 5;

        public int spongeRadius = 3;
        public int spongeStickRadius = 3;
        public boolean spongeTriggerBlockUpdates = false;
        public boolean spongeBurnOnLava = true;

        public double fanMaxRange = 10.0;
        public double fanForce = 0.05;

        public double bearTrapDamage = 2.0;

        // Stage 2 Balance Settings
        public int tankCapacityBuckets = 16;
        public int tankEqualizeInterval = 4;
        public int tankSyncThresholdMb = 50;

        public double vacuumHopperRadius = 3.0;
        public int vacuumHopperScanInterval = 3;

        public int xpShowerInterval = 3;
        public int xpShowerMbPerCycle = 100;
        public int xpBottlerMbPerBottle = 160;

        // Stage 3 Balance Settings
        public int graveMaxBackupsPerPlayer = 10;
        public int graveSearchRadius = 6;

        public double gliderVerticalSpeed = -0.12;
        public double gliderSneakVerticalSpeed = -0.24;
        public double gliderHorizontalSpeed = 0.35;

        public double luggagePickupRadius = 5.0;
        public int cursorMaxDistance = 64;

        // Stage 4 & 5 Balance Settings
        public int guideMaxRadius = 32;
        public int paintBrushMaxCharges = 24;
        public int paintCanCapacity = 30;
        public int trophyCooldownTicks = 200;
        public int sprinklerIntervalTicks = 20;
        public int sprinklerRadius = 4;

        static ConfigData createDefaults() {
            return new ConfigData();
        }

        void mergeFrom(ConfigData parsed) {
            if (parsed.features != null) {
                for (String key : DEFAULT_FEATURE_FLAGS.keySet()) {
                    Boolean val = parsed.features.get(key);
                    if (val != null) {
                        this.features.put(key, val);
                    }
                }
            }
            this.elevatorMaxSearchDistance = Math.clamp(parsed.elevatorMaxSearchDistance, 1, 256);
            this.elevatorMaxPassThroughBlocks = Math.clamp(parsed.elevatorMaxPassThroughBlocks, 0, 256);
            this.elevatorRequireSameColor = parsed.elevatorRequireSameColor;
            this.elevatorCenterOnBlock = parsed.elevatorCenterOnBlock;
            this.elevatorXpDrain = Math.clamp(parsed.elevatorXpDrain, 0, 1000);
            this.elevatorCooldownTicks = Math.clamp(parsed.elevatorCooldownTicks, 0, 100);

            this.spongeRadius = Math.clamp(parsed.spongeRadius, 1, 8);
            this.spongeStickRadius = Math.clamp(parsed.spongeStickRadius, 1, 8);
            this.spongeTriggerBlockUpdates = parsed.spongeTriggerBlockUpdates;
            this.spongeBurnOnLava = parsed.spongeBurnOnLava;

            this.fanMaxRange = Math.clamp(parsed.fanMaxRange, 1.0, 32.0);
            this.fanForce = Math.clamp(parsed.fanForce, 0.01, 1.0);
            this.bearTrapDamage = Math.clamp(parsed.bearTrapDamage, 0.0, 20.0);

            this.tankCapacityBuckets = Math.clamp(parsed.tankCapacityBuckets, 1, 64);
            this.tankEqualizeInterval = Math.clamp(parsed.tankEqualizeInterval, 1, 40);
            this.tankSyncThresholdMb = Math.clamp(parsed.tankSyncThresholdMb, 1, 1000);

            this.vacuumHopperRadius = Math.clamp(parsed.vacuumHopperRadius, 1.0, 12.0);
            this.vacuumHopperScanInterval = Math.clamp(parsed.vacuumHopperScanInterval, 1, 20);

            this.xpShowerInterval = Math.clamp(parsed.xpShowerInterval, 1, 40);
            this.xpShowerMbPerCycle = Math.clamp(parsed.xpShowerMbPerCycle, 20, 2000);
            this.xpBottlerMbPerBottle = Math.clamp(parsed.xpBottlerMbPerBottle, 20, 2000);

            this.graveMaxBackupsPerPlayer = Math.clamp(parsed.graveMaxBackupsPerPlayer, 1, 100);
            this.graveSearchRadius = Math.clamp(parsed.graveSearchRadius, 1, 16);

            this.gliderVerticalSpeed = Math.clamp(parsed.gliderVerticalSpeed, -0.5, -0.01);
            this.gliderSneakVerticalSpeed = Math.clamp(parsed.gliderSneakVerticalSpeed, -0.8, -0.02);
            this.gliderHorizontalSpeed = Math.clamp(parsed.gliderHorizontalSpeed, 0.05, 1.5);

            this.luggagePickupRadius = Math.clamp(parsed.luggagePickupRadius, 1.0, 16.0);
            this.cursorMaxDistance = Math.clamp(parsed.cursorMaxDistance, 4, 256);

            this.guideMaxRadius = Math.clamp(parsed.guideMaxRadius, 1, 32);
            this.paintBrushMaxCharges = Math.clamp(parsed.paintBrushMaxCharges, 1, 256);
            this.paintCanCapacity = Math.clamp(parsed.paintCanCapacity, 1, 1000);
            this.trophyCooldownTicks = Math.clamp(parsed.trophyCooldownTicks, 0, 12000);
            this.sprinklerIntervalTicks = Math.clamp(parsed.sprinklerIntervalTicks, 1, 200);
            this.sprinklerRadius = Math.clamp(parsed.sprinklerRadius, 1, 12);
        }
    }
}
