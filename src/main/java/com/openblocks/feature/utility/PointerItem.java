package com.openblocks.feature.utility;

import java.util.function.Consumer;

import net.minecraft.world.item.component.TooltipDisplay;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Pointer tool binding target coordinates into {@link ModDataComponents#CANNON_TARGET_DATA} for {@link ItemCannonBlockEntity}.
 */
public class PointerItem extends Item {
    public PointerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!OpenBlocksConfig.isFeatureEnabled("item_cannon")) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        ItemStack stack = context.getItemInHand();
        if (level.getBlockEntity(clickedPos) instanceof ItemCannonBlockEntity cannon) {
            CannonTargetData target = stack.get(ModDataComponents.CANNON_TARGET_DATA);
            if (target != null && target.dimension().equals(level.dimension())) {
                cannon.setTargetPos(target.targetPos());
                if (context.getPlayer() != null) {
                    context.getPlayer().sendOverlayMessage(
                        Component.translatable(
                            "message.openblocks.pointer.linked",
                            target.targetPos().getX(), target.targetPos().getY(), target.targetPos().getZ()
                        ));
                }
                return InteractionResult.CONSUME;
            }
        }

        stack.set(ModDataComponents.CANNON_TARGET_DATA, new CannonTargetData(clickedPos.above(), level.dimension()));
        if (context.getPlayer() != null) {
            context.getPlayer().sendOverlayMessage(
                Component.translatable(
                    "message.openblocks.pointer.saved",
                    clickedPos.getX(), clickedPos.getY() + 1, clickedPos.getZ()
                ));
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder,
        TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        CannonTargetData data = stack.get(ModDataComponents.CANNON_TARGET_DATA);
        if (data != null) {
            tooltipAdder.accept(
                Component.translatable(
                    "tooltip.openblocks.pointer.target",
                    data.targetPos().getX(), data.targetPos().getY(), data.targetPos().getZ()
                ).withStyle(ChatFormatting.GRAY)
            );
        }
    }
}
