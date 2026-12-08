package com.openblocks.feature.elevator;

import com.openblocks.Config;
import com.openblocks.OpenBlocks;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client-to-server intent packet indicating the player jumped ({@code up = true})
 * or sneaked ({@code up = false}) while standing on an Elevator block.
 */
public record ElevatorTeleportPayload(boolean up) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ElevatorTeleportPayload> TYPE =
        new CustomPacketPayload.Type<>(OpenBlocks.id("elevator_teleport"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ElevatorTeleportPayload> STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.BOOL, ElevatorTeleportPayload::up,
            ElevatorTeleportPayload::new
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(ElevatorTeleportPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!Config.isFeatureEnabled("elevator")) {
                return;
            }
            if (context.player() instanceof ServerPlayer serverPlayer) {
                ElevatorHandler.tryTeleport(
                    serverPlayer.serverLevel(),
                    serverPlayer,
                    payload.up() ? Direction.UP : Direction.DOWN
                );
            }
        });
    }
}
