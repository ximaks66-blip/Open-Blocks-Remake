package com.openblocks.compat.trinkets;

import com.openblocks.feature.grave.IGraveExtraInventoryProvider;
import eu.pb4.trinkets.api.TrinketsApi;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Optional Trinkets integration saving/clearing Trinket slots into Graves and checking equipped gadgets.
 */
public final class TrinketsCompat {
    private TrinketsCompat() {}

    public static void init() {
        IGraveExtraInventoryProvider.Registry.register(new TrinketsGraveProvider());
    }

    public static boolean hasEquippedItem(Player player, Item item) {
        var attachment = TrinketsApi.getAttachment(player);
        return attachment != null && attachment.isEquipped(item);
    }

    private static final class TrinketsGraveProvider implements IGraveExtraInventoryProvider {
        @Override
        public List<ItemStack> collectAndClearExtraDrops(ServerPlayer player) {
            List<ItemStack> collected = new ArrayList<>();
            var attachment = TrinketsApi.getAttachment(player);
            if (attachment == null) {
                return collected;
            }
            attachment.forEach((slot, stack) -> {
                if (!stack.isEmpty()) {
                    collected.add(stack.copy());
                    slot.set(ItemStack.EMPTY);
                }
            });
            return collected;
        }

        @Override
        public void captureForBackup(ServerPlayer player, List<ItemStack> out) {
            var attachment = TrinketsApi.getAttachment(player);
            if (attachment == null) {
                return;
            }
            attachment.forEach((slot, stack) -> {
                if (!stack.isEmpty()) {
                    out.add(stack.copy());
                }
            });
        }
    }
}
