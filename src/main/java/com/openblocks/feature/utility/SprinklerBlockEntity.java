package com.openblocks.feature.utility;

import com.openblocks.Config;
import com.openblocks.core.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import com.openblocks.core.util.OpenBlocksFluidStorage;
import com.openblocks.core.util.OpenBlocksItemStorage;

public class SprinklerBlockEntity extends BlockEntity {
    public static final int TANK_CAPACITY = 1000;
    public static final int WATER_PER_CYCLE = 25;
    private static final String TAG_INVENTORY = "Inventory";
    private static final String TAG_TANK = "Tank";

    private int tickCounter;

    private final OpenBlocksItemStorage inventory = new OpenBlocksItemStorage(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(Items.BONE_MEAL);
        }

        @Override
        protected void onStackContentsChanged(int slot) {
            setChanged();
        }
    };

    private final OpenBlocksFluidStorage waterTank = new OpenBlocksFluidStorage(TANK_CAPACITY, stack -> stack.is(FluidTags.WATER)) {
        @Override
        protected void onFluidContentsChanged() {
            setChanged();
        }
    };

    public SprinklerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPRINKLER.get(), pos, state);
    }

    public OpenBlocksItemStorage getInventory() {
        return inventory;
    }

    public OpenBlocksFluidStorage getFluidHandler() {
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

        waterTank.drain(WATER_PER_CYCLE, true);
        boolean hasBonemeal = !inventory.getStackInSlot(0).isEmpty();
        int radius = Config.COMMON_SPEC.isLoaded() ? Config.SPRINKLER_RADIUS.get() : 4;

        serverLevel.sendParticles(
                ParticleTypes.SPLASH,
                worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.4,
                worldPosition.getZ() + 0.5,
                6, radius * 0.4, 0.2, radius * 0.4, 0.02);

        int dx = serverLevel.getRandom().nextInt(radius * 2 + 1) - radius;
        int dz = serverLevel.getRandom().nextInt(radius * 2 + 1) - radius;
        for (int dy = -1; dy <= 1; dy++) {
            BlockPos targetPos = worldPosition.offset(dx, dy, dz);
            BlockState targetState = serverLevel.getBlockState(targetPos);
            if (targetState.getBlock() instanceof BonemealableBlock bonemealable
                    && bonemealable.isValidBonemealTarget(serverLevel, targetPos, targetState, BonemealSource.INTERACTION)) {
                if (hasBonemeal || serverLevel.getRandom().nextFloat() < 0.25F) {
                    if (bonemealable.isBonemealSuccess(serverLevel, serverLevel.getRandom(), targetPos, targetState, BonemealSource.INTERACTION)) {
                        bonemealable.performBonemeal(serverLevel, serverLevel.getRandom(), targetPos, targetState, BonemealSource.INTERACTION);
                        if (hasBonemeal && serverLevel.getRandom().nextInt(4) == 0) {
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
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putChild(TAG_INVENTORY, inventory);
        output.putChild(TAG_TANK, waterTank);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.readChild(TAG_INVENTORY, inventory);
        input.readChild(TAG_TANK, waterTank);
    }
}
