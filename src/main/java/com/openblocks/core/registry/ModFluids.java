package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModFluids {
    public static final DeferredRegister<Fluid> FLUIDS =
        DeferredRegister.create(Registries.FLUID, OpenBlocks.MOD_ID);
    public static final DeferredRegister<FluidType> FLUID_TYPES =
        DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, OpenBlocks.MOD_ID);

    public static final DeferredHolder<FluidType, FluidType> LIQUID_XP_TYPE =
        FLUID_TYPES.register(
            "liquid_xp",
            () -> new FluidType(FluidType.Properties.create()
                .descriptionId("fluid.openblocks.liquid_xp")
                .density(800)
                .viscosity(1500)
                .lightLevel(10)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY))
        );

    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_XP_SOURCE =
        FLUIDS.register("liquid_xp", () -> new BaseFlowingFluid.Source(ModFluids.LIQUID_XP_PROPERTIES));

    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_XP_FLOWING =
        FLUIDS.register("flowing_liquid_xp", () -> new BaseFlowingFluid.Flowing(ModFluids.LIQUID_XP_PROPERTIES));

    public static final BaseFlowingFluid.Properties LIQUID_XP_PROPERTIES =
        new BaseFlowingFluid.Properties(LIQUID_XP_TYPE, LIQUID_XP_SOURCE, LIQUID_XP_FLOWING)
            .block(ModBlocks.LIQUID_XP)
            .bucket(ModItems.XP_BUCKET)
            .slopeFindDistance(4)
            .levelDecreasePerBlock(2);

    private ModFluids() {}

    public static void register(IEventBus modEventBus) {
        FLUID_TYPES.register(modEventBus);
        FLUIDS.register(modEventBus);
    }
}
