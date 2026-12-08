package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.vacuum.VacuumHopperMenu;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;

/**
 * Central {@link MenuType} registry for OpenBlocks Modern (Fabric 1.21.1).
 */
public final class ModMenus {
    public static final MenuType<VacuumHopperMenu> VACUUM_HOPPER = Registry.register(
        BuiltInRegistries.MENU,
        OpenBlocks.id("vacuum_hopper"),
        new ExtendedScreenHandlerType<>(VacuumHopperMenu::new, BlockPos.STREAM_CODEC)
    );

    private ModMenus() {}

    public static void init() {}
}
