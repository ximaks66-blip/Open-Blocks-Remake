package com.openblocks.feature.paint;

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
 * Client-to-server packet triggering CMYK mixing inside an open {@link PaintMixerMenu}.
 */
public record PaintMixerMixPayload(BlockPos pos, int targetColor) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<PaintMixerMixPayload> TYPE =
        new CustomPacketPayload.Type<>(OpenBlocks.id("paint_mixer_mix"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PaintMixerMixPayload> STREAM_CODEC =
        StreamCodec.composite(
            BlockPos.STREAM_CODEC, PaintMixerMixPayload::pos,
            ByteBufCodecs.INT, PaintMixerMixPayload::targetColor,
            PaintMixerMixPayload::new
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(PaintMixerMixPayload payload, ServerPlayNetworking.Context context) {
        context.server().execute(() -> {
            if (!OpenBlocksConfig.isFeatureEnabled("paint_mixer")) {
                return;
            }
            ServerPlayer player = context.player();
            if (!(player.containerMenu instanceof PaintMixerMenu menu)
                || !menu.getBlockPos().equals(payload.pos())
                || !player.serverLevel().isLoaded(payload.pos())
                || player.distanceToSqr(Vec3.atCenterOf(payload.pos())) > 64.0) {
                return;
            }
            if (player.serverLevel().getBlockEntity(payload.pos()) instanceof PaintMixerBlockEntity mixer) {
                mixer.mixPaint(payload.targetColor());
            }
        });
    }
}
