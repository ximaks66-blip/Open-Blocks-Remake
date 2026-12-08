package com.openblocks.feature.guide;

import com.openblocks.Config;
import com.openblocks.OpenBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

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

    public static void handleOnServer(GuideConfigPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!Config.isFeatureEnabled("building_guide")
                || !(context.player() instanceof ServerPlayer player)) {
                return;
            }
            GuideShape[] shapes = GuideShape.values();
            int maxSize = Config.COMMON_SPEC.isLoaded() ? Config.GUIDE_MAX_RADIUS.get() : 32;
            if (!(player.containerMenu instanceof GuideConfigMenuAccess guideMenu)
                || !guideMenu.getGuideConfigPos().equals(payload.pos())
                || payload.shapeOrdinal() < 0 || payload.shapeOrdinal() >= shapes.length
                || payload.sizeX() < 1 || payload.sizeX() > maxSize
                || payload.sizeY() < 1 || payload.sizeY() > maxSize
                || payload.sizeZ() < 1 || payload.sizeZ() > maxSize
                || payload.color() < 0 || payload.color() > 0xFFFFFF) {
                return;
            }
            if (player.distanceToSqr(Vec3.atCenterOf(payload.pos())) > 64.0
                || !player.level().isLoaded(payload.pos())) {
                return;
            }
            if (player.level().getBlockEntity(payload.pos()) instanceof GuideBlockEntity guide) {
                guide.applyValidatedConfig(
                    shapes[payload.shapeOrdinal()],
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
