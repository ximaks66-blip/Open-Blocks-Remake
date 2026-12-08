package com.openblocks.feature.gadgets;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class MiniMeEntity extends PathfinderMob {
    private static final EntityDataAccessor<String> OWNER_UUID =
            SynchedEntityData.defineId(MiniMeEntity.class, EntityDataSerializers.STRING);
    private static final String TAG_OWNER = "Owner";

    public MiniMeEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.35);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER_UUID, "");
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(2, new RandomLookAroundGoal(this));
    }

    public void setOwnerUuid(@Nullable UUID ownerUuid) {
        entityData.set(OWNER_UUID, ownerUuid == null ? "" : ownerUuid.toString());
    }

    public Optional<UUID> getOwnerUuid() {
        String owner = entityData.get(OWNER_UUID);
        if (owner.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(owner));
        } catch (IllegalArgumentException ignored) {
            return Optional.empty();
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide()) {
            Optional<UUID> ownerId = getOwnerUuid();
            if (ownerId.isPresent()) {
                Player owner = level().getPlayerByUUID(ownerId.get());
                if (owner != null && owner.isAlive()) {
                    double distSq = distanceToSqr(owner);
                    if (distSq > 256.0) {
                        teleportTo(owner.getX(), owner.getY(), owner.getZ());
                    } else if (distSq > 9.0) {
                        getNavigation().moveTo(owner, 1.15);
                    }
                }
            }
        }
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        getOwnerUuid().ifPresent(uuid -> output.putString(TAG_OWNER, uuid.toString()));
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.getString(TAG_OWNER).ifPresent(value -> {
            try {
                setOwnerUuid(UUID.fromString(value));
            } catch (IllegalArgumentException ignored) {
                setOwnerUuid(null);
            }
        });
    }
}
