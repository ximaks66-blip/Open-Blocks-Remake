package com.openblocks.core.util;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * Transactional item storage with a small legacy slot view for existing menu and machine logic.
 */
public class OpenBlocksItemStorage extends ItemStacksResourceHandler {
    public OpenBlocksItemStorage(int size) {
        super(size);
    }

    public int getSlots() {
        return size();
    }

    public ItemStack getStackInSlot(int slot) {
        ItemResource resource = getResource(slot);
        return resource.isEmpty() ? ItemStack.EMPTY : resource.toStack(getAmountAsInt(slot));
    }

    public void setStackInSlot(int slot, ItemStack stack) {
        set(slot, ItemResource.of(stack), stack.getCount());
    }

    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = insert(slot, ItemResource.of(stack), stack.getCount(), transaction);
            if (!simulate) {
                transaction.commit();
            }
            int remaining = stack.getCount() - inserted;
            return remaining == 0 ? ItemStack.EMPTY : stack.copyWithCount(remaining);
        }
    }

    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount <= 0) {
            return ItemStack.EMPTY;
        }
        ItemResource resource = getResource(slot);
        if (resource.isEmpty()) {
            return ItemStack.EMPTY;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int extracted = extract(slot, resource, amount, transaction);
            if (!simulate) {
                transaction.commit();
            }
            return extracted == 0 ? ItemStack.EMPTY : resource.toStack(extracted);
        }
    }

    public int getSlotLimit(int slot) {
        return getCapacityAsInt(slot, ItemResource.EMPTY);
    }

    public boolean isItemValid(int slot, ItemStack stack) {
        return !stack.isEmpty();
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        return !resource.isEmpty() && isItemValid(slot, resource.toStack(1));
    }

    @Override
    protected int getCapacity(int index, ItemResource resource) {
        return resource.isEmpty() ? ItemStack.EMPTY.getMaxStackSize() : resource.getMaxStackSize();
    }

    @Override
    protected void onContentsChanged(int index, ItemStack previousContents) {
        onStackContentsChanged(index);
    }

    protected void onStackContentsChanged(int slot) {
        // Optional callback for storage without an owning block entity.
    }
}
