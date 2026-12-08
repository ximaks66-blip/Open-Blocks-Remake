package com.openblocks.feature.sleepingbag;

import com.openblocks.core.registry.ModAttachments;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Zero-Mixin Fabric {@link EntitySleepEvents} handlers preserving player bed spawn points
 * while sleeping in a {@link SleepingBagItem}.
 */
@SuppressWarnings("UnstableApiUsage")
public final class SleepingBagEvents {
    private SleepingBagEvents() {}

    public static void init() {
        EntitySleepEvents.ALLOW_BED.register((entity, sleepingPos, state, vanillaResult) ->
            isSleepingInBag(entity) ? InteractionResult.SUCCESS : InteractionResult.PASS
        );

        EntitySleepEvents.MODIFY_SLEEPING_DIRECTION.register((entity, sleepingPos, sleepingDirection) ->
            isSleepingInBag(entity) ? entity.getDirection() : sleepingDirection
        );

        EntitySleepEvents.ALLOW_SETTING_SPAWN.register((player, sleepingPos) -> !isSleepingInBag(player));

        EntitySleepEvents.SET_BED_OCCUPATION_STATE.register((entity, sleepingPos, bedState, occupied) ->
            isSleepingInBag(entity)
        );

        EntitySleepEvents.MODIFY_WAKE_UP_POSITION.register((entity, sleepingPos, bedState, wakeUpPos) ->
            isSleepingInBag(entity) ? Vec3.atBottomCenterOf(sleepingPos) : wakeUpPos
        );

        EntitySleepEvents.STOP_SLEEPING.register((entity, sleepingPos) -> {
            if (isSleepingInBag(entity)) {
                entity.setAttached(ModAttachments.SLEEPING_IN_BAG, Boolean.FALSE);
            }
        });
    }

    public static boolean isSleepingInBag(LivingEntity entity) {
        return Boolean.TRUE.equals(entity.getAttachedOrCreate(ModAttachments.SLEEPING_IN_BAG));
    }
}
