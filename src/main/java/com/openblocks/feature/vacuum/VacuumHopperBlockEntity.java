package com.openblocks.feature.vacuum;

import com.openblocks.Config;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.registry.ModTags;
import com.openblocks.core.util.XpUtils;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import com.openblocks.core.util.OpenBlocksFluidStorage;
import com.openblocks.core.util.OpenBlocksItemStorage;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

/**
 * Vacuum Hopper block entity holding 10 item slots, an internal Liquid XP tank (1100 mB),
 * and separate sided auto-output configurations for items and fluids.
 */
public class VacuumHopperBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOT_COUNT = 10;
    public static final int XP_TANK_CAPACITY = XpUtils.xpToLiquid(XpUtils.getXpForLevel(5)); // 55 XP = 1100 mB

    private static final String TAG_INVENTORY = "Inventory";
    private static final String TAG_XP_TANK = "XpTank";
    private static final String TAG_ITEM_OUTPUTS = "ItemOutputs";
    private static final String TAG_FLUID_OUTPUTS = "FluidOutputs";
    private static final double PICKUP_DISTANCE_SQR = 2.25;
    private static final double PULL_STRENGTH = 0.08;

    private final OpenBlocksItemStorage inventory = new OpenBlocksItemStorage(SLOT_COUNT) {
        @Override
        protected void onStackContentsChanged(int slot) {
            setChanged();
        }
    };

    private final OpenBlocksFluidStorage xpTank = new OpenBlocksFluidStorage(XP_TANK_CAPACITY, stack -> stack.is(ModTags.Fluids.EXPERIENCE)) {
        @Override
        protected void onFluidContentsChanged() {
            setChanged();
        }
    };

    private final EnumSet<Direction> itemOutputs = EnumSet.noneOf(Direction.class);
    private final EnumSet<Direction> fluidOutputs = EnumSet.noneOf(Direction.class);
    private final int[] clientData = new int[4];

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
                case 0 -> xpTank.getFluidAmount();
                case 1 -> xpTank.getCapacity();
                case 2 -> encodeDirectionMask(itemOutputs);
                case 3 -> encodeDirectionMask(fluidOutputs);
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

    public VacuumHopperBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VACUUM_HOPPER.get(), pos, state);
    }

    public OpenBlocksItemStorage getInventory() {
        return this.inventory;
    }

    public OpenBlocksFluidStorage getXpTank() {
        return this.xpTank;
    }

    public ContainerData getDataAccess() {
        return this.dataAccess;
    }

    public boolean isItemOutputEnabled(Direction side) {
        return this.itemOutputs.contains(side);
    }

    public boolean isFluidOutputEnabled(Direction side) {
        return this.fluidOutputs.contains(side);
    }

    public void setItemOutput(Direction side, boolean enabled) {
        if (enabled) {
            this.itemOutputs.add(side);
        } else {
            this.itemOutputs.remove(side);
        }
        onSideConfigChanged();
    }

    public void setFluidOutput(Direction side, boolean enabled) {
        if (enabled) {
            this.fluidOutputs.add(side);
        } else {
            this.fluidOutputs.remove(side);
        }
        onSideConfigChanged();
    }

    public void toggleSide(Direction side, boolean isFluid) {
        if (isFluid) {
            setFluidOutput(side, !isFluidOutputEnabled(side));
        } else {
            setItemOutput(side, !isItemOutputEnabled(side));
        }
    }

    private void onSideConfigChanged() {
        setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.invalidateCapabilities(this.worldPosition);
            BlockState state = getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    public @Nullable OpenBlocksItemStorage getItemHandlerForSide(@Nullable Direction side) {
        if (side == null || this.itemOutputs.contains(side)) {
            return this.inventory;
        }
        return null;
    }

    public @Nullable OpenBlocksFluidStorage getFluidHandlerForSide(@Nullable Direction side) {
        if (side == null || this.fluidOutputs.contains(side)) {
            return this.xpTank;
        }
        return null;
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

    public static void serverTick(Level level, BlockPos pos, BlockState state, VacuumHopperBlockEntity hopper) {
        if (!Config.isFeatureEnabled("vacuum_hopper")) {
            return;
        }

        long gameTime = level.getGameTime();
        int scanInterval = Config.VACUUM_HOPPER_SCAN_INTERVAL.get();
        if (gameTime % scanInterval == 0) {
            hopper.attractAndCollect(level, pos);
        }

        if (gameTime % 4 == 0) {
            hopper.exportToNeighbors(level, pos);
        }
    }

    private void attractAndCollect(Level level, BlockPos pos) {
        double radius = Config.VACUUM_HOPPER_RADIUS.get();
        Vec3 center = Vec3.atCenterOf(pos);
        AABB box = new AABB(pos).inflate(radius);

        List<Entity> targets = level.getEntitiesOfClass(
            Entity.class,
            box,
            entity -> entity.isAlive() && (entity instanceof ItemEntity || entity instanceof ExperienceOrb)
        );
        if (targets.isEmpty()) {
            return;
        }

        for (Entity entity : targets) {
            Vec3 delta = center.subtract(entity.position());
            double distSqr = delta.lengthSqr();
            if (distSqr <= PICKUP_DISTANCE_SQR) {
                if (entity instanceof ItemEntity itemEntity) {
                    tryAbsorbItem(itemEntity);
                } else if (entity instanceof ExperienceOrb orb) {
                    tryAbsorbXpOrb(orb);
                }
            } else {
                Vec3 pull = delta.normalize().scale(PULL_STRENGTH);
                entity.setDeltaMovement(entity.getDeltaMovement().add(pull));
            }
        }
    }

    private void tryAbsorbItem(ItemEntity itemEntity) {
        ItemStack stack = itemEntity.getItem();
        if (stack.isEmpty()) {
            return;
        }
        int inserted;
        try (Transaction simulation = Transaction.openRoot()) {
            inserted = this.inventory.insert(ItemResource.of(stack), stack.getCount(), simulation);
        }
        if (inserted <= 0) {
            return;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            inserted = this.inventory.insert(ItemResource.of(stack), stack.getCount(), transaction);
            if (inserted > 0) {
                transaction.commit();
            }
        }
        if (inserted >= stack.getCount()) {
            itemEntity.discard();
        } else if (inserted > 0) {
            itemEntity.setItem(stack.copyWithCount(stack.getCount() - inserted));
        }
    }

    private void tryAbsorbXpOrb(ExperienceOrb orb) {
        int xp = orb.getValue();
        if (xp <= 0) {
            orb.discard();
            return;
        }
        int mb = XpUtils.xpToLiquid(xp);
        FluidStack toFill = new FluidStack(ModFluids.LIQUID_XP_SOURCE.get(), mb);
        int simulated;
        try (Transaction simulation = Transaction.openRoot()) {
            simulated = this.xpTank.insert(FluidResource.of(toFill), mb, simulation);
        }
        if (simulated == mb) {
            try (Transaction transaction = Transaction.openRoot()) {
                int inserted = this.xpTank.insert(FluidResource.of(toFill), mb, transaction);
                if (inserted != mb) {
                    return;
                }
                transaction.commit();
            }
            orb.discard();
        }
    }

    private void exportToNeighbors(Level level, BlockPos pos) {
        if (!this.itemOutputs.isEmpty()) {
            for (Direction dir : this.itemOutputs) {
                BlockPos targetPos = pos.relative(dir);
                if (!level.isLoaded(targetPos)) {
                    continue;
                }
                ResourceHandler<ItemResource> target = level.getCapability(Capabilities.Item.BLOCK, targetPos, dir.getOpposite());
                if (target != null) {
                    exportOneItemStack(target);
                }
            }
        }

        if (!this.fluidOutputs.isEmpty() && !this.xpTank.isEmpty()) {
            for (Direction dir : this.fluidOutputs) {
                BlockPos targetPos = pos.relative(dir);
                if (!level.isLoaded(targetPos)) {
                    continue;
                }
                ResourceHandler<FluidResource> target = level.getCapability(Capabilities.Fluid.BLOCK, targetPos, dir.getOpposite());
                if (target != null) {
                    moveFluidTo(target);
                    if (this.xpTank.isEmpty()) {
                        break;
                    }
                }
            }
        }
    }

    private void exportOneItemStack(ResourceHandler<ItemResource> target) {
        for (int slot = 0; slot < this.inventory.size(); slot++) {
            ItemResource resource = this.inventory.getResource(slot);
            int amount = this.inventory.getAmountAsInt(slot);
            if (resource.isEmpty() || amount <= 0) {
                continue;
            }
            int moved;
            try (Transaction transaction = Transaction.openRoot()) {
                moved = ResourceHandlerUtil.moveStacking(
                    this.inventory,
                    target,
                    candidate -> candidate.equals(resource),
                    amount,
                    transaction
                );
                if (moved > 0) {
                    transaction.commit();
                }
            }
            if (moved > 0) {
                return;
            }
        }
    }

    private void moveFluidTo(ResourceHandler<FluidResource> target) {
        for (int slot = 0; slot < this.xpTank.size(); slot++) {
            FluidResource resource = this.xpTank.getResource(slot);
            int amount = Math.min(1000, this.xpTank.getAmountAsInt(slot));
            if (resource.isEmpty() || amount <= 0) {
                continue;
            }
            try (Transaction transaction = Transaction.openRoot()) {
                int moved = ResourceHandlerUtil.move(
                    this.xpTank,
                    target,
                    candidate -> candidate.equals(resource),
                    amount,
                    transaction
                );
                if (moved > 0) {
                    transaction.commit();
                    return;
                }
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putChild(TAG_INVENTORY, this.inventory);
        output.putChild(TAG_XP_TANK, this.xpTank);
        output.putInt(TAG_ITEM_OUTPUTS, encodeDirectionMask(this.itemOutputs));
        output.putInt(TAG_FLUID_OUTPUTS, encodeDirectionMask(this.fluidOutputs));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.readChild(TAG_INVENTORY, this.inventory);
        input.readChild(TAG_XP_TANK, this.xpTank);
        decodeDirectionMask(input.getIntOr(TAG_ITEM_OUTPUTS, 0), this.itemOutputs);
        decodeDirectionMask(input.getIntOr(TAG_FLUID_OUTPUTS, 0), this.fluidOutputs);
    }

    public static int encodeDirectionMask(EnumSet<Direction> dirs) {
        int mask = 0;
        for (Direction dir : dirs) {
            mask |= (1 << dir.get3DDataValue());
        }
        return mask;
    }

    public static void decodeDirectionMask(int mask, EnumSet<Direction> target) {
        target.clear();
        for (Direction dir : Direction.values()) {
            if ((mask & (1 << dir.get3DDataValue())) != 0) {
                target.add(dir);
            }
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.openblocks.vacuum_hopper");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new VacuumHopperMenu(containerId, playerInventory, this);
    }
}
