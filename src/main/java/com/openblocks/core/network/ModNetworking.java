package com.openblocks.core.network;

import com.openblocks.OpenBlocks;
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
        OpenBlocks.LOGGER.debug("Registered OpenBlocks network registrar (protocol {}).", PROTOCOL_VERSION);
        // Feature payloads are registered here in Stages 1–4.
        assert registrar != null;
    }
}
