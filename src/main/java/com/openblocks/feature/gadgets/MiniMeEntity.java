package com.openblocks.feature.gadgets;

import java.util.UUID;
import java.util.Optional;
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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

/**
 * Miniature owner-following companion spawned by {@link GoldenEggItem}.
 */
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
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
    }

    public void setOwnerUuid(@Nullable UUID ownerUuid) {
        this.entityData.set(OWNER_UUID, ownerUuid == null ? "" : ownerUuid.toString());
    }

    public java.util.Optional<UUID> getOwnerUuid() {
        String encoded = this.entityData.get(OWNER_UUID);
        try {
            return encoded.isEmpty() ? java.util.Optional.empty() : java.util.Optional.of(UUID.fromString(encoded));
        } catch (IllegalArgumentException ignored) {
            return java.util.Optional.empty();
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
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        getOwnerUuid().ifPresent(uuid -> output.putString(TAG_OWNER, uuid.toString()));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        setOwnerUuid(input.getString(TAG_OWNER).flatMap(MiniMeEntity::parseUuid).orElse(null));
    }

    private static java.util.Optional<UUID> parseUuid(String value) {
        try {
            return java.util.Optional.of(UUID.fromString(value));
        } catch (IllegalArgumentException ignored) {
            return java.util.Optional.empty();
        }
    }
}
