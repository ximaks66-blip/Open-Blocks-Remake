package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.xp.LiquidXpFluid;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * Central fluid registry for OpenBlocks Modern (Fabric 1.21.1).
 */
public final class ModFluids {
    public static final FlowingFluid LIQUID_XP_STILL =
        register("liquid_xp", new LiquidXpFluid.Still());

    public static final FlowingFluid LIQUID_XP_FLOWING =
        register("flowing_liquid_xp", new LiquidXpFluid.Flowing());

    private ModFluids() {}

    private static <T extends FlowingFluid> T register(String name, T fluid) {
        return Registry.register(BuiltInRegistries.FLUID, OpenBlocks.id(name), fluid);
    }

    public static void init() {}
}
