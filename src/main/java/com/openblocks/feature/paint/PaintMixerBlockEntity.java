package com.openblocks.feature.paint;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.util.XpUtils;
import java.util.Collections;
import java.util.Iterator;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

/**
 * Block entity for {@link PaintMixerBlock} with 6 item slots, a 324,000-droplet (4 buckets) milk tank,
 * and CMYK mixing.
 */
public class PaintMixerBlockEntity extends BlockEntity implements ExtendedScreenHandlerFactory<BlockPos> {
    public static final int SLOT_CAN = 0;
    public static final int SLOT_MILK_BUCKET = 1;
    public static final int SLOT_CYAN = 2;
    public static final int SLOT_MAGENTA = 3;
    public static final int SLOT_YELLOW = 4;
    public static final int SLOT_BLACK = 5;
    public static final int SLOT_COUNT = 6;

    public static final long MILK_CAPACITY_DROPLETS = FluidConstants.BUCKET * 4L;
    public static final long MILK_PER_CAN_DROPLETS = FluidConstants.BUCKET;

    public static final TagKey<Fluid> MILK_FLUID_TAG = TagKey.create(
        Registries.FLUID,
        ResourceLocation.fromNamespaceAndPath("c", "milk")
    );

    private static final String TAG_MILK_DROPLETS = "MilkDroplets";

    private boolean absorbingMilk = false;
    private long milkDroplets = 0L;

    private final SimpleContainer inventory = new SimpleContainer(SLOT_COUNT) {
        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return isItemValid(slot, stack);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            if (!PaintMixerBlockEntity.this.absorbingMilk) {
                absorbMilkBucket();
            }
            PaintMixerBlockEntity.this.setChanged();
        }
    };

    private final InventoryStorage itemStorage = InventoryStorage.of(this.inventory, null);
    private final MilkFluidStorage milkFluidStorage = new MilkFluidStorage();

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> (int) XpUtils.dropletsToMb(PaintMixerBlockEntity.this.milkDroplets);
                case 1 -> (int) XpUtils.dropletsToMb(MILK_CAPACITY_DROPLETS);
                case 2 -> computePreviewColor();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return 3;
        }
    };

    public PaintMixerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PAINT_MIXER, pos, state);
    }

    public static boolean isItemValid(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_CAN -> stack.getItem() instanceof PaintCanItem;
            case SLOT_MILK_BUCKET -> stack.is(Items.MILK_BUCKET) || stack.is(Items.BUCKET);
            case SLOT_CYAN -> stack.is(Items.CYAN_DYE);
            case SLOT_MAGENTA -> stack.is(Items.MAGENTA_DYE);
            case SLOT_YELLOW -> stack.is(Items.YELLOW_DYE);
            case SLOT_BLACK -> stack.is(Items.BLACK_DYE);
            default -> false;
        };
    }

    public SimpleContainer getInventory() {
        return this.inventory;
    }

    public InventoryStorage getItemStorage(@Nullable Direction side) {
        return this.itemStorage;
    }

    public Storage<FluidVariant> getFluidStorage(@Nullable Direction side) {
        return this.milkFluidStorage;
    }

    public ContainerData getDataAccess() {
        return this.dataAccess;
    }

    public long getMilkDroplets() {
        return this.milkDroplets;
    }

    public boolean canInsertMilkBucket() {
        return this.milkDroplets + FluidConstants.BUCKET <= MILK_CAPACITY_DROPLETS;
    }

    public boolean tryInsertMilkBucket() {
        if (!canInsertMilkBucket()) {
            return false;
        }
        this.milkDroplets += FluidConstants.BUCKET;
        onMilkChanged();
        return true;
    }

    public void absorbMilkBucket() {
        if (this.absorbingMilk) {
            return;
        }
        ItemStack bucketStack = this.inventory.getItem(SLOT_MILK_BUCKET);
        if (bucketStack.is(Items.MILK_BUCKET) && canInsertMilkBucket()) {
            this.absorbingMilk = true;
            try {
                this.milkDroplets += FluidConstants.BUCKET;
                this.inventory.setItem(SLOT_MILK_BUCKET, new ItemStack(Items.BUCKET));
                onMilkChanged();
            } finally {
                this.absorbingMilk = false;
            }
        }
    }

    public int computePreviewColor() {
        float c = this.inventory.getItem(SLOT_CYAN).isEmpty() ? 0.0F : 1.0F;
        float m = this.inventory.getItem(SLOT_MAGENTA).isEmpty() ? 0.0F : 1.0F;
        float y = this.inventory.getItem(SLOT_YELLOW).isEmpty() ? 0.0F : 1.0F;
        float k = this.inventory.getItem(SLOT_BLACK).isEmpty() ? 0.0F : 1.0F;
        return PaintColorMath.mixCmyk(c, m, y, k);
    }

    public boolean mixPaint(int requestedColor) {
        if (!OpenBlocksConfig.isFeatureEnabled("paint_mixer")) {
            return false;
        }
        absorbMilkBucket();

        ItemStack canSlot = this.inventory.getItem(SLOT_CAN);
        if (!canSlot.is(ModItems.PAINT_CAN)) {
            return false;
        }
        if (this.milkDroplets < MILK_PER_CAN_DROPLETS) {
            return false;
        }
        if (requestedColor != -1) {
            return false;
        }

        boolean hasC = !this.inventory.getItem(SLOT_CYAN).isEmpty();
        boolean hasM = !this.inventory.getItem(SLOT_MAGENTA).isEmpty();
        boolean hasY = !this.inventory.getItem(SLOT_YELLOW).isEmpty();
        boolean hasK = !this.inventory.getItem(SLOT_BLACK).isEmpty();
        if (!hasC && !hasM && !hasY && !hasK) {
            return false;
        }

        int targetColor = PaintColorMath.mixCmyk(
            hasC ? 1.0F : 0.0F,
            hasM ? 1.0F : 0.0F,
            hasY ? 1.0F : 0.0F,
            hasK ? 1.0F : 0.0F
        );

        this.milkDroplets -= MILK_PER_CAN_DROPLETS;
        for (int slot = SLOT_CYAN; slot <= SLOT_BLACK; slot++) {
            ItemStack dyeStack = this.inventory.getItem(slot);
            if (!dyeStack.isEmpty()) {
                this.inventory.removeItem(slot, 1);
            }
        }

        this.inventory.setItem(SLOT_CAN, PaintCanItem.createFilled(targetColor, PaintCanItem.getDefaultCapacity()));
        onMilkChanged();
        return true;
    }

    public void dropContents(Level level, BlockPos pos) {
        Containers.dropContents(level, pos, this.inventory);
    }

    private void onMilkChanged() {
        setChanged();
        if (this.level != null && !this.level.isClientSide) {
            BlockState state = getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.inventory.getItems(), registries);
        tag.putLong(TAG_MILK_DROPLETS, this.milkDroplets);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.inventory.clearContent();
        ContainerHelper.loadAllItems(tag, this.inventory.getItems(), registries);
        this.milkDroplets = Math.clamp(tag.getLong(TAG_MILK_DROPLETS), 0L, MILK_CAPACITY_DROPLETS);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putLong(TAG_MILK_DROPLETS, this.milkDroplets);
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.openblocks.paint_mixer");
    }

    @Override
    public BlockPos getScreenOpeningData(ServerPlayer player) {
        return this.worldPosition;
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new PaintMixerMenu(containerId, playerInventory, this);
    }

    private final class MilkFluidStorage extends SnapshotParticipant<Long> implements Storage<FluidVariant> {
        private final StorageView<FluidVariant> view = new StorageView<>() {
            @Override
            public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
                return 0L;
            }

            @Override
            public boolean isResourceBlank() {
                return true;
            }

            @Override
            public FluidVariant getResource() {
                return FluidVariant.blank();
            }

            @Override
            public long getAmount() {
                return PaintMixerBlockEntity.this.milkDroplets;
            }

            @Override
            public long getCapacity() {
                return MILK_CAPACITY_DROPLETS;
            }
        };

        @Override
        public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            StoragePreconditions.notBlankNotNegative(resource, maxAmount);
            if (!BuiltInRegistries.FLUID.wrapAsHolder(resource.getFluid()).is(MILK_FLUID_TAG)) {
                return 0L;
            }
            long room = MILK_CAPACITY_DROPLETS - PaintMixerBlockEntity.this.milkDroplets;
            long accepted = Math.min(maxAmount, room);
            if (accepted > 0L) {
                updateSnapshots(transaction);
                PaintMixerBlockEntity.this.milkDroplets += accepted;
            }
            return accepted;
        }

        @Override
        public boolean supportsExtraction() {
            return false;
        }

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            return 0L;
        }

        @Override
        public Iterator<StorageView<FluidVariant>> iterator() {
            return Collections.singletonList(this.view).iterator();
        }

        @Override
        protected Long createSnapshot() {
            return PaintMixerBlockEntity.this.milkDroplets;
        }

        @Override
        protected void readSnapshot(Long snapshot) {
            PaintMixerBlockEntity.this.milkDroplets = snapshot;
        }

        @Override
        protected void onFinalCommit() {
            onMilkChanged();
        }
    }
}
