package com.openblocks.feature.tank;

import com.openblocks.Config;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import com.openblocks.core.util.OpenBlocksFluidStorage;
import org.jetbrains.annotations.Nullable;

/**
 * Fluid Tank block entity with throttled multiblock equalization, throttled client sync,
 * and {@link SimpleFluidContent} item persistence.
 */
public class TankBlockEntity extends BlockEntity {
    private final OpenBlocksFluidStorage tank = new OpenBlocksFluidStorage(Config.getTankCapacityMb()) {
        @Override
        protected void onFluidContentsChanged() {
            setChanged();
            markNeedsEqualize();
            syncIfNeeded();
        }
    };

    private boolean needsEqualize = false;
    private FluidStack lastSyncedFluid = FluidStack.EMPTY;
    private int lastSyncedAmount = 0;

    public TankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TANK.get(), pos, state);
    }

    public OpenBlocksFluidStorage getFluidHandler() {
        return this.tank;
    }

    public FluidStack getFluid() {
        return this.tank.getFluid();
    }

    public int getFluidAmount() {
        return this.tank.getFluidAmount();
    }

    public int getCapacity() {
        return this.tank.getCapacity();
    }

    public void markNeedsEqualize() {
        this.needsEqualize = true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TankBlockEntity blockEntity) {
        if (!blockEntity.needsEqualize) {
            return;
        }
        int interval = Config.TANK_EQUALIZE_INTERVAL.get();
        if (((level.getGameTime() + Math.abs(pos.hashCode())) % interval) != 0) {
            return;
        }
        blockEntity.needsEqualize = false;
        if (blockEntity.equalizeWithNeighbors(level, pos)) {
            blockEntity.needsEqualize = true;
        }
    }

    private boolean equalizeWithNeighbors(Level level, BlockPos pos) {
        if (this.tank.isEmpty()) {
            return false;
        }

        boolean moved = false;

        // Priority 1: Drain downward into Tank below
        BlockPos belowPos = pos.below();
        if (level.isLoaded(belowPos) && level.getBlockEntity(belowPos) instanceof TankBlockEntity belowTank) {
            int transferred = transferFluid(this.tank, belowTank.tank, this.tank.getFluidAmount());
            if (transferred > 0) {
                belowTank.markNeedsEqualize();
                moved = true;
            }
        }

        if (this.tank.isEmpty()) {
            return moved;
        }

        // Priority 2: Equalize horizontally with adjacent Tanks
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos neighborPos = pos.relative(dir);
            if (!level.isLoaded(neighborPos)
                || !(level.getBlockEntity(neighborPos) instanceof TankBlockEntity neighborTank)) {
                continue;
            }

            FluidStack mine = this.tank.getFluid();
            FluidStack theirs = neighborTank.tank.getFluid();
            if (mine.isEmpty()) {
                break;
            }
            if (!theirs.isEmpty() && !FluidStack.isSameFluidSameComponents(mine, theirs)) {
                continue;
            }

            int diff = mine.getAmount() - theirs.getAmount();
            if (diff > 1) {
                int toMove = diff / 2;
                int transferred = transferFluid(this.tank, neighborTank.tank, toMove);
                if (transferred > 0) {
                    neighborTank.markNeedsEqualize();
                    moved = true;
                }
            }
        }
        return moved;
    }

    private static int transferFluid(OpenBlocksFluidStorage from, OpenBlocksFluidStorage to, int maxAmount) {
        if (maxAmount <= 0 || from.isEmpty()) {
            return 0;
        }
        FluidStack drainedSim = from.drain(maxAmount, false);
        if (drainedSim.isEmpty()) {
            return 0;
        }
        int accepted = to.fill(drainedSim, true);
        if (accepted > 0) {
            from.drain(accepted, true);
        }
        return accepted;
    }

    private void syncIfNeeded() {
        if (this.level == null || this.level.isClientSide()) {
            return;
        }
        FluidStack current = this.tank.getFluid();
        int currentAmount = current.getAmount();
        boolean typeChanged = current.isEmpty() != this.lastSyncedFluid.isEmpty()
            || (!current.isEmpty() && !FluidStack.isSameFluidSameComponents(current, this.lastSyncedFluid));
        boolean boundaryReached = (currentAmount == 0 && this.lastSyncedAmount != 0)
            || (currentAmount == this.tank.getCapacity() && this.lastSyncedAmount != this.tank.getCapacity());
        int threshold = Config.TANK_SYNC_THRESHOLD_MB.get();

        if (typeChanged || boundaryReached || Math.abs(currentAmount - this.lastSyncedAmount) >= threshold) {
            this.lastSyncedFluid = current.copy();
            this.lastSyncedAmount = currentAmount;
            BlockState state = getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
            this.level.getLightEngine().checkBlock(this.worldPosition);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        this.tank.serialize(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.tank.setCapacity(Config.getTankCapacityMb());
        this.tank.deserialize(input);
        this.lastSyncedFluid = this.tank.getFluid().copy();
        this.lastSyncedAmount = this.tank.getFluidAmount();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!this.tank.isEmpty()) {
            components.set(ModDataComponents.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(this.tank.getFluid()));
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter componentInput) {
        super.applyImplicitComponents(componentInput);
        SimpleFluidContent content = componentInput.get(ModDataComponents.FLUID_CONTENT.get());
        if (content != null && !content.isEmpty()) {
            this.tank.setCapacity(Config.getTankCapacityMb());
            this.tank.setFluid(content.copy());
            this.needsEqualize = true;
            this.lastSyncedFluid = this.tank.getFluid().copy();
            this.lastSyncedAmount = this.tank.getFluidAmount();
        }
    }
}
