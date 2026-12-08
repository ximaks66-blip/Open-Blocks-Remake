package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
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

    private ModDataComponents() {}

    public static void init() {}
}
