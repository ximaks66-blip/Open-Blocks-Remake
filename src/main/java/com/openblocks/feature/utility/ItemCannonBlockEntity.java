package com.openblocks.feature.utility;

import com.openblocks.core.registry.ModBlockEntities;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Block entity for {@link ItemCannonBlock} storing up to 9 item stacks and a linked target coordinate.
 */
public class ItemCannonBlockEntity extends BlockEntity {
    public static final int SLOT_COUNT = 9;
    private static final String TAG_TARGET_POS = "TargetPos";

    private final SimpleContainer inventory = new SimpleContainer(SLOT_COUNT) {
        @Override
        public void setChanged() {
            super.setChanged();
            ItemCannonBlockEntity.this.setChanged();
        }
    };

    private final InventoryStorage itemStorage = InventoryStorage.of(this.inventory, null);

    @Nullable
    private BlockPos targetPos;

    public ItemCannonBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ITEM_CANNON, pos, state);
    }

    public SimpleContainer getInventory() {
        return this.inventory;
    }

    public InventoryStorage getItemStorage(@Nullable Direction side) {
        return this.itemStorage;
    }

    @Nullable
    public BlockPos getTargetPos() {
        return this.targetPos;
    }

    public void setTargetPos(BlockPos targetPos) {
        this.targetPos = targetPos.immutable();
        setChanged();
    }

    public boolean fireOneItem() {
        if (this.level == null || this.level.isClientSide) {
            return false;
        }
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack extracted = this.inventory.removeItem(i, 1);
            if (!extracted.isEmpty()) {
                double sx = this.worldPosition.getX() + 0.5;
                double sy = this.worldPosition.getY() + 1.1;
                double sz = this.worldPosition.getZ() + 0.5;
                BlockPos target = this.targetPos != null ? this.targetPos : this.worldPosition.above(4).north(4);
                BallisticsMath.Vec3d vel = BallisticsMath.computeLaunchVelocity(
                    sx, sy, sz,
                    target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5
                );
                ItemEntity entity = new ItemEntity(this.level, sx, sy, sz, extracted);
                entity.setDeltaMovement(vel.x(), vel.y(), vel.z());
                entity.setDefaultPickUpDelay();
                this.level.addFreshEntity(entity);
                this.level.playSound(null, this.worldPosition, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 0.8F, 0.9F);
                setChanged();
                return true;
            }
        }
        return false;
    }

    public void dropContents(Level lvl, BlockPos pos) {
        Containers.dropContents(lvl, pos, this.inventory);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.inventory.getItems(), registries);
        if (this.targetPos != null) {
            tag.putLong(TAG_TARGET_POS, this.targetPos.asLong());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.inventory.clearContent();
        ContainerHelper.loadAllItems(tag, this.inventory.getItems(), registries);
        this.targetPos = tag.contains(TAG_TARGET_POS) ? BlockPos.of(tag.getLong(TAG_TARGET_POS)) : null;
    }
}
