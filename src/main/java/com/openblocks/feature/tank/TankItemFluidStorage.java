package com.openblocks.feature.tank;

import com.openblocks.Config;
import com.openblocks.core.registry.ModDataComponents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

/** Transaction-aware fluid storage backed by the components of one tank item. */
public final class TankItemFluidStorage implements ResourceHandler<FluidResource> {
    private final ItemAccess itemAccess;

    public TankItemFluidStorage(ItemAccess itemAccess) {
        this.itemAccess = itemAccess;
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public FluidResource getResource(int index) {
        checkIndex(index);
        return FluidResource.of(getFluid());
    }

    @Override
    public long getAmountAsLong(int index) {
        checkIndex(index);
        return getFluid().getAmount();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        checkIndex(index);
        return resource.isEmpty() || isValid(index, resource) ? Config.getTankCapacityMb() : 0;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        checkIndex(index);
        FluidStack stored = getFluid();
        return !resource.isEmpty() && (stored.isEmpty() || resource.matches(stored));
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        checkIndex(index);
        if (amount <= 0 || !isValid(index, resource)) {
            return 0;
        }

        FluidStack stored = getFluid();
        int inserted = Math.min(amount, Config.getTankCapacityMb() - stored.getAmount());
        if (inserted <= 0) {
            return 0;
        }

        FluidStack updatedFluid = resource.toStack(stored.getAmount() + inserted);
        if (!replaceFluid(updatedFluid, transaction)) {
            return 0;
        }
        return inserted;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        checkIndex(index);
        FluidStack stored = getFluid();
        if (amount <= 0 || stored.isEmpty() || !resource.matches(stored)) {
            return 0;
        }

        int extracted = Math.min(amount, stored.getAmount());
        FluidStack updatedFluid = extracted == stored.getAmount()
            ? FluidStack.EMPTY
            : stored.copyWithAmount(stored.getAmount() - extracted);
        if (!replaceFluid(updatedFluid, transaction)) {
            return 0;
        }
        return extracted;
    }

    private FluidStack getFluid() {
        ItemStack stack = this.itemAccess.getResource().toStack();
        SimpleFluidContent content = stack.get(ModDataComponents.FLUID_CONTENT.get());
        return content == null ? FluidStack.EMPTY : content.copy();
    }

    private boolean replaceFluid(FluidStack fluid, TransactionContext transaction) {
        ItemStack updatedStack = this.itemAccess.getResource().toStack();
        if (updatedStack.isEmpty()) {
            return false;
        }

        if (fluid.isEmpty()) {
            updatedStack.remove(ModDataComponents.FLUID_CONTENT.get());
        } else {
            updatedStack.set(ModDataComponents.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(fluid));
        }

        try (Transaction nested = Transaction.open(transaction)) {
            if (this.itemAccess.exchange(ItemResource.of(updatedStack), 1, nested) != 1) {
                return false;
            }
            nested.commit();
            return true;
        }
    }

    private static void checkIndex(int index) {
        if (index != 0) {
            throw new IndexOutOfBoundsException(index);
        }
    }
}
