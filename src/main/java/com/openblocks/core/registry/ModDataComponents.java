package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.devnull.DevNullData;
import com.openblocks.feature.luggage.LuggageData;
import com.openblocks.feature.tank.TankData;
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

    private ModDataComponents() {}

    public static void init() {}
}
