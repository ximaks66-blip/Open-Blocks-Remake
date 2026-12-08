package com.openblocks.compat.curios;

import com.openblocks.feature.grave.IGraveExtraInventoryProvider;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

public final class CuriosCompat {
    private CuriosCompat() {}

    public static void init() {
        IGraveExtraInventoryProvider.Registry.register(new CuriosGraveProvider());
    }

    public static boolean hasEquippedItem(Player player, Item item) {
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.findFirstCurio(item).isPresent())
                .orElse(false);
    }

    private static final class CuriosGraveProvider implements IGraveExtraInventoryProvider {
        @Override
        public List<ItemStack> collectAndClearExtraDrops(ServerPlayer player) {
            List<ItemStack> collected = new ArrayList<>();
            CuriosApi.getCuriosInventory(player).ifPresent(inv -> {
                inv.getCurios().values().forEach(stacksHandler -> {
                    var stacks = stacksHandler.getStacks();
                    for (int i = 0; i < stacks.getSlots(); i++) {
                        ItemStack stack = stacks.getStackInSlot(i);
                        if (!stack.isEmpty()) {
                            collected.add(stack.copy());
                            stacks.setStackInSlot(i, ItemStack.EMPTY);
                        }
                    }
                });
            });
            return collected;
        }

        @Override
        public void captureForBackup(ServerPlayer player, List<ItemStack> out) {
            CuriosApi.getCuriosInventory(player).ifPresent(inv -> {
                inv.getCurios().values().forEach(stacksHandler -> {
                    var stacks = stacksHandler.getStacks();
                    for (int i = 0; i < stacks.getSlots(); i++) {
                        ItemStack stack = stacks.getStackInSlot(i);
                        if (!stack.isEmpty()) {
                            out.add(stack.copy());
                        }
                    }
                });
            });
        }
    }
}
