package com.openblocks.feature.xp;

import com.openblocks.Config;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class XpBottlerBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT = 1;
    public static final int SLOT_COUNT = 2;
    public static final int TANK_CAPACITY = 1600;
    public static final int PROGRESS_TICKS = 40;

    private static final String TAG_INVENTORY = "Inventory";
    private static final String TAG_TANK = "Tank";
    private static final String TAG_PROGRESS = "Progress";

    private int progress;

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return switch (slot) {
                case SLOT_INPUT -> stack.is(Items.GLASS_BOTTLE);
                case SLOT_OUTPUT -> stack.is(Items.EXPERIENCE_BOTTLE);
                default -> false;
            };
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final IItemHandler automationHandler = new IItemHandler() {
        @Override
        public int getSlots() {
            return SLOT_COUNT;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inventory.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot != SLOT_INPUT) {
                return stack;
            }
            return inventory.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != SLOT_OUTPUT) {
                return ItemStack.EMPTY;
            }
            return inventory.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return inventory.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == SLOT_INPUT && inventory.isItemValid(slot, stack);
        }
    };

    private final FluidTank tank = new FluidTank(TANK_CAPACITY, stack -> stack.is(ModTags.Fluids.EXPERIENCE)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> PROGRESS_TICKS;
                case 2 -> tank.getFluidAmount();
                case 3 -> tank.getCapacity();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return 4;
        }
    };

    public XpBottlerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.XP_BOTTLER.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public IItemHandler getAutomationItemHandler() {
        return automationHandler;
    }

    public IFluidHandler getFluidHandler() {
        return tank;
    }

    public ContainerData getDataAccess() {
        return dataAccess;
    }

    public int getProgress() {
        return progress;
    }

    public void tickServer() {
        if (level == null || level.isClientSide || !Config.isFeatureEnabled("xp_bottler")) {
            return;
        }

        int mbPerBottle = Config.COMMON_SPEC.isLoaded() ? Config.XP_BOTTLER_MB_PER_BOTTLE.get() : 160;
        if (!canBottle(mbPerBottle)) {
            if (progress != 0) {
                progress = 0;
                setChanged();
            }
            return;
        }

        progress++;
        if (progress >= PROGRESS_TICKS) {
            progress = 0;
            tank.drain(mbPerBottle, IFluidHandler.FluidAction.EXECUTE);
            inventory.extractItem(SLOT_INPUT, 1, false);
            inventory.insertItem(SLOT_OUTPUT, new ItemStack(Items.EXPERIENCE_BOTTLE), false);
            level.playSound(null, worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.7F, 1.0F);
        }
        setChanged();
    }

    private boolean canBottle(int mbPerBottle) {
        if (tank.getFluidAmount() < mbPerBottle) {
            return false;
        }
        ItemStack input = inventory.getStackInSlot(SLOT_INPUT);
        if (!input.is(Items.GLASS_BOTTLE)) {
            return false;
        }
        ItemStack output = inventory.getStackInSlot(SLOT_OUTPUT);
        if (output.isEmpty()) {
            return true;
        }
        return output.is(Items.EXPERIENCE_BOTTLE) && output.getCount() < output.getMaxStackSize();
    }

    public void dropContents(Level lvl, BlockPos pos) {
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(lvl, pos.getX(), pos.getY(), pos.getZ(), stack);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(TAG_INVENTORY, inventory.serializeNBT(registries));
        tag.put(TAG_TANK, tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt(TAG_PROGRESS, progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TAG_INVENTORY)) {
            inventory.deserializeNBT(registries, tag.getCompound(TAG_INVENTORY));
        }
        if (tag.contains(TAG_TANK)) {
            tank.readFromNBT(registries, tag.getCompound(TAG_TANK));
        }
        progress = tag.getInt(TAG_PROGRESS);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.openblocks.xp_bottler");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new XpBottlerMenu(containerId, playerInventory, this);
    }
}
