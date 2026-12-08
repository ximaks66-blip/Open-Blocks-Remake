package com.openblocks.feature.xp;

import com.openblocks.Config;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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
import com.openblocks.core.util.OpenBlocksFluidStorage;
import com.openblocks.core.util.OpenBlocksItemStorage;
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
    private final int[] clientData = new int[4];

    private final OpenBlocksItemStorage inventory = new OpenBlocksItemStorage(SLOT_COUNT) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return switch (slot) {
                case SLOT_INPUT -> stack.is(Items.GLASS_BOTTLE);
                // The output is filled by the machine itself. Exposing it as invalid
                // prevents hoppers and automation from inserting bottles into it.
                case SLOT_OUTPUT -> false;
                default -> false;
            };
        }

        @Override
        protected void onStackContentsChanged(int slot) {
            setChanged();
        }
    };

    private final OpenBlocksFluidStorage tank = new OpenBlocksFluidStorage(TANK_CAPACITY, stack -> stack.is(ModTags.Fluids.EXPERIENCE)) {
        @Override
        protected void onFluidContentsChanged() {
            setChanged();
        }
    };

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            if (index < 0 || index >= getCount()) {
                return 0;
            }
            if (level != null && level.isClientSide()) {
                return clientData[index];
            }
            return switch (index) {
                case 0 -> progress;
                case 1 -> PROGRESS_TICKS;
                case 2 -> tank.getFluidAmount();
                case 3 -> tank.getCapacity();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index < 0 || index >= getCount()) {
                throw new IndexOutOfBoundsException(index);
            }
            if (level != null && level.isClientSide()) {
                clientData[index] = value;
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public XpBottlerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.XP_BOTTLER.get(), pos, state);
    }

    public OpenBlocksItemStorage getInventory() {
        return inventory;
    }

    public OpenBlocksFluidStorage getFluidHandler() {
        return tank;
    }

    public ContainerData getDataAccess() {
        return dataAccess;
    }

    public int getProgress() {
        return progress;
    }

    public void tickServer() {
        if (level == null || level.isClientSide() || !Config.isFeatureEnabled("xp_bottler")) {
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
            tank.drain(mbPerBottle, true);
            inventory.extractItem(SLOT_INPUT, 1, false);
            // Machine output is written internally; external insertions into this slot are rejected.
            ItemStack output = inventory.getStackInSlot(SLOT_OUTPUT);
            if (output.isEmpty()) {
                inventory.setStackInSlot(SLOT_OUTPUT, new ItemStack(Items.EXPERIENCE_BOTTLE));
            } else {
                output.grow(1);
                inventory.setStackInSlot(SLOT_OUTPUT, output);
            }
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
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putChild(TAG_INVENTORY, inventory);
        output.putChild(TAG_TANK, tank);
        output.putInt(TAG_PROGRESS, progress);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.readChild(TAG_INVENTORY, inventory);
        input.readChild(TAG_TANK, tank);
        progress = input.getIntOr(TAG_PROGRESS, 0);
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
