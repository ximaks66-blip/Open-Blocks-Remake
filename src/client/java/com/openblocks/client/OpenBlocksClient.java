package com.openblocks.client;

import com.openblocks.OpenBlocks;
import com.openblocks.client.feature.elevator.ElevatorClientHandler;
import net.fabricmc.api.ClientModInitializer;

/**
 * Client-only entrypoint for OpenBlocks Modern (Fabric 1.21.1).
 */
public class OpenBlocksClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ElevatorClientHandler.init();
        OpenBlocks.LOGGER.info("OpenBlocks Modern (Fabric) client initialized");
    }
}
