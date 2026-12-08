package com.openblocks.feature.utility;

import com.openblocks.Config;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.util.PlayerMessageUtil;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class PointerItem extends Item {
    public PointerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!Config.isFeatureEnabled("item_cannon")) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        ItemStack stack = context.getItemInHand();
        if (level.getBlockEntity(clickedPos) instanceof ItemCannonBlockEntity cannon) {
            CannonTargetData target = stack.get(ModDataComponents.CANNON_TARGET.get());
            if (target != null && target.dimension().equals(level.dimension())) {
                cannon.setTargetPos(target.targetPos());
                if (context.getPlayer() != null) {
                    PlayerMessageUtil.sendActionBar(context.getPlayer(),
                            Component.translatable("message.openblocks.pointer.linked",
                                    target.targetPos().getX(), target.targetPos().getY(), target.targetPos().getZ()));
                }
                return InteractionResult.CONSUME;
            }
        }

        stack.set(ModDataComponents.CANNON_TARGET.get(), new CannonTargetData(clickedPos.above(), level.dimension()));
        if (context.getPlayer() != null) {
            PlayerMessageUtil.sendActionBar(context.getPlayer(),
                    Component.translatable("message.openblocks.pointer.saved",
                            clickedPos.getX(), clickedPos.getY() + 1, clickedPos.getZ()));
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipComponents,
            TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        CannonTargetData data = stack.get(ModDataComponents.CANNON_TARGET.get());
        if (data != null) {
            tooltipComponents.accept(Component.translatable(
                    "tooltip.openblocks.pointer.target",
                    data.targetPos().getX(), data.targetPos().getY(), data.targetPos().getZ())
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
