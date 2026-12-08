package com.openblocks.feature.paint;

import com.openblocks.Config;
import com.openblocks.core.registry.ModDataComponents;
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
        return stack.getOrDefault(ModDataComponents.PAINT_CAN_DATA.get(), PaintCanData.EMPTY);
    }

    public static ItemStack createFilled(int rgb, int amount) {
        ItemStack stack = new ItemStack(com.openblocks.core.registry.ModItems.PAINT_CAN.get());
        stack.set(ModDataComponents.PAINT_CAN_DATA.get(), new PaintCanData(rgb & 0xFFFFFF, Math.max(0, amount)));
        return stack;
    }

    public static int getDefaultCapacity() {
        return Config.COMMON_SPEC.isLoaded() ? Config.PAINT_CAN_CAPACITY.get() : 30;
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        List<Component> tooltipComponents,
        TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        PaintCanData data = getData(stack);
        if (data.amount() > 0) {
            tooltipComponents.add(
                Component.translatable(
                    "tooltip.openblocks.paint_can",
                    String.format("#%06X", data.color() & 0xFFFFFF),
                    data.amount()
                ).withStyle(ChatFormatting.GRAY)
            );
        }
    }
}
