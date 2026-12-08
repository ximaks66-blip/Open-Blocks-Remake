package com.openblocks.client;

import com.openblocks.OpenBlocks;
import com.openblocks.client.feature.elevator.ElevatorClientHandler;
import com.openblocks.client.feature.tank.TankBlockEntityRenderer;
import com.openblocks.client.feature.vacuum.VacuumHopperScreen;
import com.openblocks.client.feature.xp.XpClientHandler;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

/**
 * Client-only entrypoint for OpenBlocks Modern (Fabric 1.21.1).
 */
public class OpenBlocksClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ElevatorClientHandler.init();
        XpClientHandler.init();
        BlockEntityRenderers.register(ModBlockEntities.TANK, TankBlockEntityRenderer::new);
        MenuScreens.register(ModMenus.VACUUM_HOPPER, VacuumHopperScreen::new);
        OpenBlocks.LOGGER.info("OpenBlocks Modern (Fabric) client initialized");
    }
}
