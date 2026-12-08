package com.openblocks.feature.elevator.client;

import com.openblocks.Config;
import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.registry.ModTags;
import com.openblocks.feature.elevator.ElevatorBlock;
import com.openblocks.feature.elevator.ElevatorTeleportPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.network.PacketDistributor;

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
        if (player == null || mc.level == null || mc.screen != null || player.isSpectator() || player.isPassenger()) {
            wasJumping = false;
            wasSneaking = false;
            return;
        }

        boolean jumping = player.input != null && player.input.jumping;
        boolean sneaking = player.input != null && player.input.shiftKeyDown;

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
            PacketDistributor.sendToServer(new ElevatorTeleportPayload(true));
        } else {
            PacketDistributor.sendToServer(new ElevatorTeleportPayload(false));
        }
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        Block[] blocks = ModBlocks.ELEVATORS.values().stream()
            .map(holder -> (Block) holder.get())
            .toArray(Block[]::new);
        event.register((state, level, pos, tintIndex) -> {
            if (tintIndex == 0 && state.getBlock() instanceof ElevatorBlock elevator) {
                return elevator.getColor().getTextureDiffuseColor();
            }
            return -1;
        }, blocks);
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        var items = ModItems.ELEVATOR_ITEMS.values().stream()
            .map(holder -> (net.minecraft.world.level.ItemLike) holder.get())
            .toArray(net.minecraft.world.level.ItemLike[]::new);
        event.register((stack, tintIndex) -> {
            if (tintIndex == 0 && stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof ElevatorBlock elevator) {
                return elevator.getColor().getTextureDiffuseColor();
            }
            return -1;
        }, items);
    }
}
