package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.devnull.DevNullMenu;
import com.openblocks.feature.luggage.LuggageMenu;
import com.openblocks.feature.paint.PaintMixerMenu;
import com.openblocks.feature.vacuum.VacuumHopperMenu;
import com.openblocks.feature.xp.AutoAnvilMenu;
import com.openblocks.feature.xp.AutoEnchantmentTableMenu;
import com.openblocks.feature.xp.XpBottlerMenu;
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

    public static final MenuType<XpBottlerMenu> XP_BOTTLER = Registry.register(
        BuiltInRegistries.MENU,
        OpenBlocks.id("xp_bottler"),
        new ExtendedScreenHandlerType<>(XpBottlerMenu::new, BlockPos.STREAM_CODEC)
    );

    public static final MenuType<AutoAnvilMenu> AUTO_ANVIL = Registry.register(
        BuiltInRegistries.MENU,
        OpenBlocks.id("auto_anvil"),
        new ExtendedScreenHandlerType<>(AutoAnvilMenu::new, BlockPos.STREAM_CODEC)
    );

    public static final MenuType<AutoEnchantmentTableMenu> AUTO_ENCHANTMENT_TABLE = Registry.register(
        BuiltInRegistries.MENU,
        OpenBlocks.id("auto_enchantment_table"),
        new ExtendedScreenHandlerType<>(AutoEnchantmentTableMenu::new, BlockPos.STREAM_CODEC)
    );

    private ModMenus() {}

    public static void init() {}
}
