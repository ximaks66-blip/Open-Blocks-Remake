package com.openblocks.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

/**
 * Safe entry point for optional mod integrations.
 * All compat classes are strictly guarded behind {@link FabricLoader#isModLoaded(String)}.
 */
public final class CompatBootstrap {
    private CompatBootstrap() {}

    public static void init() {
        if (FabricLoader.getInstance().isModLoaded("trinkets")) {
            com.openblocks.compat.trinkets.TrinketsCompat.init();
        }
    }

    public static boolean hasTrinketEquipped(Player player, Item item) {
        if (!FabricLoader.getInstance().isModLoaded("trinkets")) {
            return false;
        }
        return com.openblocks.compat.trinkets.TrinketsCompat.hasEquippedItem(player, item);
    }
}
