package com.openblocks.feature.vacuum;

import com.openblocks.Config;
import com.openblocks.OpenBlocks;
import io.netty.handler.codec.DecoderException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client-to-server packet toggling an item or fluid output direction on an open Vacuum Hopper.
 */
public record VacuumHopperSidePayload(BlockPos pos, Direction side, boolean isFluid) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<VacuumHopperSidePayload> TYPE =
        new CustomPacketPayload.Type<>(OpenBlocks.id("vacuum_hopper_side"));

    public static final StreamCodec<RegistryFriendlyByteBuf, VacuumHopperSidePayload> STREAM_CODEC =
        StreamCodec.composite(
            BlockPos.STREAM_CODEC, VacuumHopperSidePayload::pos,
            ByteBufCodecs.VAR_INT.map(VacuumHopperSidePayload::decodeSide, Direction::get3DDataValue), VacuumHopperSidePayload::side,
            ByteBufCodecs.BOOL, VacuumHopperSidePayload::isFluid,
            VacuumHopperSidePayload::new
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(VacuumHopperSidePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!Config.isFeatureEnabled("vacuum_hopper")
                || payload.side() == null
                || !(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!(player.containerMenu instanceof VacuumHopperMenu menu)) {
                return;
            }
            if (!menu.getBlockPos().equals(payload.pos())
                || !player.level().isLoaded(payload.pos())) {
                return;
            }
            if (player.distanceToSqr(Vec3.atCenterOf(payload.pos())) > 64.0) {
                return;
            }
            if (player.level().getBlockEntity(payload.pos()) instanceof VacuumHopperBlockEntity hopper) {
                hopper.toggleSide(payload.side(), payload.isFluid());
            }
        });
    }

    private static Direction decodeSide(int value) {
        if (value < 0 || value >= Direction.values().length) {
            throw new DecoderException("Invalid Vacuum Hopper side: " + value);
        }
        return Direction.from3DDataValue(value);
    }
}
