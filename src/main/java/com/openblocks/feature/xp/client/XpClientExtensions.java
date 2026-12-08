package com.openblocks.feature.xp.client;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModFluids;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * Client-only fluid texture and tint extensions for Liquid XP.
 */
@EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)
public final class XpClientExtensions {
    private static final ResourceLocation STILL_TEXTURE = OpenBlocks.id("block/xp_juice_still");
    private static final ResourceLocation FLOWING_TEXTURE = OpenBlocks.id("block/xp_juice_flowing");

    private XpClientExtensions() {}

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(
            new IClientFluidTypeExtensions() {
                @Override
                public ResourceLocation getStillTexture() {
                    return STILL_TEXTURE;
                }

                @Override
                public ResourceLocation getFlowingTexture() {
                    return FLOWING_TEXTURE;
                }

                @Override
                public int getTintColor() {
                    return 0xFFFFFFFF;
                }
            },
            ModFluids.LIQUID_XP_TYPE.get()
        );
    }
}
