package com.openblocks.feature.utility;

import net.minecraft.world.level.storage.ValueInput;

import net.minecraft.world.level.storage.ValueOutput;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.util.XpUtils;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Block entity for {@link SprinklerBlock} using {@link SingleFluidStorage} (81,000 droplets) and {@link ContainerStorage}.
 */
public class SprinklerBlockEntity extends BlockEntity {
    public static final long TANK_CAPACITY_DROPLETS = FluidConstants.BUCKET; // 81,000 droplets (1,000 mB)
    public static final long WATER_PER_CYCLE_DROPLETS = XpUtils.mbToDroplets(25); // 2,025 droplets (25 mB)
    private static final String TAG_TANK = "Tank";

    private int tickCounter;

    private final SimpleContainer inventory = new SimpleContainer(1) {
        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return stack.is(Items.BONE_MEAL);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            SprinklerBlockEntity.this.setChanged();
        }
    };

    private final ContainerStorage itemStorage = ContainerStorage.of(this.inventory, null);

    private final SingleFluidStorage waterTank = new SingleFluidStorage() {
        @Override
        protected long getCapacity(FluidVariant variant) {
            return TANK_CAPACITY_DROPLETS;
        }

        @Override
        @SuppressWarnings("deprecation")
        protected boolean canInsert(FluidVariant variant) {
            return !variant.isBlank() && variant.getFluid().is(FluidTags.WATER);
        }

        @Override
        protected void onFinalCommit() {
            setChanged();
        }
    };

    public SprinklerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPRINKLER, pos, state);
    }

    public SimpleContainer getInventory() {
        return this.inventory;
    }

    public ContainerStorage getItemStorage(@Nullable Direction side) {
        return this.itemStorage;
    }

    public Storage<FluidVariant> getFluidStorage(@Nullable Direction side) {
        return this.waterTank;
    }

    public void tickServer() {
        if (!(this.level instanceof ServerLevel serverLevel) || !OpenBlocksConfig.isFeatureEnabled("sprinkler")) {
            return;
        }
        int interval = OpenBlocksConfig.getData().sprinklerIntervalTicks;
        this.tickCounter++;
        if (this.tickCounter % interval != 0) {
            return;
        }
        if (this.waterTank.getAmount() < WATER_PER_CYCLE_DROPLETS) {
            return;
        }

        try (Transaction tx = Transaction.openOuter()) {
            long drained = this.waterTank.extract(this.waterTank.getResource(), WATER_PER_CYCLE_DROPLETS, tx);
            if (drained != WATER_PER_CYCLE_DROPLETS) {
                return;
            }
            tx.commit();
        }

        boolean hasBonemeal = !this.inventory.getItem(0).isEmpty();
        int radius = OpenBlocksConfig.getData().sprinklerRadius;

        serverLevel.sendParticles(
            ParticleTypes.SPLASH,
            this.worldPosition.getX() + 0.5,
            this.worldPosition.getY() + 0.4,
            this.worldPosition.getZ() + 0.5,
            6, radius * 0.4, 0.2, radius * 0.4, 0.02
        );

        int dx = serverLevel.getRandom().nextInt(radius * 2 + 1) - radius;
        int dz = serverLevel.getRandom().nextInt(radius * 2 + 1) - radius;
        for (int dy = -1; dy <= 1; dy++) {
            BlockPos targetPos = this.worldPosition.offset(dx, dy, dz);
            BlockState targetState = serverLevel.getBlockState(targetPos);
            if (targetState.getBlock() instanceof BonemealableBlock bonemealable
                && bonemealable.isValidBonemealTarget(serverLevel, targetPos, targetState, BonemealSource.MOB)) {
                if (hasBonemeal || serverLevel.getRandom().nextFloat() < 0.25F) {
                    if (bonemealable.isBonemealSuccess(serverLevel, serverLevel.getRandom(), targetPos, targetState, BonemealSource.MOB)) {
                        bonemealable.performBonemeal(serverLevel, serverLevel.getRandom(), targetPos, targetState, BonemealSource.MOB);
                        if (hasBonemeal && serverLevel.getRandom().nextInt(4) == 0) {
                            this.inventory.removeItem(0, 1);
                        }
                    }
                }
                break;
            }
        }
        setChanged();
    }

    public void dropContents(Level lvl, BlockPos pos) {
        Containers.dropContents(lvl, pos, this.inventory);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.inventory.getItems());
        this.waterTank.writeValue(output.child(TAG_TANK));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.inventory.clearContent();
        ContainerHelper.loadAllItems(input, this.inventory.getItems());
        input.child(TAG_TANK).ifPresent(this.waterTank::readValue);
    }
}
