package com.openblocks.compat;

import net.neoforged.fml.ModList;

/**
 * Safe entry point for optional mod integrations.
 * All compat classes are strictly guarded behind {@link ModList#isLoaded(String)}.
 */
public final class CompatBootstrap {
    private CompatBootstrap() {}

    public static void init() {
        if (ModList.get().isLoaded("curios")) {
            com.openblocks.compat.curios.CuriosCompat.init();
        }
    }

    public static boolean hasCuriosEquipped(net.minecraft.world.entity.player.Player player, net.minecraft.world.item.Item item) {
        if (!ModList.get().isLoaded("curios")) {
            return false;
        }
        return com.openblocks.compat.curios.CuriosCompat.hasEquippedItem(player, item);
    }
}
