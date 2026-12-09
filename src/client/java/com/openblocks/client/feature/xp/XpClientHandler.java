package com.openblocks.client.feature.xp;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModFluids;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;

/** Registers Liquid XP's 26.1 sprite model and tint with Fabric's fluid renderer. */
public final class XpClientHandler {
    private XpClientHandler() {}

    public static void init() {
        Material still = new Material(OpenBlocks.id("block/xp_juice_still"), true);
        Material flowing = new Material(OpenBlocks.id("block/xp_juice_flowing"), true);
        FluidModel.Unbaked model = new FluidModel.Unbaked(still, flowing, null, BlockTintSources.constant(0xFF88FF33));
        FluidRenderingRegistry.register(ModFluids.LIQUID_XP_STILL, ModFluids.LIQUID_XP_FLOWING, model);
    }
}
