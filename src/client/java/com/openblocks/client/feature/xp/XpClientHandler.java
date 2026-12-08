package com.openblocks.client.feature.xp;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModFluids;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.minecraft.client.renderer.RenderType;

/**
 * Client fluid rendering and cutout/translucent render layer bindings for Stage 2 blocks & Liquid XP.
 */
public final class XpClientHandler {
    private XpClientHandler() {}

    public static void init() {
        FluidRenderHandlerRegistry.INSTANCE.register(
            ModFluids.LIQUID_XP_STILL,
            ModFluids.LIQUID_XP_FLOWING,
            new SimpleFluidRenderHandler(
                OpenBlocks.id("block/xp_juice_still"),
                OpenBlocks.id("block/xp_juice_flowing"),
                0x8CFF33
            )
        );

        BlockRenderLayerMap.INSTANCE.putFluids(
            RenderType.translucent(),
            ModFluids.LIQUID_XP_STILL,
            ModFluids.LIQUID_XP_FLOWING
        );

        BlockRenderLayerMap.INSTANCE.putBlocks(
            RenderType.cutout(),
            ModBlocks.TANK,
            ModBlocks.XP_DRAIN
        );
    }
}
