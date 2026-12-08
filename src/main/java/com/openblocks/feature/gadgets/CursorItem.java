package com.openblocks.feature.gadgets;

import com.openblocks.Config;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.util.PlayerMessageUtil;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class CursorItem extends Item {
    public CursorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!Config.isFeatureEnabled("cursor")) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        Level level = context.getLevel();
        if (player != null && player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                context.getItemInHand().set(
                        ModDataComponents.CURSOR_TARGET.get(),
                        new CursorTargetData(context.getClickedPos(), level.dimension(), context.getClickedFace())
                );
                PlayerMessageUtil.sendActionBar(player,
                        Component.translatable("message.openblocks.cursor.bound",
                                context.getClickedPos().getX(),
                                context.getClickedPos().getY(),
                                context.getClickedPos().getZ()));
            }
            return InteractionResult.SUCCESS;
        }
        return triggerRemote(level, player, context.getItemInHand());
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return triggerRemote(level, player, player.getItemInHand(hand));
    }

    private static InteractionResult triggerRemote(Level level, Player player, ItemStack stack) {
        if (!Config.isFeatureEnabled("cursor") || player == null) {
            return InteractionResult.PASS;
        }
        CursorTargetData target = stack.get(ModDataComponents.CURSOR_TARGET.get());
        if (target == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!target.dimension().equals(level.dimension())) {
            return InteractionResult.FAIL;
        }
        int maxDist = Config.COMMON_SPEC.isLoaded() ? Config.CURSOR_MAX_DISTANCE.get() : 64;
        if (player.blockPosition().distSqr(target.pos()) > (double) maxDist * maxDist) {
            PlayerMessageUtil.sendActionBar(player, Component.translatable("message.openblocks.cursor.too_far"));
            return InteractionResult.FAIL;
        }
        if (!level.isLoaded(target.pos())) {
            PlayerMessageUtil.sendActionBar(player, Component.translatable("message.openblocks.cursor.unloaded"));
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
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipComponents,
            TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        CursorTargetData target = stack.get(ModDataComponents.CURSOR_TARGET.get());
        if (target != null) {
            tooltipComponents.accept(Component.translatable(
                    "tooltip.openblocks.cursor.target",
                    target.pos().getX(), target.pos().getY(), target.pos().getZ())
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
