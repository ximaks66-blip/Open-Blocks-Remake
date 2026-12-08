package com.openblocks.feature.grave;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Isolated extension point allowing optional compat modules (e.g. {@code compat/trinkets})
 * to contribute equipped items to player Graves and backups without coupling Grave core to optional mods.
 */
public interface IGraveExtraInventoryProvider {
    List<ItemStack> collectAndClearExtraDrops(ServerPlayer player);

    void captureForBackup(ServerPlayer player, List<ItemStack> out);

    final class Registry {
        private static final List<IGraveExtraInventoryProvider> PROVIDERS = new CopyOnWriteArrayList<>();

        private Registry() {}

        public static void register(IGraveExtraInventoryProvider provider) {
            PROVIDERS.add(provider);
        }

        public static List<IGraveExtraInventoryProvider> getProviders() {
            return PROVIDERS;
        }
    }
}
