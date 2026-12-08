package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.devnull.DevNullMenu;
import com.openblocks.feature.luggage.LuggageMenu;
import com.openblocks.feature.paint.PaintMixerMenu;
import com.openblocks.feature.vacuum.VacuumHopperMenu;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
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

    public static final MenuType<LuggageMenu> LUGGAGE = Registry.register(
        BuiltInRegistries.MENU,
        OpenBlocks.id("luggage"),
        new ExtendedScreenHandlerType<>(LuggageMenu::new, LuggageMenu.OpeningData.STREAM_CODEC)
    );

    public static final MenuType<DevNullMenu> DEV_NULL = Registry.register(
        BuiltInRegistries.MENU,
        OpenBlocks.id("dev_null"),
        new ExtendedScreenHandlerType<>(DevNullMenu::new, ByteBufCodecs.VAR_INT)
    );

    public static final MenuType<PaintMixerMenu> PAINT_MIXER = Registry.register(
        BuiltInRegistries.MENU,
        OpenBlocks.id("paint_mixer"),
        new ExtendedScreenHandlerType<>(PaintMixerMenu::new, BlockPos.STREAM_CODEC)
    );

    private ModMenus() {}

    public static void init() {}
}
