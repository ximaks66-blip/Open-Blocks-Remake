package com.openblocks.feature.glider;

import com.openblocks.OpenBlocks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server-to-client synchronization packet for a player's deployed Hang Glider state.
 */
public record GliderSyncPayload(int entityId, boolean deployed) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<GliderSyncPayload> TYPE =
        new CustomPacketPayload.Type<>(OpenBlocks.id("glider_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GliderSyncPayload> STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.VAR_INT, GliderSyncPayload::entityId,
            ByteBufCodecs.BOOL, GliderSyncPayload::deployed,
            GliderSyncPayload::new
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
