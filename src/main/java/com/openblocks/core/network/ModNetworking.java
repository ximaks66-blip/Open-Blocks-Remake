package com.openblocks.core.network;

import com.openblocks.feature.elevator.ElevatorTeleportPayload;
import com.openblocks.feature.glider.GliderSyncPayload;
import com.openblocks.feature.guide.GuideConfigPayload;
import com.openblocks.feature.paint.PaintMixerMixPayload;
import com.openblocks.feature.vacuum.VacuumHopperSidePayload;
import com.openblocks.feature.xp.AutoEnchantmentSelectPayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/**
 * Central payload registration and server-side packet handlers for OpenBlocks Modern (Fabric).
 */
public final class ModNetworking {
    private ModNetworking() {}

    public static void init() {
        PayloadTypeRegistry.serverboundPlay().register(ElevatorTeleportPayload.TYPE, ElevatorTeleportPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ElevatorTeleportPayload.TYPE, ElevatorTeleportPayload::handleOnServer);

        PayloadTypeRegistry.serverboundPlay().register(VacuumHopperSidePayload.TYPE, VacuumHopperSidePayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(VacuumHopperSidePayload.TYPE, VacuumHopperSidePayload::handleOnServer);

        PayloadTypeRegistry.clientboundPlay().register(GliderSyncPayload.TYPE, GliderSyncPayload.STREAM_CODEC);

        PayloadTypeRegistry.serverboundPlay().register(GuideConfigPayload.TYPE, GuideConfigPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(GuideConfigPayload.TYPE, GuideConfigPayload::handleOnServer);

        PayloadTypeRegistry.serverboundPlay().register(PaintMixerMixPayload.TYPE, PaintMixerMixPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PaintMixerMixPayload.TYPE, PaintMixerMixPayload::handleOnServer);

        PayloadTypeRegistry.serverboundPlay().register(AutoEnchantmentSelectPayload.TYPE, AutoEnchantmentSelectPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(AutoEnchantmentSelectPayload.TYPE, AutoEnchantmentSelectPayload::handleOnServer);
    }
}
