package com.openblocks.feature.elevator.client;

import com.openblocks.Config;
import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.registry.ModTags;
import com.openblocks.feature.elevator.ElevatorBlock;
import com.openblocks.feature.elevator.ElevatorTeleportPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * Client-only Elevator input edge detector and color tint registration.
 */
@EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)
public final class ElevatorClientEvents {
    private static boolean wasJumping = false;
    private static boolean wasSneaking = false;

    private ElevatorClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!Config.isFeatureEnabled("elevator")) {
            wasJumping = false;
            wasSneaking = false;
            return;
        }

        Minecraft mc = Minecraft.getInstance();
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

        if (jumpPressed) {
            ClientPacketDistributor.sendToServer(new ElevatorTeleportPayload(true));
        } else {
            ClientPacketDistributor.sendToServer(new ElevatorTeleportPayload(false));
        }
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.BlockTintSources event) {
        Block[] blocks = ModBlocks.ELEVATORS.values().stream()
            .map(holder -> (Block) holder.get())
            .toArray(Block[]::new);
        event.register(List.of((BlockTintSource) state -> state.getBlock() instanceof ElevatorBlock elevator
            ? elevator.getColor().getTextureDiffuseColor()
            : -1), blocks);
    }
}
