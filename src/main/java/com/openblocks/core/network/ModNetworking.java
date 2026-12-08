package com.openblocks.core.network;

import com.openblocks.feature.elevator.ElevatorTeleportPayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/**
 * Central payload registration and server-side packet handlers for OpenBlocks Modern (Fabric).
 */
public final class ModNetworking {
    private ModNetworking() {}

    public static void init() {
        PayloadTypeRegistry.playC2S().register(ElevatorTeleportPayload.TYPE, ElevatorTeleportPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ElevatorTeleportPayload.TYPE, ElevatorTeleportPayload::handleOnServer);
    }
}
