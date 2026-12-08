package com.openblocks.feature.tank;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.util.XpUtils;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Fluid Tank block entity backed by {@link SingleFluidStorage} (droplets) with throttled equalization,
 * throttled client sync, and {@link TankData} item persistence.
 */
public class TankBlockEntity extends BlockEntity {
    private final SingleFluidStorage fluidStorage = SingleFluidStorage.withFixedCapacity(
        getConfiguredCapacityDroplets(),
        this::onTankChanged
    );

    private boolean needsEqualize = false;
    private FluidVariant lastSyncedVariant = FluidVariant.blank();
    private long lastSyncedAmount = 0L;

    public TankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TANK, pos, state);
    }

    public static long getConfiguredCapacityDroplets() {
        return Math.max(1L, OpenBlocksConfig.getData().tankCapacityBuckets) * FluidConstants.BUCKET;
    }

    public SingleFluidStorage getFluidStorage() {
        return this.fluidStorage;
    }

    public FluidVariant getFluidVariant() {
        return this.fluidStorage.getResource();
    }

    public long getAmountDroplets() {
        return this.fluidStorage.getAmount();
    }

    public long getCapacityDroplets() {
        return this.fluidStorage.getCapacity();
    }

    public void markNeedsEqualize() {
        this.needsEqualize = true;
    }

    private void onTankChanged() {
        setChanged();
        markNeedsEqualize();
        syncIfNeeded();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TankBlockEntity blockEntity) {
        if (!blockEntity.needsEqualize) {
            return;
        }
        int interval = Math.max(1, OpenBlocksConfig.getData().tankEqualizeInterval);
        if (((level.getGameTime() + Math.abs(pos.hashCode())) % interval) != 0) {
            return;
        }
        blockEntity.needsEqualize = false;
        if (blockEntity.equalizeWithNeighbors(level, pos)) {
            blockEntity.needsEqualize = true;
        }
    }

    private boolean equalizeWithNeighbors(Level level, BlockPos pos) {
        if (this.fluidStorage.isResourceBlank() || this.fluidStorage.getAmount() <= 0L) {
            return false;
        }

        boolean moved = false;

        // Priority 1: Drain downward into Tank below
        BlockPos belowPos = pos.below();
        if (level.isLoaded(belowPos) && level.getBlockEntity(belowPos) instanceof TankBlockEntity belowTank) {
            long transferred = StorageUtil.move(
                this.fluidStorage,
                belowTank.fluidStorage,
                variant -> true,
                this.fluidStorage.getAmount(),
                null
            );
            if (transferred > 0L) {
                belowTank.markNeedsEqualize();
                moved = true;
            }
        }

        if (this.fluidStorage.isResourceBlank() || this.fluidStorage.getAmount() <= 0L) {
            return moved;
        }

        // Priority 2: Equalize horizontally with adjacent Tanks
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos neighborPos = pos.relative(dir);
            if (!level.isLoaded(neighborPos)
                || !(level.getBlockEntity(neighborPos) instanceof TankBlockEntity neighborTank)) {
                continue;
            }

            FluidVariant mine = this.fluidStorage.getResource();
            long myAmount = this.fluidStorage.getAmount();
            if (mine.isBlank() || myAmount <= 0L) {
                break;
            }

            FluidVariant theirs = neighborTank.fluidStorage.getResource();
            long theirAmount = neighborTank.fluidStorage.getAmount();
            if (!theirs.isBlank() && !mine.equals(theirs)) {
                continue;
            }

            long diff = myAmount - theirAmount;
            if (diff > 1L) {
                long toMove = diff / 2L;
                long transferred = StorageUtil.move(
                    this.fluidStorage,
                    neighborTank.fluidStorage,
                    variant -> true,
                    toMove,
                    null
                );
                if (transferred > 0L) {
                    neighborTank.markNeedsEqualize();
                    moved = true;
                }
            }
        }
        return moved;
    }

    private void syncIfNeeded() {
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        FluidVariant current = this.fluidStorage.getResource();
        long currentAmount = this.fluidStorage.getAmount();
        boolean variantChanged = !current.equals(this.lastSyncedVariant);
        boolean boundaryReached = (currentAmount == 0L && this.lastSyncedAmount != 0L)
            || (currentAmount == this.fluidStorage.getCapacity() && this.lastSyncedAmount != this.fluidStorage.getCapacity());
        long thresholdDroplets = XpUtils.mbToDroplets(OpenBlocksConfig.getData().tankSyncThresholdMb);

        if (variantChanged || boundaryReached || Math.abs(currentAmount - this.lastSyncedAmount) >= thresholdDroplets) {
            this.lastSyncedVariant = current;
            this.lastSyncedAmount = currentAmount;
            BlockState state = getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
            this.level.getLightEngine().checkBlock(this.worldPosition);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.fluidStorage.writeNbt(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.fluidStorage.readNbt(tag, registries);
        this.lastSyncedVariant = this.fluidStorage.getResource();
        this.lastSyncedAmount = this.fluidStorage.getAmount();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        this.fluidStorage.writeNbt(tag, registries);
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        FluidVariant variant = this.fluidStorage.getResource();
        long amount = this.fluidStorage.getAmount();
        if (!variant.isBlank() && amount > 0L) {
            components.set(ModDataComponents.TANK_DATA, new TankData(variant, amount));
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput componentInput) {
        super.applyImplicitComponents(componentInput);
        TankData data = componentInput.get(ModDataComponents.TANK_DATA);
        if (data != null && !data.isEmpty()) {
            this.fluidStorage.variant = data.variant();
            this.fluidStorage.amount = Math.min(data.amount(), this.fluidStorage.getCapacity());
            this.needsEqualize = true;
            this.lastSyncedVariant = this.fluidStorage.getResource();
            this.lastSyncedAmount = this.fluidStorage.getAmount();
        }
    }
}
