package com.openblocks.feature.vacuum;

import com.openblocks.OpenBlocks;
import com.openblocks.OpenBlocksConfig;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Client-to-server packet toggling an item or fluid output direction on an open Vacuum Hopper.
 */
public record VacuumHopperSidePayload(BlockPos pos, Direction side, boolean isFluid) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<VacuumHopperSidePayload> TYPE =
        new CustomPacketPayload.Type<>(OpenBlocks.id("vacuum_hopper_side"));

    public static final StreamCodec<RegistryFriendlyByteBuf, VacuumHopperSidePayload> STREAM_CODEC =
        StreamCodec.composite(
            BlockPos.STREAM_CODEC, VacuumHopperSidePayload::pos,
            ByteBufCodecs.VAR_INT.map(Direction::from3DDataValue, Direction::get3DDataValue), VacuumHopperSidePayload::side,
            ByteBufCodecs.BOOL, VacuumHopperSidePayload::isFluid,
            VacuumHopperSidePayload::new
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(VacuumHopperSidePayload payload, ServerPlayNetworking.Context context) {
        ServerPlayer player = context.player();
        context.server().execute(() -> {
            if (!(player.containerMenu instanceof VacuumHopperMenu menu)
                || !menu.getBlockPos().equals(payload.pos())) {
                return;
            }
            processToggle((ServerLevel) player.level(), player, payload);
        });
    }

    public static boolean processToggle(ServerLevel level, Player player, VacuumHopperSidePayload payload) {
        if (!OpenBlocksConfig.isFeatureEnabled("vacuum_hopper")) {
            return false;
        }
        if (!level.isLoaded(payload.pos()) || player.distanceToSqr(Vec3.atCenterOf(payload.pos())) > 64.0) {
            return false;
        }
        if (level.getBlockEntity(payload.pos()) instanceof VacuumHopperBlockEntity hopper) {
            hopper.toggleSide(payload.side(), payload.isFluid());
            return true;
        }
        return false;
    }
}
