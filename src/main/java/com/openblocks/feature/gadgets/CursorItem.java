package com.openblocks.feature.gadgets;

import java.util.function.Consumer;

import net.minecraft.world.item.component.TooltipDisplay;

import com.openblocks.core.util.OpenBlocksInteractionResults;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Remote Cursor triggering bound block interactions within {@code OpenBlocksConfig#cursorMaxDistance}
 * when the target chunk is loaded.
 */
public class CursorItem extends Item {
    public CursorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!OpenBlocksConfig.isFeatureEnabled("cursor")) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        Level level = context.getLevel();
        if (player != null && player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                context.getItemInHand().set(
                    ModDataComponents.CURSOR_TARGET_DATA,
                    new CursorTargetData(context.getClickedPos(), level.dimension(), context.getClickedFace())
                );
                player.sendOverlayMessage(
                    Component.translatable(
                        "message.openblocks.cursor.bound",
                        context.getClickedPos().getX(),
                        context.getClickedPos().getY(),
                        context.getClickedPos().getZ()
                    ));
            }
            return OpenBlocksInteractionResults.sidedSuccess(level.isClientSide());
        }
        return triggerRemote(level, player, context.getItemInHand());
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return triggerRemote(level, player, player.getItemInHand(hand));
    }

    public static InteractionResult triggerRemote(Level level, Player player, ItemStack stack) {
        if (!OpenBlocksConfig.isFeatureEnabled("cursor") || player == null) {
            return InteractionResult.PASS;
        }
        CursorTargetData target = stack.get(ModDataComponents.CURSOR_TARGET_DATA);
        if (target == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!target.dimension().equals(level.dimension())) {
            return InteractionResult.FAIL;
        }
        int maxDist = OpenBlocksConfig.getData().cursorMaxDistance;
        if (player.blockPosition().distSqr(target.pos()) > (double) maxDist * maxDist) {
            player.sendOverlayMessage(Component.translatable("message.openblocks.cursor.too_far"));
            return InteractionResult.FAIL;
        }
        if (!level.isLoaded(target.pos())) {
            player.sendOverlayMessage(Component.translatable("message.openblocks.cursor.unloaded"));
            return InteractionResult.FAIL;
        }

        BlockState state = level.getBlockState(target.pos());
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(target.pos()), target.face(), target.pos(), false);
        InteractionResult result = state.useWithoutItem(level, player, hit);
        return result.consumesAction()
            ? InteractionResult.CONSUME
            : InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder,
        TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        CursorTargetData target = stack.get(ModDataComponents.CURSOR_TARGET_DATA);
        if (target != null) {
            tooltipAdder.accept(
                Component.translatable(
                    "tooltip.openblocks.cursor.target",
                    target.pos().getX(), target.pos().getY(), target.pos().getZ()
                ).withStyle(ChatFormatting.GRAY)
            );
        }
    }
}
