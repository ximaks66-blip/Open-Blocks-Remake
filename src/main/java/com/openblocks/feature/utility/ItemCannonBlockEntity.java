package com.openblocks.feature.utility;

import com.openblocks.core.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class ItemCannonBlockEntity extends BlockEntity {
    public static final int SLOT_COUNT = 9;
    private static final String TAG_INVENTORY = "Inventory";
    private static final String TAG_TARGET_POS = "TargetPos";

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    @Nullable
    private BlockPos targetPos;

    public ItemCannonBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ITEM_CANNON.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    @Nullable
    public BlockPos getTargetPos() {
        return targetPos;
    }

    public void setTargetPos(BlockPos targetPos) {
        this.targetPos = targetPos.immutable();
        setChanged();
    }

    public boolean fireOneItem() {
        if (level == null || level.isClientSide) {
            return false;
        }
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack extracted = inventory.extractItem(i, 1, false);
            if (!extracted.isEmpty()) {
                double sx = worldPosition.getX() + 0.5;
                double sy = worldPosition.getY() + 1.1;
                double sz = worldPosition.getZ() + 0.5;
                BlockPos target = this.targetPos != null ? this.targetPos : worldPosition.above(4).north(4);
                BallisticsMath.Vec3d vel = BallisticsMath.computeLaunchVelocity(
                        sx, sy, sz,
                        target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5
                );
                ItemEntity entity = new ItemEntity(level, sx, sy, sz, extracted);
                entity.setDeltaMovement(vel.x(), vel.y(), vel.z());
                entity.setDefaultPickUpDelay();
                level.addFreshEntity(entity);
                level.playSound(null, worldPosition, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 0.8F, 0.9F);
                setChanged();
                return true;
            }
        }
        return false;
    }

    public void dropContents(Level lvl, BlockPos pos) {
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(lvl, pos.getX(), pos.getY(), pos.getZ(), stack);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(TAG_INVENTORY, inventory.serializeNBT(registries));
        if (targetPos != null) {
            tag.putLong(TAG_TARGET_POS, targetPos.asLong());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TAG_INVENTORY)) {
            inventory.deserializeNBT(registries, tag.getCompound(TAG_INVENTORY));
        }
        targetPos = tag.contains(TAG_TARGET_POS) ? BlockPos.of(tag.getLong(TAG_TARGET_POS)) : null;
    }
}
