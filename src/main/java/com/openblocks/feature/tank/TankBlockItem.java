package com.openblocks.feature.tank;

import com.openblocks.Config;
import com.openblocks.core.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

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
        List<Component> tooltipComponents,
        TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        SimpleFluidContent content = stack.get(ModDataComponents.FLUID_CONTENT.get());
        if (content != null && !content.isEmpty()) {
            FluidStack fluid = content.copy();
            tooltipComponents.add(
                Component.translatable(
                    "tooltip.openblocks.tank.fluid",
                    fluid.getHoverName(),
                    fluid.getAmount(),
                    Config.getTankCapacityMb()
                ).withStyle(ChatFormatting.GRAY)
            );
        }
    }

    /**
     * Item fluid handler backed by {@link ModDataComponents#FLUID_CONTENT} that removes the component
     * when drained to zero so empty tanks remain stackable.
     */
    public static class TankFluidHandler extends FluidHandlerItemStack {
        public TankFluidHandler(ItemStack container) {
            super(ModDataComponents.FLUID_CONTENT, container, Config.getTankCapacityMb());
        }

        @Override
        protected void setFluid(FluidStack fluid) {
            if (fluid.isEmpty()) {
                this.container.remove(ModDataComponents.FLUID_CONTENT.get());
            } else {
                this.container.set(ModDataComponents.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(fluid));
            }
        }
    }
}
