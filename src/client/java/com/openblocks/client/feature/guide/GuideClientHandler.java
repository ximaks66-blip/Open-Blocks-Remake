package com.openblocks.client.feature.guide;

import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.feature.guide.GuideBlockEntity;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

/**
 * Client-only lifecycle registration for Building Guide BER and strict VBO cleanup hooks.
 */
public final class GuideClientHandler {
    private GuideClientHandler() {}

    public static void init() {
        GuideBlockEntity.setClientVboReleaseHook(GuideVboManager::release);
        BlockEntityRenderers.register(ModBlockEntities.GUIDE, GuideBlockEntityRenderer::new);

        ClientChunkEvents.CHUNK_UNLOAD.register((world, chunk) -> GuideVboManager.releaseChunk(chunk.getPos()));
        ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register((client, world) -> GuideVboManager.releaseAll());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> GuideVboManager.releaseAll());
    }
}
