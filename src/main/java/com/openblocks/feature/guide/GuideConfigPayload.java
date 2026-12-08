package com.openblocks.feature.guide;

import com.openblocks.OpenBlocks;
import com.openblocks.OpenBlocksConfig;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Client-to-server configuration update for {@link GuideBlockEntity}, validated and clamped on the server.
 */
public record GuideConfigPayload(
    BlockPos pos,
    int shapeOrdinal,
    int sizeX,
    int sizeY,
    int sizeZ,
    int color,
    boolean active
) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<GuideConfigPayload> TYPE =
        new CustomPacketPayload.Type<>(OpenBlocks.id("guide_config"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GuideConfigPayload> STREAM_CODEC =
        StreamCodec.of(
            (buf, payload) -> {
                BlockPos.STREAM_CODEC.encode(buf, payload.pos());
                ByteBufCodecs.VAR_INT.encode(buf, payload.shapeOrdinal());
                ByteBufCodecs.VAR_INT.encode(buf, payload.sizeX());
                ByteBufCodecs.VAR_INT.encode(buf, payload.sizeY());
                ByteBufCodecs.VAR_INT.encode(buf, payload.sizeZ());
                ByteBufCodecs.INT.encode(buf, payload.color());
                ByteBufCodecs.BOOL.encode(buf, payload.active());
            },
            buf -> new GuideConfigPayload(
                BlockPos.STREAM_CODEC.decode(buf),
                ByteBufCodecs.VAR_INT.decode(buf),
                ByteBufCodecs.VAR_INT.decode(buf),
                ByteBufCodecs.VAR_INT.decode(buf),
                ByteBufCodecs.VAR_INT.decode(buf),
                ByteBufCodecs.INT.decode(buf),
                ByteBufCodecs.BOOL.decode(buf)
            )
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(GuideConfigPayload payload, ServerPlayNetworking.Context context) {
        context.server().execute(() -> {
            if (!OpenBlocksConfig.isFeatureEnabled("building_guide")) {
                return;
            }
            ServerPlayer player = context.player();
            if (player.distanceToSqr(Vec3.atCenterOf(payload.pos())) > 64.0
                || !player.serverLevel().isLoaded(payload.pos())) {
                return;
            }
            if (player.serverLevel().getBlockEntity(payload.pos()) instanceof GuideBlockEntity guide) {
                GuideShape[] shapes = GuideShape.values();
                GuideShape shape = shapes[Math.floorMod(payload.shapeOrdinal(), shapes.length)];
                guide.applyValidatedConfig(
                    shape,
                    payload.sizeX(),
                    payload.sizeY(),
                    payload.sizeZ(),
                    payload.color(),
                    payload.active()
                );
            }
        });
    }
}
