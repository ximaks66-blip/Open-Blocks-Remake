package com.openblocks.client.feature.elevator;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModTags;
import com.openblocks.feature.elevator.ElevatorBlock;
import com.openblocks.feature.elevator.ElevatorTeleportPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

/**
 * Client-only Elevator input edge detector and block/item color tint registration.
 */
public final class ElevatorClientHandler {
    private static boolean wasJumping = false;
    private static boolean wasSneaking = false;

    private ElevatorClientHandler() {}

    public static void init() {
        Block[] elevatorBlocks = ModBlocks.ELEVATORS.values().toArray(Block[]::new);
        BlockColorRegistry.register((state, level, pos, tintSources) -> {
            int color = state.getBlock() instanceof ElevatorBlock elevator
                ? elevator.getColor().getTextureDiffuseColor() : -1;
            tintSources.add(color);
        }, elevatorBlocks);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (!OpenBlocksConfig.isFeatureEnabled("elevator")) {
                wasJumping = false;
                wasSneaking = false;
                return;
            }

            LocalPlayer player = mc.player;
            if (player == null || mc.level == null || mc.gui.screen() != null || player.isSpectator() || player.isPassenger()) {
                wasJumping = false;
                wasSneaking = false;
                return;
            }

            boolean jumping = mc.options.keyJump.isDown();
            boolean sneaking = mc.options.keyShift.isDown();

            boolean jumpPressed = jumping && !wasJumping;
            boolean sneakPressed = sneaking && !wasSneaking;

            wasJumping = jumping;
            wasSneaking = sneaking;

            if (!jumpPressed && !sneakPressed) {
                return;
            }

            BlockPos below = BlockPos.containing(player.getX(), player.getBoundingBox().minY - 0.05, player.getZ());
            if (!mc.level.getBlockState(player.getOnPos()).is(ModTags.Blocks.ELEVATORS)
                && !mc.level.getBlockState(below).is(ModTags.Blocks.ELEVATORS)) {
                return;
            }

            ClientPlayNetworking.send(new ElevatorTeleportPayload(jumpPressed));
        });
    }
}
