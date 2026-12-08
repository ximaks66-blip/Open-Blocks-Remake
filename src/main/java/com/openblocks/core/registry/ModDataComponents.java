package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.devnull.DevNullData;
import com.openblocks.feature.luggage.LuggageData;
import com.openblocks.feature.paint.PaintBrushData;
import com.openblocks.feature.paint.PaintCanData;
import com.openblocks.feature.trophy.TrophyData;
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

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PaintCanData>> PAINT_CAN_DATA =
        DATA_COMPONENTS.registerComponentType(
            "paint_can_data",
            builder -> builder
                .persistent(PaintCanData.CODEC)
                .networkSynchronized(PaintCanData.STREAM_CODEC)
        );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PaintBrushData>> PAINT_BRUSH_DATA =
        DATA_COMPONENTS.registerComponentType(
            "paint_brush_data",
            builder -> builder
                .persistent(PaintBrushData.CODEC)
                .networkSynchronized(PaintBrushData.STREAM_CODEC)
        );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TrophyData>> TROPHY_DATA =
        DATA_COMPONENTS.registerComponentType(
            "trophy_data",
            builder -> builder
                .persistent(TrophyData.CODEC)
                .networkSynchronized(TrophyData.STREAM_CODEC)
        );

    private ModDataComponents() {}

    public static void register(IEventBus modEventBus) {
        DATA_COMPONENTS.register(modEventBus);
    }
}
