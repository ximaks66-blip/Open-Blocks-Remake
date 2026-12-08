package com.openblocks.core.network;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.elevator.ElevatorTeleportPayload;
import com.openblocks.feature.glider.GliderSyncPayload;
import com.openblocks.feature.vacuum.VacuumHopperSidePayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Central network payload registration entry point for OpenBlocks Modern.
 */
public final class ModNetworking {
    public static final String PROTOCOL_VERSION = "1";

    private ModNetworking() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToServer(
            ElevatorTeleportPayload.TYPE,
            ElevatorTeleportPayload.STREAM_CODEC,
            ElevatorTeleportPayload::handleOnServer
        );
        registrar.playToServer(
            VacuumHopperSidePayload.TYPE,
            VacuumHopperSidePayload.STREAM_CODEC,
            VacuumHopperSidePayload::handleOnServer
        );
        registrar.playToClient(
            GliderSyncPayload.TYPE,
            GliderSyncPayload.STREAM_CODEC,
            GliderSyncPayload::handleOnClient
        );
        OpenBlocks.LOGGER.debug("Registered OpenBlocks network registrar (protocol {}).", PROTOCOL_VERSION);
    }
}
