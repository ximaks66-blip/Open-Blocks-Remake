package com.openblocks.feature.vacuum;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.util.XpUtils;
import java.util.EnumSet;
import java.util.List;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Vacuum Hopper block entity holding 9 item slots, a Liquid XP {@link SingleFluidStorage} (droplets),
 * and independent per-side item/fluid auto-export modes.
 */
public class VacuumHopperBlockEntity extends BlockEntity implements ExtendedScreenHandlerFactory<BlockPos> {
    public static final int SLOT_COUNT = 9;
    public static final long XP_TANK_CAPACITY_DROPLETS = XpUtils.xpToDroplets(XpUtils.getXpForLevel(5)); // 55 XP = 89,100 droplets

    private static final String TAG_INVENTORY = "Inventory";
    private static final String TAG_XP_TANK = "XpTank";
    private static final String TAG_ITEM_OUTPUTS = "ItemOutputs";
    private static final String TAG_FLUID_OUTPUTS = "FluidOutputs";
    private static final double PICKUP_DISTANCE_SQR = 2.25;
    private static final double PULL_STRENGTH = 0.08;

    public enum OutputMode {
        NONE,
        OUTPUT
    }

    private final SimpleContainer inventory = new SimpleContainer(SLOT_COUNT) {
        @Override
        public void setChanged() {
            super.setChanged();
            VacuumHopperBlockEntity.this.setChanged();
        }
    };
    private final InventoryStorage itemStorage = InventoryStorage.of(this.inventory, null);

    private final SingleFluidStorage xpTank = SingleFluidStorage.withFixedCapacity(
        XP_TANK_CAPACITY_DROPLETS,
        this::setChanged
    );

    private final EnumSet<Direction> itemOutputs = EnumSet.noneOf(Direction.class);
    private final EnumSet<Direction> fluidOutputs = EnumSet.noneOf(Direction.class);

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> (int) XpUtils.dropletsToMb(xpTank.getAmount());
                case 1 -> (int) XpUtils.dropletsToMb(xpTank.getCapacity());
                case 2 -> encodeDirectionMask(itemOutputs);
                case 3 -> encodeDirectionMask(fluidOutputs);
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            // Synced server -> client only; mutations go via VacuumHopperSidePayload
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public VacuumHopperBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VACUUM_HOPPER, pos, state);
    }

    public SimpleContainer getInventory() {
        return this.inventory;
    }

    public InventoryStorage getItemStorage() {
        return this.itemStorage;
    }

    public SingleFluidStorage getFluidStorage() {
        return this.xpTank;
    }

    public ContainerData getDataAccess() {
        return this.dataAccess;
    }

    public OutputMode getItemOutputMode(Direction side) {
        return this.itemOutputs.contains(side) ? OutputMode.OUTPUT : OutputMode.NONE;
    }

    public OutputMode getFluidOutputMode(Direction side) {
        return this.fluidOutputs.contains(side) ? OutputMode.OUTPUT : OutputMode.NONE;
    }

    public void setItemOutput(Direction side, boolean enabled) {
        if (enabled) {
            this.itemOutputs.add(side);
        } else {
            this.itemOutputs.remove(side);
        }
        setChanged();
    }

    public void setFluidOutput(Direction side, boolean enabled) {
        if (enabled) {
            this.fluidOutputs.add(side);
        } else {
            this.fluidOutputs.remove(side);
        }
        setChanged();
    }

    public void toggleSide(Direction side, boolean isFluid) {
        if (isFluid) {
            setFluidOutput(side, getFluidOutputMode(side) == OutputMode.NONE);
        } else {
            setItemOutput(side, getItemOutputMode(side) == OutputMode.NONE);
        }
    }

    public void dropContents(Level level, BlockPos pos) {
        Containers.dropContents(level, pos, this.inventory);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, VacuumHopperBlockEntity hopper) {
        if (!OpenBlocksConfig.isFeatureEnabled("vacuum_hopper")) {
            return;
        }

        int scanInterval = Math.max(1, OpenBlocksConfig.getData().vacuumHopperScanInterval);
        if (level.getGameTime() % scanInterval == 0) {
            hopper.collectEntities(level, pos);
        }
        hopper.exportToNeighbors(level, pos);
    }

    private void collectEntities(Level level, BlockPos pos) {
        double radius = OpenBlocksConfig.getData().vacuumHopperRadius;
        Vec3 center = Vec3.atCenterOf(pos);
        AABB box = new AABB(
            center.x - radius, center.y - radius, center.z - radius,
            center.x + radius, center.y + radius, center.z + radius
        );

        List<Entity> targets = level.getEntitiesOfClass(
            Entity.class,
            box,
            e -> e.isAlive() && (e instanceof ItemEntity || e instanceof ExperienceOrb)
        );
        if (targets.isEmpty()) {
            return;
        }

        for (Entity entity : targets) {
            double distSqr = entity.distanceToSqr(center);
            if (distSqr <= PICKUP_DISTANCE_SQR) {
                if (entity instanceof ItemEntity itemEntity) {
                    tryAbsorbItem(itemEntity);
                } else if (entity instanceof ExperienceOrb orb) {
                    tryAbsorbXpOrb(orb);
                }
            } else {
                Vec3 dir = center.subtract(entity.position()).normalize();
                entity.setDeltaMovement(entity.getDeltaMovement().scale(0.85).add(dir.scale(PULL_STRENGTH)));
                entity.hurtMarked = true;
            }
        }
    }

    private void tryAbsorbItem(ItemEntity itemEntity) {
        ItemStack stack = itemEntity.getItem();
        if (stack.isEmpty()) {
            return;
        }
        try (Transaction tx = Transaction.openOuter()) {
            long inserted = this.itemStorage.insert(ItemVariant.of(stack), stack.getCount(), tx);
            if (inserted > 0L) {
                tx.commit();
                int remaining = stack.getCount() - (int) inserted;
                if (remaining <= 0) {
                    itemEntity.discard();
                } else {
                    itemEntity.setItem(stack.copyWithCount(remaining));
                }
            }
        }
    }

    private void tryAbsorbXpOrb(ExperienceOrb orb) {
        int xp = orb.getValue();
        if (xp <= 0) {
            orb.discard();
            return;
        }
        long droplets = XpUtils.xpToDroplets(xp);
        FluidVariant xpVariant = FluidVariant.of(ModFluids.LIQUID_XP_STILL);
        try (Transaction tx = Transaction.openOuter()) {
            long inserted = this.xpTank.insert(xpVariant, droplets, tx);
            if (inserted == droplets) {
                tx.commit();
                orb.discard();
            }
        }
    }

    private void exportToNeighbors(Level level, BlockPos pos) {
        if (!this.itemOutputs.isEmpty()) {
            for (Direction dir : this.itemOutputs) {
                BlockPos targetPos = pos.relative(dir);
                if (!level.isLoaded(targetPos)) {
                    continue;
                }
                Storage<ItemVariant> target = ItemStorage.SIDED.find(level, targetPos, dir.getOpposite());
                if (target != null && target.supportsInsertion()) {
                    StorageUtil.move(this.itemStorage, target, variant -> true, 64L, null);
                }
            }
        }

        if (!this.fluidOutputs.isEmpty() && !this.xpTank.isResourceBlank() && this.xpTank.getAmount() > 0L) {
            for (Direction dir : this.fluidOutputs) {
                BlockPos targetPos = pos.relative(dir);
                if (!level.isLoaded(targetPos)) {
                    continue;
                }
                Storage<FluidVariant> target = FluidStorage.SIDED.find(level, targetPos, dir.getOpposite());
                if (target != null && target.supportsInsertion()) {
                    StorageUtil.move(this.xpTank, target, variant -> true, FluidConstants.BUCKET, null);
                    if (this.xpTank.isResourceBlank() || this.xpTank.getAmount() <= 0L) {
                        break;
                    }
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        CompoundTag invTag = new CompoundTag();
        ContainerHelper.saveAllItems(invTag, this.inventory.getItems(), registries);
        tag.put(TAG_INVENTORY, invTag);

        CompoundTag tankTag = new CompoundTag();
        this.xpTank.writeNbt(tankTag, registries);
        tag.put(TAG_XP_TANK, tankTag);

        tag.putInt(TAG_ITEM_OUTPUTS, encodeDirectionMask(this.itemOutputs));
        tag.putInt(TAG_FLUID_OUTPUTS, encodeDirectionMask(this.fluidOutputs));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TAG_INVENTORY)) {
            ContainerHelper.loadAllItems(tag.getCompound(TAG_INVENTORY), this.inventory.getItems(), registries);
        }
        if (tag.contains(TAG_XP_TANK)) {
            this.xpTank.readNbt(tag.getCompound(TAG_XP_TANK), registries);
        }
        decodeDirectionMask(tag.getInt(TAG_ITEM_OUTPUTS), this.itemOutputs);
        decodeDirectionMask(tag.getInt(TAG_FLUID_OUTPUTS), this.fluidOutputs);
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
    public BlockPos getScreenOpeningData(ServerPlayer player) {
        return this.worldPosition;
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
