package com.openblocks.feature.tank;

import com.openblocks.Config;
import com.openblocks.core.registry.ModDataComponents;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

/**
 * Tank item supporting {@link SimpleFluidContent} tooltip display and item fluid capability.
 */
public class TankBlockItem extends BlockItem {
    public TankBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        TooltipDisplay display, Consumer<Component> tooltipComponents,
        TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        SimpleFluidContent content = stack.get(ModDataComponents.FLUID_CONTENT.get());
        if (content != null && !content.isEmpty()) {
            FluidStack fluid = content.copy();
            tooltipComponents.accept(
                Component.translatable(
                    "tooltip.openblocks.tank.fluid",
                    fluid.getHoverName(),
                    fluid.getAmount(),
                    Config.getTankCapacityMb()
                ).withStyle(ChatFormatting.GRAY)
            );
        }
    }
}
