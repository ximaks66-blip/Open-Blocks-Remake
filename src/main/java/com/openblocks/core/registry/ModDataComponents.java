package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.devnull.DevNullData;
import com.openblocks.feature.luggage.LuggageData;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, OpenBlocks.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> FLUID_CONTENT =
        DATA_COMPONENTS.registerComponentType(
            "fluid_content",
            builder -> builder
                .persistent(SimpleFluidContent.CODEC)
                .networkSynchronized(SimpleFluidContent.STREAM_CODEC)
        );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<LuggageData>> LUGGAGE_DATA =
        DATA_COMPONENTS.registerComponentType(
            "luggage_data",
            builder -> builder
                .persistent(LuggageData.CODEC)
                .networkSynchronized(LuggageData.STREAM_CODEC)
        );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DevNullData>> DEV_NULL_DATA =
        DATA_COMPONENTS.registerComponentType(
            "dev_null_data",
            builder -> builder
                .persistent(DevNullData.CODEC)
                .networkSynchronized(DevNullData.STREAM_CODEC)
        );

    private ModDataComponents() {}

    public static void register(IEventBus modEventBus) {
        DATA_COMPONENTS.register(modEventBus);
    }
}
