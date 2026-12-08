package com.openblocks;

import com.mojang.logging.LogUtils;
import com.openblocks.compat.CompatBootstrap;
import com.openblocks.core.network.ModNetworking;
import com.openblocks.core.registry.ModAttachments;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModCapabilities;
import com.openblocks.core.registry.ModConditions;
import com.openblocks.core.registry.ModCreativeTabs;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModEntities;
import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.registry.ModMenus;
import com.openblocks.core.registry.ModSounds;
import com.openblocks.datagen.DataGenerators;
import com.openblocks.gametest.GameTestRegistration;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForgeMod;
import org.slf4j.Logger;

@Mod(OpenBlocks.MOD_ID)
public final class OpenBlocks {
    public static final String MOD_ID = "openblocks";
    public static final Logger LOGGER = LogUtils.getLogger();

    public OpenBlocks(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SYNCED, Config.COMMON_SPEC);
        NeoForgeMod.enableMilkFluid();
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModEntities.register(modEventBus);
        ModAttachments.register(modEventBus);
        ModDataComponents.register(modEventBus);
        ModFluids.register(modEventBus);
        ModMenus.register(modEventBus);
        ModSounds.register(modEventBus);
        ModConditions.register(modEventBus);
        ModCreativeTabs.register(modEventBus);

        modEventBus.addListener(ModCapabilities::register);
        modEventBus.addListener(ModNetworking::register);
        modEventBus.addListener(DataGenerators::gatherServerData);
        modEventBus.addListener(DataGenerators::gatherRegistryEntries);
        modEventBus.addListener(GameTestRegistration::register);
        modEventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(CompatBootstrap::init));

        LOGGER.info("OpenBlocks Modern foundation initialized.");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
