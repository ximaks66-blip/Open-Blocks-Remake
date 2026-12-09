package com.openblocks.core.util;

import net.minecraft.world.InteractionResult;

/** Interaction result helpers matching the side-aware success behavior of the previous API. */
public final class OpenBlocksInteractionResults {
    private OpenBlocksInteractionResults() {}

    public static InteractionResult sidedSuccess(boolean clientSide) {
        return clientSide ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
    }
}
