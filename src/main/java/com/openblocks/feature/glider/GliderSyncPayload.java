package com.openblocks.feature.glider;

import com.openblocks.OpenBlocks;
import com.openblocks.Config;
import com.openblocks.core.registry.ModAttachments;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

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

    public static void handleOnClient(GliderSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!Config.isFeatureEnabled("hang_glider")) {
                return;
            }
            Entity entity = context.player().level().getEntity(payload.entityId());
            if (entity != null) {
                entity.setData(ModAttachments.GLIDER_DEPLOYED, payload.deployed());
            }
        });
    }
}
