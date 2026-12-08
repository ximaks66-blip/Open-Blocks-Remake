package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.devnull.DevNullData;
import com.openblocks.feature.luggage.LuggageData;
import com.openblocks.feature.paint.PaintBrushData;
import com.openblocks.feature.paint.PaintCanData;
import com.openblocks.feature.tank.TankData;
import com.openblocks.feature.trophy.TrophyData;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * Central {@link DataComponentType} registry for OpenBlocks Modern (Fabric 1.21.1).
 */
public final class ModDataComponents {
    public static final DataComponentType<TankData> TANK_DATA = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        OpenBlocks.id("tank_data"),
        DataComponentType.<TankData>builder()
            .persistent(TankData.CODEC)
            .networkSynchronized(TankData.STREAM_CODEC)
            .build()
    );

    public static final DataComponentType<LuggageData> LUGGAGE_DATA = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        OpenBlocks.id("luggage_data"),
        DataComponentType.<LuggageData>builder()
            .persistent(LuggageData.CODEC)
            .networkSynchronized(LuggageData.STREAM_CODEC)
            .build()
    );

    public static final DataComponentType<DevNullData> DEV_NULL_DATA = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        OpenBlocks.id("dev_null_data"),
        DataComponentType.<DevNullData>builder()
            .persistent(DevNullData.CODEC)
            .networkSynchronized(DevNullData.STREAM_CODEC)
            .build()
    );

    public static final DataComponentType<PaintCanData> PAINT_CAN_DATA = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        OpenBlocks.id("paint_can_data"),
        DataComponentType.<PaintCanData>builder()
            .persistent(PaintCanData.CODEC)
            .networkSynchronized(PaintCanData.STREAM_CODEC)
            .build()
    );

    public static final DataComponentType<PaintBrushData> PAINT_BRUSH_DATA = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        OpenBlocks.id("paint_brush_data"),
        DataComponentType.<PaintBrushData>builder()
            .persistent(PaintBrushData.CODEC)
            .networkSynchronized(PaintBrushData.STREAM_CODEC)
            .build()
    );

    public static final DataComponentType<TrophyData> TROPHY_DATA = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        OpenBlocks.id("trophy_data"),
        DataComponentType.<TrophyData>builder()
            .persistent(TrophyData.CODEC)
            .networkSynchronized(TrophyData.STREAM_CODEC)
            .build()
    );

    private ModDataComponents() {}

    public static void init() {}
}
