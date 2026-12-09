package com.openblocks.feature.tank;

import java.util.function.Consumer;

import net.minecraft.world.item.component.TooltipDisplay;

import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.util.XpUtils;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/**
 * Tank {@link BlockItem} displaying stored fluid name and mB volume from {@link ModDataComponents#TANK_DATA}.
 */
public class TankBlockItem extends BlockItem {
    public TankBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder,
        TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        TankData data = stack.get(ModDataComponents.TANK_DATA);
        if (data != null && !data.isEmpty()) {
            long mb = XpUtils.dropletsToMb(data.amount());
            long capMb = XpUtils.dropletsToMb(TankBlockEntity.getConfiguredCapacityDroplets());
            tooltipAdder.accept(
                Component.translatable(
                    "tooltip.openblocks.tank.fluid",
                    FluidVariantAttributes.getName(data.variant()),
                    mb,
                    capMb
                ).withStyle(ChatFormatting.GRAY)
            );
        }
    }
}
