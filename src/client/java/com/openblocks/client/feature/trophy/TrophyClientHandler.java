package com.openblocks.client.feature.trophy;

import com.openblocks.core.registry.ModBlockEntities;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

/**
 * Client-only registration for {@link TrophyBlockEntityRenderer} and entity cache cleanup.
 */
public final class TrophyClientHandler {
    private TrophyClientHandler() {}

    public static void init() {
        BlockEntityRenderers.register(ModBlockEntities.TROPHY, TrophyBlockEntityRenderer::new);
        ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register((client, world) -> TrophyBlockEntityRenderer.clearCache());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> TrophyBlockEntityRenderer.clearCache());
    }
}
