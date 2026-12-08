package com.openblocks.feature.glider;

import com.openblocks.OpenBlocksConfig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Handheld Hang Glider item that toggles gliding deployment on right-click.
 */
public class HangGliderItem extends Item {
    public HangGliderItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!OpenBlocksConfig.isFeatureEnabled("hang_glider")) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            GliderHandler.toggleGlider(player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
