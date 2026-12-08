package com.openblocks.client;

import com.openblocks.OpenBlocks;
import com.openblocks.client.feature.devnull.DevNullScreen;
import com.openblocks.client.feature.elevator.ElevatorClientHandler;
import com.openblocks.client.feature.gadgets.GadgetsClientHandler;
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
import com.openblocks.client.feature.xp.AutoAnvilScreen;
import com.openblocks.client.feature.xp.AutoEnchantmentTableScreen;
import com.openblocks.client.feature.xp.XpBottlerScreen;
import com.openblocks.client.feature.xp.XpClientHandler;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModEntities;
import com.openblocks.core.registry.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;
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
        GadgetsClientHandler.init();

        BlockEntityRenderers.register(ModBlockEntities.TANK, TankBlockEntityRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.SKY_BLOCK, SkyBlockEntityRenderer::new);
        BlockRenderLayerMap.INSTANCE.putBlock(com.openblocks.core.registry.ModBlocks.ROPE_LADDER, RenderType.cutout());
        EntityModelLayerRegistry.registerModelLayer(LuggageModel.LAYER_LOCATION, LuggageModel::createLayerDefinition);
        EntityRendererRegistry.register(ModEntities.LUGGAGE, LuggageRenderer::new);

        MenuScreens.register(ModMenus.VACUUM_HOPPER, VacuumHopperScreen::new);
        MenuScreens.register(ModMenus.LUGGAGE, LuggageScreen::new);
        MenuScreens.register(ModMenus.DEV_NULL, DevNullScreen::new);
        MenuScreens.register(ModMenus.XP_BOTTLER, XpBottlerScreen::new);
        MenuScreens.register(ModMenus.AUTO_ANVIL, AutoAnvilScreen::new);
        MenuScreens.register(ModMenus.AUTO_ENCHANTMENT_TABLE, AutoEnchantmentTableScreen::new);

        OpenBlocks.LOGGER.info("OpenBlocks Modern (Fabric) client initialized");
    }
}
