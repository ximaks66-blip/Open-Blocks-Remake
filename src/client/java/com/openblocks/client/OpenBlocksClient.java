package com.openblocks.client;

import com.openblocks.OpenBlocks;
import com.openblocks.client.feature.devnull.DevNullScreen;
import com.openblocks.client.feature.elevator.ElevatorClientHandler;
import com.openblocks.client.feature.glider.GliderClientHandler;
import com.openblocks.client.feature.guide.GuideClientHandler;
import com.openblocks.client.feature.luggage.LuggageModel;
import com.openblocks.client.feature.luggage.LuggageRenderer;
import com.openblocks.client.feature.luggage.LuggageScreen;
import com.openblocks.client.feature.paint.PaintClientHandler;
import com.openblocks.client.feature.skyblock.SkyBlockEntityRenderer;
import com.openblocks.client.feature.tank.TankBlockEntityRenderer;
import com.openblocks.client.feature.trophy.TrophyClientHandler;
import com.openblocks.client.feature.vacuum.VacuumHopperScreen;
import com.openblocks.client.feature.xp.XpClientHandler;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModEntities;
import com.openblocks.core.registry.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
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
        GliderClientHandler.init();
        GuideClientHandler.init();
        PaintClientHandler.init();
        TrophyClientHandler.init();

        BlockEntityRenderers.register(ModBlockEntities.TANK, TankBlockEntityRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.SKY_BLOCK, SkyBlockEntityRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(LuggageModel.LAYER_LOCATION, LuggageModel::createLayerDefinition);
        EntityRendererRegistry.register(ModEntities.LUGGAGE, LuggageRenderer::new);

        MenuScreens.register(ModMenus.VACUUM_HOPPER, VacuumHopperScreen::new);
        MenuScreens.register(ModMenus.LUGGAGE, LuggageScreen::new);
        MenuScreens.register(ModMenus.DEV_NULL, DevNullScreen::new);

        OpenBlocks.LOGGER.info("OpenBlocks Modern (Fabric) client initialized");
    }
}
