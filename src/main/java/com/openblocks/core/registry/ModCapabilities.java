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
        event.registerBlockEntity(
            Capabilities.FluidHandler.BLOCK,
            ModBlockEntities.XP_BOTTLER.get(),
            (bottler, side) -> Config.isFeatureEnabled("xp_bottler") ? bottler.getFluidHandler() : null
        );
        event.registerBlockEntity(
            Capabilities.ItemHandler.BLOCK,
            ModBlockEntities.XP_BOTTLER.get(),
            (bottler, side) -> Config.isFeatureEnabled("xp_bottler") ? bottler.getAutomationItemHandler() : null
        );
        event.registerBlockEntity(
            Capabilities.FluidHandler.BLOCK,
            ModBlockEntities.AUTO_ANVIL.get(),
            (anvil, side) -> Config.isFeatureEnabled("auto_anvil") ? anvil.getFluidHandler() : null
        );
        event.registerBlockEntity(
            Capabilities.ItemHandler.BLOCK,
            ModBlockEntities.AUTO_ANVIL.get(),
            (anvil, side) -> Config.isFeatureEnabled("auto_anvil") ? anvil.getAutomationItemHandler() : null
        );
        event.registerBlockEntity(
            Capabilities.FluidHandler.BLOCK,
            ModBlockEntities.AUTO_ENCHANTMENT_TABLE.get(),
            (table, side) -> Config.isFeatureEnabled("auto_enchantment_table") ? table.getFluidHandler() : null
        );
        event.registerBlockEntity(
            Capabilities.ItemHandler.BLOCK,
            ModBlockEntities.AUTO_ENCHANTMENT_TABLE.get(),
            (table, side) -> Config.isFeatureEnabled("auto_enchantment_table") ? table.getAutomationItemHandler() : null
        );
        event.registerBlockEntity(
            Capabilities.FluidHandler.BLOCK,
            ModBlockEntities.SPRINKLER.get(),
            (sprinkler, side) -> Config.isFeatureEnabled("sprinkler") ? sprinkler.getFluidHandler() : null
        );
        event.registerBlockEntity(
            Capabilities.ItemHandler.BLOCK,
            ModBlockEntities.SPRINKLER.get(),
            (sprinkler, side) -> Config.isFeatureEnabled("sprinkler") ? sprinkler.getInventory() : null
        );
        event.registerBlockEntity(
            Capabilities.ItemHandler.BLOCK,
            ModBlockEntities.BLOCK_PLACER.get(),
            (placer, side) -> Config.isFeatureEnabled("block_placer") ? placer.getInventory() : null
        );
        event.registerBlockEntity(
            Capabilities.ItemHandler.BLOCK,
            ModBlockEntities.ITEM_CANNON.get(),
            (cannon, side) -> Config.isFeatureEnabled("item_cannon") ? cannon.getInventory() : null
        );
    }
}
