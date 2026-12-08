package com.openblocks.feature.gadgets.client;

import com.openblocks.Config;
import com.openblocks.OpenBlocks;
import com.openblocks.compat.CompatBootstrap;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModEntities;
import com.openblocks.core.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

public final class GadgetsClientEvents {
    private GadgetsClientEvents() {}

    @EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)
    public static final class ModBus {
        private ModBus() {}

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModEntities.MINI_ME.get(), MiniMeRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntities.PROJECTOR.get(), ProjectorBlockEntityRenderer::new);
        }
    }

    @EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)
    public static final class GameBus {
        private GameBus() {}

        @SubscribeEvent
        public static void onPlaySound(PlaySoundEvent event) {
            if (!Config.isFeatureEnabled("sonic_glasses")) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            if (player == null || mc.level == null || event.getSound() == null) {
                return;
            }
            if (!player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.SONIC_GLASSES.get())
                    && !CompatBootstrap.hasCuriosEquipped(player, ModItems.SONIC_GLASSES.get())) {
                return;
            }
            double sx = event.getSound().getX();
            double sy = event.getSound().getY();
            double sz = event.getSound().getZ();
            if (player.distanceToSqr(sx, sy, sz) <= 576.0) {
                mc.level.addParticle(ParticleTypes.NOTE, sx, sy + 0.5, sz, 0.5, 0.0, 0.0);
            }
        }
    }
}
