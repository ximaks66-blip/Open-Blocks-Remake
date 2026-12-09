package com.openblocks.client.feature.guide;

import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.feature.guide.GuideBlockEntity;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;

/**
 * Client-only registration for Building Guide rendering.
 */
public final class GuideClientHandler {
    private GuideClientHandler() {}

    public static void init() {
        BlockEntityRendererRegistry.register(ModBlockEntities.GUIDE, GuideBlockEntityRenderer::new);
    }
}
