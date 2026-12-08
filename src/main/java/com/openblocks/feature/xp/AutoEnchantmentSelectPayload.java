package com.openblocks.feature.xp;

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
 * Client-to-server packet selecting an enchantment tier (0..2) in {@link AutoEnchantmentTableMenu}.
 */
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

    public static void handleOnServer(AutoEnchantmentSelectPayload payload, ServerPlayNetworking.Context context) {
        context.server().execute(() -> {
            if (!OpenBlocksConfig.isFeatureEnabled("auto_enchantment_table")) {
                return;
            }
            if (payload.slotIndex() < 0 || payload.slotIndex() > 2) {
                return;
            }
            ServerPlayer player = context.player();
            if (!(player.containerMenu instanceof AutoEnchantmentTableMenu menu)
                || !menu.getBlockPos().equals(payload.pos())
                || !player.serverLevel().isLoaded(payload.pos())
                || player.distanceToSqr(Vec3.atCenterOf(payload.pos())) > 64.0) {
                return;
            }
            if (player.serverLevel().getBlockEntity(payload.pos()) instanceof AutoEnchantmentTableBlockEntity table) {
                table.enchantSlot(payload.slotIndex());
            }
        });
    }
}
