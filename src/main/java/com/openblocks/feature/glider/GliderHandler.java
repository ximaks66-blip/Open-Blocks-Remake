package com.openblocks.feature.glider;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModAttachments;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Handles Hang Glider state transitions, tracking sync, and deterministic client/server gliding physics.
 */
@SuppressWarnings("UnstableApiUsage")
public final class GliderHandler {
    private GliderHandler() {}

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                tickPlayer(player);
            }
        });

        EntityTrackingEvents.START_TRACKING.register((trackedEntity, player) -> {
            if (trackedEntity instanceof Player target && ServerPlayNetworking.canSend(player, GliderSyncPayload.TYPE)) {
                ServerPlayNetworking.send(player, new GliderSyncPayload(target.getId(), isDeployed(target)));
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
            handler.player.setAttached(ModAttachments.GLIDER_DEPLOYED, Boolean.FALSE)
        );
    }

    public static boolean isDeployed(Player player) {
        return Boolean.TRUE.equals(player.getAttachedOrCreate(ModAttachments.GLIDER_DEPLOYED));
    }

    public static void setDeployed(Player player, boolean deployed) {
        boolean current = isDeployed(player);
        if (current == deployed) {
            return;
        }
        player.setAttached(ModAttachments.GLIDER_DEPLOYED, deployed);
        if (!player.level().isClientSide() && player instanceof ServerPlayer serverPlayer) {
            GliderSyncPayload payload = new GliderSyncPayload(player.getId(), deployed);
            for (ServerPlayer tracker : PlayerLookup.tracking(serverPlayer)) {
                if (ServerPlayNetworking.canSend(tracker, GliderSyncPayload.TYPE)) {
                    ServerPlayNetworking.send(tracker, payload);
                }
            }
            if (serverPlayer.connection != null && ServerPlayNetworking.canSend(serverPlayer, GliderSyncPayload.TYPE)) {
                ServerPlayNetworking.send(serverPlayer, payload);
            }
        }
    }

    public static void toggleGlider(Player player) {
        setDeployed(player, !isDeployed(player));
    }

    public static boolean isHoldingGlider(Player player) {
        return player.getMainHandItem().getItem() instanceof HangGliderItem
            || player.getOffhandItem().getItem() instanceof HangGliderItem;
    }

    public static void tickPlayer(Player player) {
        if (!isDeployed(player)) {
            return;
        }

        if (!OpenBlocksConfig.isFeatureEnabled("hang_glider")
            || !isHoldingGlider(player)
            || player.onGround()
            || player.isInWater()
            || player.isInLava()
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
        OpenBlocksConfig.ConfigData cfg = OpenBlocksConfig.getData();
        Vec3 motion = player.getDeltaMovement();
        boolean diving = player.isShiftKeyDown();
        double targetVy = diving ? cfg.gliderSneakVerticalSpeed : cfg.gliderVerticalSpeed;
        double horizontalSpeed = cfg.gliderHorizontalSpeed * (diving ? 1.4 : 1.0);

        double newY = Math.max(motion.y, targetVy);
        double yawRad = Math.toRadians(player.getYRot());
        double newX = -Math.sin(yawRad) * horizontalSpeed;
        double newZ = Math.cos(yawRad) * horizontalSpeed;

        player.setDeltaMovement(newX, newY, newZ);
        player.fallDistance = 0.0F;
    }
}
