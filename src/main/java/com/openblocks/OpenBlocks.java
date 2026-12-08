package com.openblocks;

import com.openblocks.compat.CompatBootstrap;
import com.openblocks.core.condition.FeatureEnabledResourceCondition;
import com.openblocks.core.network.ModNetworking;
import com.openblocks.core.registry.ModAttachments;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModCreativeTabs;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModEntities;
import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.registry.ModMenus;
import com.openblocks.core.registry.ModSounds;
import com.openblocks.feature.elevator.ElevatorHandler;
import com.openblocks.feature.glider.GliderHandler;
import com.openblocks.feature.grave.GraveCommands;
import com.openblocks.feature.sleepingbag.SleepingBagEvents;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main common/server entrypoint for OpenBlocks Modern (Fabric 1.21.1).
 */
public class OpenBlocks implements ModInitializer {
    public static final String MOD_ID = "openblocks";
    public static final Logger LOGGER = LoggerFactory.getLogger(OpenBlocks.class);

    @Override
    public void onInitialize() {
        OpenBlocksConfig.load();
        FeatureEnabledResourceCondition.register();

        ModDataComponents.init();
        ModAttachments.init();
        ModFluids.init();
        ModBlocks.init();
        ModItems.init();
        ModBlockEntities.init();
        ModEntities.init();
        ModMenus.init();
        ModSounds.init();
        ModCreativeTabs.init();
        ModNetworking.init();

        ElevatorHandler.init();
        GliderHandler.init();
        SleepingBagEvents.init();
        GraveCommands.init();
        CompatBootstrap.init();

        LOGGER.info("OpenBlocks Modern (Fabric) Stage 5 initialized");
    }

    /**
     * Builds a namespaced {@link ResourceLocation} under {@value #MOD_ID}.
     */
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
