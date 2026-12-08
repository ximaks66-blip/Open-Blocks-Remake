package com.openblocks.client.feature.glider;

import com.openblocks.core.registry.ModAttachments;
import com.openblocks.feature.glider.GliderHandler;
import com.openblocks.feature.glider.GliderSyncPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.Entity;

/**
 * Client-only Hang Glider packet sync, physics tick, and player feature renderer registration.
 */
@SuppressWarnings("UnstableApiUsage")
public final class GliderClientHandler {
    private GliderClientHandler() {}

    public static void init() {
        EntityModelLayerRegistry.registerModelLayer(
            GliderFeatureRenderer.LAYER_LOCATION,
            GliderFeatureRenderer::createLayerDefinition
        );

        ClientPlayNetworking.registerGlobalReceiver(GliderSyncPayload.TYPE, (payload, context) ->
            context.client().execute(() -> {
                if (context.client().level == null) {
                    return;
                }
                Entity entity = context.client().level.getEntity(payload.entityId());
                if (entity != null) {
                    entity.setAttached(ModAttachments.GLIDER_DEPLOYED, payload.deployed());
                }
            })
        );

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player != null && !mc.isPaused()) {
                GliderHandler.tickPlayer(mc.player);
            }
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
            (entityType, entityRenderer, registrationHelper, context) -> {
                if (entityRenderer instanceof PlayerRenderer playerRenderer) {
                    registrationHelper.register(
                        new GliderFeatureRenderer(
                            playerRenderer,
                            context.bakeLayer(GliderFeatureRenderer.LAYER_LOCATION)
                        )
                    );
                }
            }
        );
    }
}
