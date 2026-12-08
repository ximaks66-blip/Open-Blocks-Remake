package com.openblocks.feature.guide.client;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.feature.guide.GuideBlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/**
 * Client-only lifecycle hooks for Building Guide BER and VBO buffer cleanup.
 */
@EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)
public final class GuideClientEvents {
    private GuideClientEvents() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        GuideBlockEntity.setClientVboReleaseHook(GuideVboManager::release);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.GUIDE.get(), GuideBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            GuideVboManager.releaseAll();
        }
    }
}
