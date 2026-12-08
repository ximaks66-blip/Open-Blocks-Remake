package com.openblocks.feature.paint;

import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;
import com.openblocks.core.util.OpenBlocksFluidStorage;
import com.openblocks.core.util.OpenBlocksItemStorage;

/**
 * Block entity for {@link PaintMixerBlock} with 6 item slots, a 4000 mB milk tank, and CMYK mixing.
 */
public class PaintMixerBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOT_CAN = 0;
    public static final int SLOT_MILK_BUCKET = 1;
    public static final int SLOT_CYAN = 2;
    public static final int SLOT_MAGENTA = 3;
    public static final int SLOT_YELLOW = 4;
    public static final int SLOT_BLACK = 5;
    public static final int SLOT_COUNT = 6;

    public static final int MILK_TANK_CAPACITY = 4000;
    public static final int MILK_PER_CAN = 1000;

    private static final String TAG_INVENTORY = "Inventory";
    private static final String TAG_MILK_TANK = "MilkTank";

    private final OpenBlocksItemStorage inventory = new OpenBlocksItemStorage(SLOT_COUNT) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return switch (slot) {
                case SLOT_CAN -> stack.getItem() instanceof PaintCanItem;
                case SLOT_MILK_BUCKET -> stack.is(Items.MILK_BUCKET) || stack.is(Items.BUCKET);
                case SLOT_CYAN -> stack.is(Items.DYE.pick(DyeColor.CYAN));
                case SLOT_MAGENTA -> stack.is(Items.DYE.pick(DyeColor.MAGENTA));
                case SLOT_YELLOW -> stack.is(Items.DYE.pick(DyeColor.YELLOW));
                case SLOT_BLACK -> stack.is(Items.DYE.pick(DyeColor.BLACK));
                default -> false;
            };
        }

        @Override
        protected void onStackContentsChanged(int slot) {
            if (slot == SLOT_MILK_BUCKET) {
                absorbMilkBucket();
            }
            setChanged();
        }
    };

    private final OpenBlocksFluidStorage milkTank = new OpenBlocksFluidStorage(
        MILK_TANK_CAPACITY,
        stack -> stack.is(Tags.Fluids.MILK) || stack.getFluid() == NeoForgeMod.MILK.get()
    ) {
        @Override
        protected void onFluidContentsChanged() {
            setChanged();
        }
    };
    private final int[] clientData = new int[3];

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
                case 0 -> milkTank.getFluidAmount();
                case 1 -> milkTank.getCapacity();
                case 2 -> computePreviewColor();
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
            return 3;
        }
    };

    public PaintMixerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PAINT_MIXER.get(), pos, state);
    }

    public OpenBlocksItemStorage getInventory() {
        return this.inventory;
    }

    public OpenBlocksFluidStorage getFluidHandler() {
        return this.milkTank;
    }

    public ContainerData getDataAccess() {
        return this.dataAccess;
    }

    public void absorbMilkBucket() {
        ItemStack bucketStack = this.inventory.getStackInSlot(SLOT_MILK_BUCKET);
        if (bucketStack.is(Items.MILK_BUCKET)) {
            FluidStack milk = new FluidStack(NeoForgeMod.MILK.get(), 1000);
            if (this.milkTank.fill(milk, false) == 1000) {
                this.milkTank.fill(milk, true);
                this.inventory.setStackInSlot(SLOT_MILK_BUCKET, new ItemStack(Items.BUCKET));
            }
        }
    }

    public int computePreviewColor() {
        float c = this.inventory.getStackInSlot(SLOT_CYAN).isEmpty() ? 0.0F : 1.0F;
        float m = this.inventory.getStackInSlot(SLOT_MAGENTA).isEmpty() ? 0.0F : 1.0F;
        float y = this.inventory.getStackInSlot(SLOT_YELLOW).isEmpty() ? 0.0F : 1.0F;
        float k = this.inventory.getStackInSlot(SLOT_BLACK).isEmpty() ? 0.0F : 1.0F;
        return PaintColorMath.mixCmyk(c, m, y, k);
    }

    public boolean mixPaint(int requestedColor) {
        absorbMilkBucket();

        ItemStack canSlot = this.inventory.getStackInSlot(SLOT_CAN);
        if (!canSlot.is(ModItems.PAINT_CAN.get())) {
            return false;
        }
        if (this.milkTank.getFluidAmount() < MILK_PER_CAN) {
            return false;
        }

        if (requestedColor != -1) return false;
        boolean hasC = !this.inventory.getStackInSlot(SLOT_CYAN).isEmpty();
        boolean hasM = !this.inventory.getStackInSlot(SLOT_MAGENTA).isEmpty();
        boolean hasY = !this.inventory.getStackInSlot(SLOT_YELLOW).isEmpty();
        boolean hasK = !this.inventory.getStackInSlot(SLOT_BLACK).isEmpty();
        if (!hasC && !hasM && !hasY && !hasK) {
            return false;
        }

        int targetColor = PaintColorMath.mixCmyk(
            hasC ? 1.0F : 0.0F,
            hasM ? 1.0F : 0.0F,
            hasY ? 1.0F : 0.0F,
            hasK ? 1.0F : 0.0F
        );

        this.milkTank.drain(MILK_PER_CAN, true);
        for (int slot = SLOT_CYAN; slot <= SLOT_BLACK; slot++) {
            ItemStack dyeStack = this.inventory.getStackInSlot(slot);
            if (!dyeStack.isEmpty()) {
                this.inventory.extractItem(slot, 1, false);
            }
        }

        this.inventory.setStackInSlot(SLOT_CAN, PaintCanItem.createFilled(targetColor, PaintCanItem.getDefaultCapacity()));
        setChanged();
        return true;
    }

    public void dropContents(Level level, BlockPos pos) {
        for (int i = 0; i < this.inventory.getSlots(); i++) {
            ItemStack stack = this.inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
                this.inventory.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putChild(TAG_INVENTORY, this.inventory);
        output.putChild(TAG_MILK_TANK, this.milkTank);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.readChild(TAG_INVENTORY, this.inventory);
        input.readChild(TAG_MILK_TANK, this.milkTank);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.openblocks.paint_mixer");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new PaintMixerMenu(containerId, playerInventory, this);
    }
}
