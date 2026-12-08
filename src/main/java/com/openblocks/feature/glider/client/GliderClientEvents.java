package com.openblocks.feature.glider.client;

import com.openblocks.OpenBlocks;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client-only registration for {@link GliderLayerRenderer}.
 */
@EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)
public final class GliderClientEvents {
    private GliderClientEvents() {}

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GliderLayerRenderer.LAYER_LOCATION, GliderLayerRenderer::createLayerDefinition);
    }

    @SubscribeEvent
    public static void onAddPlayerLayers(EntityRenderersEvent.AddLayers event) {
        ModelPart gliderRoot = event.getEntityModels().bakeLayer(GliderLayerRenderer.LAYER_LOCATION);
        for (PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer playerRenderer) {
                playerRenderer.addLayer(new GliderLayerRenderer(playerRenderer, gliderRoot));
            }
        }
    }
}
