package com.openblocks.feature.utility;

import com.openblocks.Config;
import com.openblocks.core.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

public class SprinklerBlockEntity extends BlockEntity {
    public static final int TANK_CAPACITY = 1000;
    public static final int WATER_PER_CYCLE = 25;
    private static final String TAG_INVENTORY = "Inventory";
    private static final String TAG_TANK = "Tank";

    private int tickCounter;

    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(Items.BONE_MEAL);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final FluidTank waterTank = new FluidTank(TANK_CAPACITY, stack -> stack.is(FluidTags.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    public SprinklerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPRINKLER.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public IFluidHandler getFluidHandler() {
        return waterTank;
    }

    public void tickServer() {
        if (!(level instanceof ServerLevel serverLevel) || !Config.isFeatureEnabled("sprinkler")) {
            return;
        }
        int interval = Config.COMMON_SPEC.isLoaded() ? Config.SPRINKLER_INTERVAL_TICKS.get() : 20;
        tickCounter++;
        if (tickCounter % interval != 0) {
            return;
        }
        if (waterTank.getFluidAmount() < WATER_PER_CYCLE) {
            return;
        }

        waterTank.drain(WATER_PER_CYCLE, IFluidHandler.FluidAction.EXECUTE);
        boolean hasBonemeal = !inventory.getStackInSlot(0).isEmpty();
        int radius = Config.COMMON_SPEC.isLoaded() ? Config.SPRINKLER_RADIUS.get() : 4;

        serverLevel.sendParticles(
                ParticleTypes.SPLASH,
                worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.4,
                worldPosition.getZ() + 0.5,
                6, radius * 0.4, 0.2, radius * 0.4, 0.02);

        int dx = serverLevel.random.nextInt(radius * 2 + 1) - radius;
        int dz = serverLevel.random.nextInt(radius * 2 + 1) - radius;
        for (int dy = -1; dy <= 1; dy++) {
            BlockPos targetPos = worldPosition.offset(dx, dy, dz);
            BlockState targetState = serverLevel.getBlockState(targetPos);
            if (targetState.getBlock() instanceof BonemealableBlock bonemealable
                    && bonemealable.isValidBonemealTarget(serverLevel, targetPos, targetState)) {
                if (hasBonemeal || serverLevel.random.nextFloat() < 0.25F) {
                    if (bonemealable.isBonemealSuccess(serverLevel, serverLevel.random, targetPos, targetState)) {
                        bonemealable.performBonemeal(serverLevel, serverLevel.random, targetPos, targetState);
                        if (hasBonemeal && serverLevel.random.nextInt(4) == 0) {
                            inventory.extractItem(0, 1, false);
                        }
                    }
                }
                break;
            }
        }
        setChanged();
    }

    public void dropContents(Level lvl, BlockPos pos) {
        ItemStack stack = inventory.getStackInSlot(0);
        if (!stack.isEmpty()) {
            Containers.dropItemStack(lvl, pos.getX(), pos.getY(), pos.getZ(), stack);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(TAG_INVENTORY, inventory.serializeNBT(registries));
        tag.put(TAG_TANK, waterTank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TAG_INVENTORY)) {
            inventory.deserializeNBT(registries, tag.getCompound(TAG_INVENTORY));
        }
        if (tag.contains(TAG_TANK)) {
            waterTank.readFromNBT(registries, tag.getCompound(TAG_TANK));
        }
    }
}
