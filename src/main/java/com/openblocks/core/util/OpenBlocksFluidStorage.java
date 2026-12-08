package com.openblocks.core.util;

import java.util.function.Predicate;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * One-tank transactional fluid storage with a legacy handler view for existing machine logic.
 */
public class OpenBlocksFluidStorage extends FluidStacksResourceHandler {
    private final Predicate<FluidStack> validator;

    public OpenBlocksFluidStorage(int capacity) {
        this(capacity, stack -> true);
    }

    public OpenBlocksFluidStorage(int capacity, Predicate<FluidStack> validator) {
        super(1, capacity);
        this.validator = validator;
    }

    public FluidStack getFluid() {
        return FluidUtil.getStack(this, 0);
    }

    public int getFluidAmount() {
        return getAmountAsInt(0);
    }

    public int getCapacity() {
        return this.capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = Math.max(0, capacity);
    }

    public void setFluid(FluidStack fluid) {
        if (fluid.isEmpty()) {
            set(0, FluidResource.EMPTY, 0);
        } else {
            set(0, FluidResource.of(fluid), fluid.getAmount());
        }
    }

    public boolean isEmpty() {
        return getResource(0).isEmpty();
    }

    public int getTanks() {
        return size();
    }

    public FluidStack getFluidInTank(int tank) {
        return FluidUtil.getStack(this, tank);
    }

    public int getTankCapacity(int tank) {
        return this.capacity;
    }

    public boolean isFluidValid(int tank, FluidStack stack) {
        return !stack.isEmpty() && this.validator.test(stack);
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return !resource.isEmpty() && this.validator.test(resource.toStack(1));
    }

    public int fill(FluidStack resource, boolean execute) {
        if (resource.isEmpty()) {
            return 0;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = insert(0, FluidResource.of(resource), resource.getAmount(), transaction);
            if (execute) {
                transaction.commit();
            }
            return inserted;
        }
    }

    public FluidStack drain(FluidStack resource, boolean execute) {
        if (resource.isEmpty()) {
            return FluidStack.EMPTY;
        }
        FluidResource fluid = FluidResource.of(resource);
        try (Transaction transaction = Transaction.openRoot()) {
            int extracted = extract(0, fluid, resource.getAmount(), transaction);
            if (execute) {
                transaction.commit();
            }
            return extracted == 0 ? FluidStack.EMPTY : resource.copyWithAmount(extracted);
        }
    }

    public FluidStack drain(int maxDrain, boolean execute) {
        if (maxDrain <= 0) {
            return FluidStack.EMPTY;
        }
        FluidResource resource = getResource(0);
        if (resource.isEmpty()) {
            return FluidStack.EMPTY;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int extracted = extract(0, resource, maxDrain, transaction);
            if (execute) {
                transaction.commit();
            }
            return extracted == 0 ? FluidStack.EMPTY : resource.toStack(extracted);
        }
    }

    @Override
    protected void onContentsChanged(int index, FluidStack previousContents) {
        onFluidContentsChanged();
    }

    protected void onFluidContentsChanged() {
        // Optional callback for storage without an owning block entity.
    }
}
