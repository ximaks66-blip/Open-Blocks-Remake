package com.openblocks.feature.skyblock.client;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlockEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)
public final class SkyClientEvents {
    private SkyClientEvents() {
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.SKY_BLOCK.get(), SkyBlockEntityRenderer::new);
    }
}
