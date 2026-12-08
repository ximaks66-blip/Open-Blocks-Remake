package com.openblocks.feature.guide;

import net.minecraft.core.BlockPos;

/**
 * Marker contract for a future menu opened specifically for one Building Guide.
 * A generic inventory menu must never authorize a GuideConfigPayload.
 */
public interface GuideConfigMenuAccess {
    BlockPos getGuideConfigPos();
}
