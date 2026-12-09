package com.openblocks.feature.elevator;

import com.openblocks.OpenBlocks;
import com.openblocks.OpenBlocksConfig;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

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

    public static void handleOnServer(ElevatorTeleportPayload payload, ServerPlayNetworking.Context context) {
        context.server().execute(() ->
            processTeleportRequest((ServerLevel) context.player().level(), context.player(), payload)
        );
    }

    public static boolean processTeleportRequest(ServerLevel level, Player player, ElevatorTeleportPayload payload) {
        if (!OpenBlocksConfig.isFeatureEnabled("elevator")) {
            return false;
        }
        return ElevatorHandler.tryTeleport(
            level,
            player,
            payload.up() ? Direction.UP : Direction.DOWN
        );
    }
}
