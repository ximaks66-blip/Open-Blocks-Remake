package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.beartrap.BearTrapBlock;
import com.openblocks.feature.elevator.ElevatorBlock;
import com.openblocks.feature.fan.FanBlock;
import com.openblocks.feature.sponge.SpongeBlock;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;

/**
 * Central block registry for OpenBlocks Modern (Fabric 1.21.1).
 */
public final class ModBlocks {
    public static final Map<DyeColor, ElevatorBlock> ELEVATORS;
    public static final SpongeBlock SPONGE;
    public static final FanBlock FAN;
    public static final BearTrapBlock BEAR_TRAP;

    static {
        EnumMap<DyeColor, ElevatorBlock> elevators = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            elevators.put(color, register(color.getName() + "_elevator", new ElevatorBlock(color)));
        }
        ELEVATORS = Collections.unmodifiableMap(elevators);

        SPONGE = register("sponge", new SpongeBlock());
        FAN = register("fan", new FanBlock());
        BEAR_TRAP = register("bear_trap", new BearTrapBlock());
    }

    private ModBlocks() {}

    private static <T extends Block> T register(String name, T block) {
        return Registry.register(BuiltInRegistries.BLOCK, OpenBlocks.id(name), block);
    }

    public static void init() {}
}
