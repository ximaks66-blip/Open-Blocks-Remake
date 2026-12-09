package com.openblocks.feature.paint;

import java.util.function.Consumer;

import net.minecraft.world.item.component.TooltipDisplay;

import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModItems;
import com.openblocks.OpenBlocksConfig;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Paint Can item holding colored paint stored inside {@link ModDataComponents#PAINT_CAN_DATA}.
 */
public class PaintCanItem extends Item {
    public PaintCanItem(Properties properties) {
        super(properties);
    }

    public static PaintCanData getData(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.PAINT_CAN_DATA, PaintCanData.EMPTY);
    }

    public static ItemStack createFilled(int rgb, int amount) {
        ItemStack stack = new ItemStack(ModItems.PAINT_CAN);
        stack.set(ModDataComponents.PAINT_CAN_DATA, new PaintCanData(rgb & 0xFFFFFF, Math.max(0, amount)));
        return stack;
    }

    public static int getDefaultCapacity() {
        return OpenBlocksConfig.getData().paintCanCapacity;
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder,
        TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        PaintCanData data = getData(stack);
        if (data.amount() > 0) {
            tooltipAdder.accept(
                Component.translatable(
                    "tooltip.openblocks.paint_can",
                    String.format("#%06X", data.color() & 0xFFFFFF),
                    data.amount()
                ).withStyle(ChatFormatting.GRAY)
            );
        }
    }
}
