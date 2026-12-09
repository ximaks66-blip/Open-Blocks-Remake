package com.openblocks.feature.beartrap;

import net.minecraft.world.level.storage.ValueInput;

import net.minecraft.world.level.storage.ValueOutput;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlockEntities;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Tracks and holds a single trapped living entity until released by right-click, redstone, or block removal.
 */
public class BearTrapBlockEntity extends BlockEntity {
    private static final String TAG_TRAPPED_ENTITY = "TrappedEntity";
    private static final double MAX_HOLD_DISTANCE_SQR = 4.0;

    @Nullable
    private UUID trappedEntityUuid;

    public BearTrapBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BEAR_TRAP, pos, state);
    }

    public boolean hasTrappedEntity() {
        return this.trappedEntityUuid != null;
    }

    public void trapEntity(LivingEntity entity) {
        if (this.level == null || this.level.isClientSide()) {
            return;
        }
        BlockState state = getBlockState();
        if (!state.getValue(BearTrapBlock.OPEN)) {
            return;
        }

        this.trappedEntityUuid = entity.getUUID();
        setChanged();
        this.level.setBlock(this.worldPosition, state.setValue(BearTrapBlock.OPEN, Boolean.FALSE), Block.UPDATE_ALL);
        this.level.updateNeighbourForOutputSignal(this.worldPosition, state.getBlock());

        float damage = (float) OpenBlocksConfig.getData().bearTrapDamage;
        if (damage > 0.0F) {
            entity.hurt(this.level.damageSources().generic(), damage);
        }
        this.level.playSound(null, this.worldPosition, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8F, 0.8F);
    }

    public void openTrap() {
        if (this.level == null || this.level.isClientSide()) {
            return;
        }
        releaseTrappedEntity();
        BlockState state = getBlockState();
        if (!state.getValue(BearTrapBlock.OPEN)) {
            this.level.setBlock(this.worldPosition, state.setValue(BearTrapBlock.OPEN, Boolean.TRUE), Block.UPDATE_ALL);
            this.level.updateNeighbourForOutputSignal(this.worldPosition, state.getBlock());
            this.level.playSound(null, this.worldPosition, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.8F, 1.0F);
        }
    }

    public void releaseTrappedEntity() {
        if (this.trappedEntityUuid != null) {
            this.trappedEntityUuid = null;
            setChanged();
            if (this.level != null && !this.level.isClientSide()) {
                this.level.updateNeighbourForOutputSignal(this.worldPosition, getBlockState().getBlock());
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BearTrapBlockEntity blockEntity) {
        if (state.getValue(BearTrapBlock.OPEN) || blockEntity.trappedEntityUuid == null) {
            return;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        Entity entity = serverLevel.getEntity(blockEntity.trappedEntityUuid);
        double centerX = pos.getX() + 0.5;
        double centerY = pos.getY();
        double centerZ = pos.getZ() + 0.5;

        if (entity == null
            || !entity.isAlive()
            || entity.isRemoved()
            || entity.distanceToSqr(centerX, centerY, centerZ) > MAX_HOLD_DISTANCE_SQR) {
            blockEntity.releaseTrappedEntity();
            return;
        }

        double pullX = Math.clamp(centerX - entity.getX(), -0.25, 0.25) * 0.5;
        double pullZ = Math.clamp(centerZ - entity.getZ(), -0.25, 0.25) * 0.5;
        Vec3 currentMotion = entity.getDeltaMovement();
        entity.setDeltaMovement(pullX, Math.min(0.0, currentMotion.y), pullZ);
        entity.syncVelocity = true;

        if (entity instanceof Mob mob) {
            mob.getNavigation().stop();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (this.trappedEntityUuid != null) {
            output.putString(TAG_TRAPPED_ENTITY, this.trappedEntityUuid.toString());
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.trappedEntityUuid = input.getString(TAG_TRAPPED_ENTITY).flatMap(BearTrapBlockEntity::parseUuid).orElse(null);
    }

    private static java.util.Optional<UUID> parseUuid(String value) {
        try {
            return java.util.Optional.of(UUID.fromString(value));
        } catch (IllegalArgumentException ignored) {
            return java.util.Optional.empty();
        }
    }
}
