package com.openblocks.feature.gadgets;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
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
            if (!level.isClientSide) {
                context.getItemInHand().set(
                    ModDataComponents.CURSOR_TARGET_DATA,
                    new CursorTargetData(context.getClickedPos(), level.dimension(), context.getClickedFace())
                );
                player.displayClientMessage(
                    Component.translatable(
                        "message.openblocks.cursor.bound",
                        context.getClickedPos().getX(),
                        context.getClickedPos().getY(),
                        context.getClickedPos().getZ()
                    ),
                    true
                );
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return triggerRemote(level, player, context.getItemInHand()).getResult();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return triggerRemote(level, player, player.getItemInHand(hand));
    }

    public static InteractionResultHolder<ItemStack> triggerRemote(Level level, Player player, ItemStack stack) {
        if (!OpenBlocksConfig.isFeatureEnabled("cursor") || player == null) {
            return InteractionResultHolder.pass(stack);
        }
        CursorTargetData target = stack.get(ModDataComponents.CURSOR_TARGET_DATA);
        if (target == null) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (!target.dimension().equals(level.dimension())) {
            return InteractionResultHolder.fail(stack);
        }
        int maxDist = OpenBlocksConfig.getData().cursorMaxDistance;
        if (player.blockPosition().distSqr(target.pos()) > (double) maxDist * maxDist) {
            player.displayClientMessage(Component.translatable("message.openblocks.cursor.too_far"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isLoaded(target.pos())) {
            player.displayClientMessage(Component.translatable("message.openblocks.cursor.unloaded"), true);
            return InteractionResultHolder.fail(stack);
        }

        BlockState state = level.getBlockState(target.pos());
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(target.pos()), target.face(), target.pos(), false);
        InteractionResult result = state.useWithoutItem(level, player, hit);
        return result.consumesAction()
            ? InteractionResultHolder.consume(stack)
            : InteractionResultHolder.pass(stack);
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        List<Component> tooltipComponents,
        TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        CursorTargetData target = stack.get(ModDataComponents.CURSOR_TARGET_DATA);
        if (target != null) {
            tooltipComponents.add(
                Component.translatable(
                    "tooltip.openblocks.cursor.target",
                    target.pos().getX(), target.pos().getY(), target.pos().getZ()
                ).withStyle(ChatFormatting.GRAY)
            );
        }
    }
}
