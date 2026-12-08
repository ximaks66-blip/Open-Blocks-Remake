package com.openblocks.feature.glider;

import com.openblocks.Config;
import com.openblocks.OpenBlocks;
import com.openblocks.compat.CompatBootstrap;
import com.openblocks.core.registry.ModAttachments;
import com.openblocks.core.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Handles Hang Glider state transitions, tracking sync, and deterministic client/server gliding physics.
 */
@EventBusSubscriber(modid = OpenBlocks.MOD_ID)
public final class GliderHandler {
    private GliderHandler() {}

    public static boolean isDeployed(Player player) {
        return Boolean.TRUE.equals(player.getData(ModAttachments.GLIDER_DEPLOYED));
    }

    public static void setDeployed(Player player, boolean deployed) {
        boolean current = isDeployed(player);
        if (current == deployed) {
            return;
        }
        player.setData(ModAttachments.GLIDER_DEPLOYED, deployed);
        if (!player.level().isClientSide()
            && player instanceof ServerPlayer serverPlayer
            && serverPlayer.connection != null
            && serverPlayer.connection.hasChannel(GliderSyncPayload.TYPE)) {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                player,
                new GliderSyncPayload(player.getId(), deployed)
            );
        }
    }

    public static void toggleGlider(Player player) {
        setDeployed(player, !isDeployed(player));
    }

    public static boolean isHoldingGlider(Player player) {
        return player.getMainHandItem().getItem() instanceof HangGliderItem
            || player.getOffhandItem().getItem() instanceof HangGliderItem
            || CompatBootstrap.hasCuriosEquipped(player, ModItems.HANG_GLIDER.get());
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof Player target
            && event.getEntity() instanceof ServerPlayer observer
            && observer.connection != null
            && observer.connection.hasChannel(GliderSyncPayload.TYPE)) {
            PacketDistributor.sendToPlayer(
                observer,
                new GliderSyncPayload(target.getId(), isDeployed(target))
            );
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!isDeployed(player)) {
            return;
        }

        if (!Config.isFeatureEnabled("hang_glider")
            || !isHoldingGlider(player)
            || player.onGround()
            || player.isInWater()
            || player.isPassenger()
            || player.isFallFlying()
            || player.getAbilities().flying) {
            if (!player.level().isClientSide()) {
                setDeployed(player, false);
            }
            return;
        }

        applyGlidePhysics(player);
    }

    public static void applyGlidePhysics(Player player) {
        Vec3 motion = player.getDeltaMovement();
        boolean diving = player.isShiftKeyDown();
        double targetVy = diving
            ? Config.GLIDER_SNEAK_VERTICAL_SPEED.get()
            : Config.GLIDER_VERTICAL_SPEED.get();
        double horizontalSpeed = Config.GLIDER_HORIZONTAL_SPEED.get() * (diving ? 1.4 : 1.0);

        double newY = Math.max(motion.y, targetVy);
        double yawRad = Math.toRadians(player.getYRot());
        double newX = -Math.sin(yawRad) * horizontalSpeed;
        double newZ = Math.cos(yawRad) * horizontalSpeed;

        player.setDeltaMovement(newX, newY, newZ);
        player.fallDistance = 0.0F;
    }
}
