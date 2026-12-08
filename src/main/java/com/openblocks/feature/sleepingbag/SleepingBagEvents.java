package com.openblocks.feature.sleepingbag;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModAttachments;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent;
import net.neoforged.neoforge.event.entity.player.PlayerSetSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;

/**
 * Native NeoForge event hooks keeping players asleep in a Sleeping Bag without overwriting their spawn point.
 */
@EventBusSubscriber(modid = OpenBlocks.MOD_ID)
public final class SleepingBagEvents {
    private SleepingBagEvents() {}

    @SubscribeEvent
    public static void onPlayerSetSpawn(PlayerSetSpawnEvent event) {
        if (Boolean.TRUE.equals(event.getEntity().getData(ModAttachments.SLEEPING_IN_BAG))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onCanContinueSleeping(CanContinueSleepingEvent event) {
        if (event.getEntity() instanceof Player player
            && Boolean.TRUE.equals(player.getData(ModAttachments.SLEEPING_IN_BAG))) {
            boolean canSleep = player.level().environmentAttributes()
                .getValue(EnvironmentAttributes.BED_RULE, player.blockPosition())
                .canSleep(player.level());
            event.setContinueSleeping(canSleep);
        }
    }

    @SubscribeEvent
    public static void onPlayerWakeUp(PlayerWakeUpEvent event) {
        if (Boolean.TRUE.equals(event.getEntity().getData(ModAttachments.SLEEPING_IN_BAG))) {
            event.getEntity().setData(ModAttachments.SLEEPING_IN_BAG, Boolean.FALSE);
        }
    }
}
