package com.openblocks.feature.xp;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModTags;
import com.openblocks.core.util.XpUtils;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Block entity for {@link XpBottlerBlock} storing Liquid XP in droplets via {@link SingleFluidStorage}
 * and automating bottle slots via {@link InventoryStorage}.
 */
public class XpBottlerBlockEntity extends BlockEntity implements ExtendedScreenHandlerFactory<BlockPos> {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT = 1;
    public static final int SLOT_COUNT = 2;
    public static final long TANK_CAPACITY_DROPLETS = FluidConstants.BUCKET * 4L; // 324,000 droplets (4,000 mB)
    public static final int PROGRESS_TICKS = 40;

    private static final String TAG_TANK = "Tank";
    private static final String TAG_PROGRESS = "Progress";
    private static final int[] ALL_SLOTS = {SLOT_INPUT, SLOT_OUTPUT};

    private int progress;

    private final BottlerContainer inventory = new BottlerContainer();
    private final InventoryStorage itemStorage = InventoryStorage.of(this.inventory, null);

    private final SingleFluidStorage tank = new SingleFluidStorage() {
        @Override
        protected long getCapacity(FluidVariant variant) {
            return TANK_CAPACITY_DROPLETS;
        }

        @Override
        protected boolean canInsert(FluidVariant variant) {
            return !variant.isBlank()
                && BuiltInRegistries.FLUID.wrapAsHolder(variant.getFluid()).is(ModTags.Fluids.EXPERIENCE);
        }

        @Override
        protected void onFinalCommit() {
            setChanged();
        }
    };

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> XpBottlerBlockEntity.this.progress;
                case 1 -> PROGRESS_TICKS;
                case 2 -> (int) XpUtils.dropletsToMb(XpBottlerBlockEntity.this.tank.getAmount());
                case 3 -> (int) XpUtils.dropletsToMb(TANK_CAPACITY_DROPLETS);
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
        super(ModBlockEntities.XP_BOTTLER, pos, state);
    }

    public SimpleContainer getInventory() {
        return this.inventory;
    }

    public InventoryStorage getItemStorage(@Nullable Direction side) {
        return this.itemStorage;
    }

    public Storage<FluidVariant> getFluidStorage(@Nullable Direction side) {
        return this.tank;
    }

    public SingleFluidStorage getTank() {
        return this.tank;
    }

    public ContainerData getDataAccess() {
        return this.dataAccess;
    }

    public int getProgress() {
        return this.progress;
    }

    public void tickServer() {
        if (this.level == null || this.level.isClientSide || !OpenBlocksConfig.isFeatureEnabled("xp_bottler")) {
            return;
        }

        int mbPerBottle = OpenBlocksConfig.getData().xpBottlerMbPerBottle;
        long dropletsPerBottle = XpUtils.mbToDroplets(mbPerBottle);
        if (!canBottle(dropletsPerBottle)) {
            if (this.progress != 0) {
                this.progress = 0;
                setChanged();
            }
            return;
        }

        this.progress++;
        if (this.progress >= PROGRESS_TICKS) {
            this.progress = 0;
            try (Transaction tx = Transaction.openOuter()) {
                long drained = this.tank.extract(this.tank.getResource(), dropletsPerBottle, tx);
                if (drained != dropletsPerBottle) {
                    return;
                }
                tx.commit();
            }
            this.inventory.removeItem(SLOT_INPUT, 1);
            ItemStack output = this.inventory.getItem(SLOT_OUTPUT);
            if (output.isEmpty()) {
                this.inventory.setItem(SLOT_OUTPUT, new ItemStack(Items.EXPERIENCE_BOTTLE));
            } else {
                output.grow(1);
            }
            this.level.playSound(null, this.worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.7F, 1.0F);
        }
        setChanged();
    }

    private boolean canBottle(long dropletsPerBottle) {
        if (this.tank.getAmount() < dropletsPerBottle) {
            return false;
        }
        ItemStack input = this.inventory.getItem(SLOT_INPUT);
        if (!input.is(Items.GLASS_BOTTLE)) {
            return false;
        }
        ItemStack output = this.inventory.getItem(SLOT_OUTPUT);
        if (output.isEmpty()) {
            return true;
        }
        return output.is(Items.EXPERIENCE_BOTTLE) && output.getCount() < output.getMaxStackSize();
    }

    public void dropContents(Level lvl, BlockPos pos) {
        Containers.dropContents(lvl, pos, this.inventory);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.inventory.getItems(), registries);
        CompoundTag tankTag = new CompoundTag();
        this.tank.writeNbt(tankTag, registries);
        tag.put(TAG_TANK, tankTag);
        tag.putInt(TAG_PROGRESS, this.progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.inventory.clearContent();
        ContainerHelper.loadAllItems(tag, this.inventory.getItems(), registries);
        if (tag.contains(TAG_TANK)) {
            this.tank.readNbt(tag.getCompound(TAG_TANK), registries);
        }
        this.progress = tag.getInt(TAG_PROGRESS);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.openblocks.xp_bottler");
    }

    @Override
    public BlockPos getScreenOpeningData(ServerPlayer player) {
        return this.worldPosition;
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new XpBottlerMenu(containerId, playerInventory, this);
    }

    private final class BottlerContainer extends SimpleContainer implements WorldlyContainer {
        private BottlerContainer() {
            super(SLOT_COUNT);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            XpBottlerBlockEntity.this.setChanged();
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return slot == SLOT_INPUT && stack.is(Items.GLASS_BOTTLE);
        }

        @Override
        public int[] getSlotsForFace(Direction side) {
            return ALL_SLOTS;
        }

        @Override
        public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
            return canPlaceItem(index, stack);
        }

        @Override
        public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
            return index == SLOT_OUTPUT;
        }
    }
}
