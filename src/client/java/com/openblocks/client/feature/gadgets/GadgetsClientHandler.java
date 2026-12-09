package com.openblocks.client.feature.gadgets;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.compat.CompatBootstrap;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModEntities;
import com.openblocks.core.registry.ModItems;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.player.LocalPlayer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EquipmentSlot;

/**
 * Client-only registration for MiniMe, Projector, and Zero-Mixin Sonic Glasses sound visualization.
 */
public final class GadgetsClientHandler {
    private GadgetsClientHandler() {}

    public static void init() {
        EntityRendererRegistry.register(ModEntities.MINI_ME, MiniMeRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.PROJECTOR, ProjectorBlockEntityRenderer::new);

        ClientLifecycleEvents.CLIENT_STARTED.register(client ->
            client.getSoundManager().addListener((sound, soundSet, range) -> {
                if (!OpenBlocksConfig.isFeatureEnabled("sonic_glasses")) {
                    return;
                }
                LocalPlayer player = client.player;
                if (player == null || client.level == null || sound == null) {
                    return;
                }
                if (!player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.SONIC_GLASSES)
                    && !CompatBootstrap.hasTrinketEquipped(player, ModItems.SONIC_GLASSES)) {
                    return;
                }
                double sx = sound.getX();
                double sy = sound.getY();
                double sz = sound.getZ();
                if (player.distanceToSqr(sx, sy, sz) <= 576.0) {
                    client.level.addParticle(ParticleTypes.NOTE, sx, sy + 0.5, sz, 0.5, 0.0, 0.0);
                }
            })
        );
    }
}
