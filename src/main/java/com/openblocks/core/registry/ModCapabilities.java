package com.openblocks.core.registry;

import com.openblocks.Config;
import com.openblocks.feature.tank.TankItemFluidStorage;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Central capability registration on the Mod Event Bus for all blocks and items.
 */
public final class ModCapabilities {
    private ModCapabilities() {}

    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
            Capabilities.Fluid.BLOCK,
            ModBlockEntities.TANK.get(),
            (tank, side) -> Config.isFeatureEnabled("tank") ? tank.getFluidHandler() : null
        );
        event.registerBlockEntity(
            Capabilities.Fluid.BLOCK,
            ModBlockEntities.PAINT_MIXER.get(),
            (mixer, side) -> Config.isFeatureEnabled("canvas") ? mixer.getFluidHandler() : null
        );
        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.PAINT_MIXER.get(),
            (mixer, side) -> Config.isFeatureEnabled("canvas") ? mixer.getInventory() : null
        );
        event.registerItem(
            Capabilities.Fluid.ITEM,
            (stack, context) -> Config.isFeatureEnabled("tank") ? new TankItemFluidStorage(context.oneByOne()) : null,
            ModItems.TANK.get()
        );
        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.VACUUM_HOPPER.get(),
            (hopper, side) -> Config.isFeatureEnabled("vacuum_hopper") ? hopper.getItemHandlerForSide(side) : null
        );
        event.registerBlockEntity(
            Capabilities.Fluid.BLOCK,
            ModBlockEntities.VACUUM_HOPPER.get(),
            (hopper, side) -> Config.isFeatureEnabled("vacuum_hopper") ? hopper.getFluidHandlerForSide(side) : null
        );
        event.registerBlockEntity(
            Capabilities.Fluid.BLOCK,
            ModBlockEntities.XP_BOTTLER.get(),
            (bottler, side) -> Config.isFeatureEnabled("xp_bottler") ? bottler.getFluidHandler() : null
        );
        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.XP_BOTTLER.get(),
            (bottler, side) -> Config.isFeatureEnabled("xp_bottler") ? bottler.getInventory() : null
        );
        event.registerBlockEntity(
            Capabilities.Fluid.BLOCK,
            ModBlockEntities.AUTO_ANVIL.get(),
            (anvil, side) -> Config.isFeatureEnabled("auto_anvil") ? anvil.getFluidHandler() : null
        );
        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.AUTO_ANVIL.get(),
            (anvil, side) -> Config.isFeatureEnabled("auto_anvil") ? anvil.getInventory() : null
        );
        event.registerBlockEntity(
            Capabilities.Fluid.BLOCK,
            ModBlockEntities.AUTO_ENCHANTMENT_TABLE.get(),
            (table, side) -> Config.isFeatureEnabled("auto_enchantment_table") ? table.getFluidHandler() : null
        );
        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.AUTO_ENCHANTMENT_TABLE.get(),
            (table, side) -> Config.isFeatureEnabled("auto_enchantment_table") ? table.getInventory() : null
        );
        event.registerBlockEntity(
            Capabilities.Fluid.BLOCK,
            ModBlockEntities.SPRINKLER.get(),
            (sprinkler, side) -> Config.isFeatureEnabled("sprinkler") ? sprinkler.getFluidHandler() : null
        );
        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.SPRINKLER.get(),
            (sprinkler, side) -> Config.isFeatureEnabled("sprinkler") ? sprinkler.getInventory() : null
        );
        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.BLOCK_PLACER.get(),
            (placer, side) -> Config.isFeatureEnabled("block_placer") ? placer.getInventory() : null
        );
        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.ITEM_CANNON.get(),
            (cannon, side) -> Config.isFeatureEnabled("item_cannon") ? cannon.getInventory() : null
        );
    }
}
