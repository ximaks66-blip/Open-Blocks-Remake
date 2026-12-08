package com.openblocks.feature.trophy.client;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlockEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

public final class TrophyClientEvents {
    private TrophyClientEvents() {
    }

    @EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)
    public static final class ModBus {
        private ModBus() {
        }

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(ModBlockEntities.TROPHY.get(), TrophyBlockEntityRenderer::new);
        }
    }

    @EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)
    public static final class GameBus {
        private GameBus() {
        }

        @SubscribeEvent
        public static void onLevelUnload(LevelEvent.Unload event) {
            TrophyBlockEntityRenderer.clearCache();
        }
    }
}
