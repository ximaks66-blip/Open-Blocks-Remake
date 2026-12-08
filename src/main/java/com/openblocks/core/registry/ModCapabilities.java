package com.openblocks.core.registry;

import com.openblocks.Config;
import com.openblocks.feature.tank.TankBlockItem;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Central capability registration on the Mod Event Bus for all blocks and items.
 */
public final class ModCapabilities {
    private ModCapabilities() {}

    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
            Capabilities.FluidHandler.BLOCK,
            ModBlockEntities.TANK.get(),
            (tank, side) -> tank.getFluidHandler()
        );
        event.registerBlockEntity(
            Capabilities.FluidHandler.BLOCK,
            ModBlockEntities.PAINT_MIXER.get(),
            (mixer, side) -> Config.isFeatureEnabled("canvas") ? mixer.getFluidHandler() : null
        );
        event.registerItem(
            Capabilities.FluidHandler.ITEM,
            (stack, context) -> new TankBlockItem.TankFluidHandler(stack),
            ModItems.TANK.get()
        );
        event.registerBlockEntity(
            Capabilities.ItemHandler.BLOCK,
            ModBlockEntities.VACUUM_HOPPER.get(),
            (hopper, side) -> hopper.getItemHandlerForSide(side)
        );
        event.registerBlockEntity(
            Capabilities.FluidHandler.BLOCK,
            ModBlockEntities.VACUUM_HOPPER.get(),
            (hopper, side) -> hopper.getFluidHandlerForSide(side)
        );
    }
}
