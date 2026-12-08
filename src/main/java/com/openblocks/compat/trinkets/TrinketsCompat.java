package com.openblocks.compat.trinkets;

import com.openblocks.feature.grave.IGraveExtraInventoryProvider;
import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketsApi;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
        return TrinketsApi.getTrinketComponent(player)
            .map(component -> component.isEquipped(item))
            .orElse(false);
    }

    private static final class TrinketsGraveProvider implements IGraveExtraInventoryProvider {
        @Override
        public List<ItemStack> collectAndClearExtraDrops(ServerPlayer player) {
            List<ItemStack> collected = new ArrayList<>();
            TrinketsApi.getTrinketComponent(player).ifPresent(component -> {
                for (Map<String, TrinketInventory> group : component.getInventory().values()) {
                    for (TrinketInventory inv : group.values()) {
                        for (int i = 0; i < inv.getContainerSize(); i++) {
                            ItemStack stack = inv.getItem(i);
                            if (!stack.isEmpty()) {
                                collected.add(stack.copy());
                                inv.setItem(i, ItemStack.EMPTY);
                            }
                        }
                    }
                }
            });
            return collected;
        }

        @Override
        public void captureForBackup(ServerPlayer player, List<ItemStack> out) {
            TrinketsApi.getTrinketComponent(player).ifPresent(component -> {
                for (Map<String, TrinketInventory> group : component.getInventory().values()) {
                    for (TrinketInventory inv : group.values()) {
                        for (int i = 0; i < inv.getContainerSize(); i++) {
                            ItemStack stack = inv.getItem(i);
                            if (!stack.isEmpty()) {
                                out.add(stack.copy());
                            }
                        }
                    }
                }
            });
        }
    }
}
