package com.openblocks.feature.xp;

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

public record AutoEnchantmentSelectPayload(BlockPos pos, int slotIndex) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<AutoEnchantmentSelectPayload> TYPE =
            new CustomPacketPayload.Type<>(OpenBlocks.id("auto_enchantment_select"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AutoEnchantmentSelectPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, AutoEnchantmentSelectPayload::pos,
                    ByteBufCodecs.VAR_INT, AutoEnchantmentSelectPayload::slotIndex,
                    AutoEnchantmentSelectPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(AutoEnchantmentSelectPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!Config.isFeatureEnabled("auto_enchantment_table")
                    || !(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (payload.slotIndex() < 0 || payload.slotIndex() > 2) {
                return;
            }
            if (!(player.containerMenu instanceof AutoEnchantmentTableMenu menu)
                    || !menu.getBlockPos().equals(payload.pos())
                    || !player.level().isLoaded(payload.pos())
                    || player.distanceToSqr(Vec3.atCenterOf(payload.pos())) > 64.0) {
                return;
            }
            if (player.level().getBlockEntity(payload.pos()) instanceof AutoEnchantmentTableBlockEntity table) {
                table.enchantSlot(payload.slotIndex());
            }
        });
    }
}
