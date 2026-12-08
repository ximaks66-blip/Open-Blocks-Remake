package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.devnull.DevNullMenu;
import com.openblocks.feature.luggage.LuggageMenu;
import com.openblocks.feature.vacuum.VacuumHopperMenu;
import com.openblocks.feature.paint.PaintMixerMenu;
import com.openblocks.feature.xp.AutoAnvilMenu;
import com.openblocks.feature.xp.AutoEnchantmentTableMenu;
import com.openblocks.feature.xp.XpBottlerMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
        DeferredRegister.create(Registries.MENU, OpenBlocks.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<VacuumHopperMenu>> VACUUM_HOPPER =
        MENUS.register("vacuum_hopper", () -> IMenuTypeExtension.create(VacuumHopperMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<LuggageMenu>> LUGGAGE =
        MENUS.register("luggage", () -> IMenuTypeExtension.create(LuggageMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<DevNullMenu>> DEV_NULL =
        MENUS.register("dev_null", () -> IMenuTypeExtension.create(DevNullMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<PaintMixerMenu>> PAINT_MIXER =
        MENUS.register("paint_mixer", () -> IMenuTypeExtension.create(PaintMixerMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<XpBottlerMenu>> XP_BOTTLER =
        MENUS.register("xp_bottler", () -> IMenuTypeExtension.create(XpBottlerMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<AutoAnvilMenu>> AUTO_ANVIL =
        MENUS.register("auto_anvil", () -> IMenuTypeExtension.create(AutoAnvilMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<AutoEnchantmentTableMenu>> AUTO_ENCHANTMENT_TABLE =
        MENUS.register("auto_enchantment_table", () -> IMenuTypeExtension.create(AutoEnchantmentTableMenu::new));

    private ModMenus() {}

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
}
