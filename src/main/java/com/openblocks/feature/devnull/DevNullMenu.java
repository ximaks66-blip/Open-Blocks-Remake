package com.openblocks.feature.devnull;

import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModMenus;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 1-slot configuration menu for {@link DevNullItem} backed by {@link ModDataComponents#DEV_NULL_DATA}.
 */
public class DevNullMenu extends AbstractContainerMenu {
    private final Inventory playerInventory;
    private final int devNullSlotIndex;
    private final SimpleContainer filterContainer;

    public DevNullMenu(int containerId, Inventory playerInventory, int devNullSlotIndex) {
        super(ModMenus.DEV_NULL, containerId);
        this.playerInventory = playerInventory;
        this.devNullSlotIndex = devNullSlotIndex;

        ItemStack held = getDevNullStack();
        ItemStack initial = ItemStack.EMPTY;
        if (held.getItem() instanceof DevNullItem) {
            DevNullData data = held.get(ModDataComponents.DEV_NULL_DATA);
            if (data != null) {
                initial = data.getStoredStack();
            }
        }

        this.filterContainer = new SimpleContainer(1) {
            @Override
            public boolean canPlaceItem(int index, ItemStack stack) {
                return !(stack.getItem() instanceof DevNullItem);
            }

            @Override
            public void setChanged() {
                super.setChanged();
                saveToDevNull();
            }
        };
        this.filterContainer.setItem(0, initial);

        addSlot(new Slot(this.filterContainer, 0, 80, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return !(stack.getItem() instanceof DevNullItem);
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int slotIdx = col + row * 9 + 9;
                addSlot(createLockedAwareSlot(playerInventory, slotIdx, 8 + col * 18, 84 + row * 18));
            }
        }

        for (int col = 0; col < 9; col++) {
            addSlot(createLockedAwareSlot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    private Slot createLockedAwareSlot(Inventory inv, int slotIdx, int x, int y) {
        if (slotIdx == this.devNullSlotIndex) {
            return new Slot(inv, slotIdx, x, y) {
                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            };
        }
        return new Slot(inv, slotIdx, x, y);
    }

    private ItemStack getDevNullStack() {
        if (this.devNullSlotIndex < 0 || this.devNullSlotIndex >= this.playerInventory.getContainerSize()) {
            return ItemStack.EMPTY;
        }
        return this.playerInventory.getItem(this.devNullSlotIndex);
    }

    private void saveToDevNull() {
        ItemStack held = getDevNullStack();
        if (held.getItem() instanceof DevNullItem) {
            ItemStack stored = this.filterContainer.getItem(0);
            if (stored.isEmpty()) {
                held.remove(ModDataComponents.DEV_NULL_DATA);
            } else {
                held.set(ModDataComponents.DEV_NULL_DATA, DevNullData.of(stored));
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();

        if (index == 0) {
            if (!moveItemStackTo(source, 1, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, 0, 1, false)) {
            return ItemStack.EMPTY;
        }

        if (source.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return getDevNullStack().getItem() instanceof DevNullItem;
    }
}
