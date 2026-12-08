package com.openblocks.feature.devnull;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModDataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Intercepts picked-up items matching a player's {@link DevNullItem} filter, filling up to max stack and voiding excess.
 */
public final class DevNullEventHandler {
    private DevNullEventHandler() {}

    public static boolean handlePickup(Player player, ItemEntity itemEntity) {
        if (!OpenBlocksConfig.isFeatureEnabled("dev_null") || !itemEntity.isAlive()) {
            return false;
        }
        ItemStack picked = itemEntity.getItem();
        if (picked.isEmpty()) {
            return false;
        }

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack invStack = player.getInventory().getItem(i);
            if (!(invStack.getItem() instanceof DevNullItem)) {
                continue;
            }
            DevNullData data = invStack.get(ModDataComponents.DEV_NULL_DATA);
            if (data == null) {
                continue;
            }
            ItemStack stored = data.getStoredStack();
            if (stored.isEmpty() || !ItemStack.isSameItemSameComponents(stored, picked)) {
                continue;
            }

            int space = Math.max(0, stored.getMaxStackSize() - stored.getCount());
            int toAdd = Math.min(space, picked.getCount());
            if (toAdd > 0) {
                stored.grow(toAdd);
                invStack.set(ModDataComponents.DEV_NULL_DATA, DevNullData.of(stored));
            }
            itemEntity.discard();
            player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ITEM_PICKUP,
                SoundSource.PLAYERS,
                0.2F,
                ((player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F
            );
            return true;
        }
        return false;
    }
}
