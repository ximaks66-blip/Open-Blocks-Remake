package com.openblocks.feature.paint;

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
 * Client-to-server packet triggering paint mixing on an open {@link PaintMixerBlockEntity}.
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

    public static void handleOnServer(PaintMixerMixPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!Config.isFeatureEnabled("canvas")
                || payload.targetColor() != -1
                || !(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!(player.containerMenu instanceof PaintMixerMenu menu)
                || !menu.getBlockPos().equals(payload.pos())
                || !player.level().isLoaded(payload.pos())
                || player.distanceToSqr(Vec3.atCenterOf(payload.pos())) > 64.0) {
                return;
            }
            if (player.level().getBlockEntity(payload.pos()) instanceof PaintMixerBlockEntity mixer) {
                mixer.mixPaint(payload.targetColor());
            }
        });
    }
}
