package com.openblocks.feature.utility;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.util.XpUtils;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Block entity for {@link SprinklerBlock} using {@link SingleFluidStorage} (81,000 droplets) and {@link InventoryStorage}.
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

    private final InventoryStorage itemStorage = InventoryStorage.of(this.inventory, null);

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

    public InventoryStorage getItemStorage(@Nullable Direction side) {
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

        int dx = serverLevel.random.nextInt(radius * 2 + 1) - radius;
        int dz = serverLevel.random.nextInt(radius * 2 + 1) - radius;
        for (int dy = -1; dy <= 1; dy++) {
            BlockPos targetPos = this.worldPosition.offset(dx, dy, dz);
            BlockState targetState = serverLevel.getBlockState(targetPos);
            if (targetState.getBlock() instanceof BonemealableBlock bonemealable
                && bonemealable.isValidBonemealTarget(serverLevel, targetPos, targetState)) {
                if (hasBonemeal || serverLevel.random.nextFloat() < 0.25F) {
                    if (bonemealable.isBonemealSuccess(serverLevel, serverLevel.random, targetPos, targetState)) {
                        bonemealable.performBonemeal(serverLevel, serverLevel.random, targetPos, targetState);
                        if (hasBonemeal && serverLevel.random.nextInt(4) == 0) {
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
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.inventory.getItems(), registries);
        CompoundTag tankTag = new CompoundTag();
        this.waterTank.writeNbt(tankTag, registries);
        tag.put(TAG_TANK, tankTag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.inventory.clearContent();
        ContainerHelper.loadAllItems(tag, this.inventory.getItems(), registries);
        if (tag.contains(TAG_TANK)) {
            this.waterTank.readNbt(tag.getCompound(TAG_TANK), registries);
        }
    }
}
