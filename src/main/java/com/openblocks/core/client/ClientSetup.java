package com.openblocks.core.client;

import com.openblocks.OpenBlocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client-only initialization hooks. All {@code net.minecraft.client.*} references must stay inside client packages.
 */
@EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        OpenBlocks.LOGGER.debug("OpenBlocks Modern client setup complete.");
    }
}
