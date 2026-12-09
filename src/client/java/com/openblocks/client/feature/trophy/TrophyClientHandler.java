package com.openblocks.client.feature.trophy;

import com.openblocks.core.registry.ModBlockEntities;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;

/**
 * Client-only registration for {@link TrophyBlockEntityRenderer} and entity cache cleanup.
 */
public final class TrophyClientHandler {
    private TrophyClientHandler() {}

    public static void init() {
        BlockEntityRendererRegistry.register(ModBlockEntities.TROPHY, TrophyBlockEntityRenderer::new);
        ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, world) -> TrophyBlockEntityRenderer.clearCache());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> TrophyBlockEntityRenderer.clearCache());
    }
}
