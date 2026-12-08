package com.openblocks.feature.gadgets;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModEntities;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Golden Egg spawning a miniature player companion ({@link MiniMeEntity}).
 */
public class GoldenEggItem extends Item {
    public GoldenEggItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!OpenBlocksConfig.isFeatureEnabled("golden_egg")) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }

        MiniMeEntity miniMe = ModEntities.MINI_ME.create(level);
        if (miniMe != null) {
            miniMe.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0F);
            miniMe.setOwnerUuid(player.getUUID());
            level.addFreshEntity(miniMe);
            level.playSound(null, player.blockPosition(), SoundEvents.CHICKEN_EGG, SoundSource.PLAYERS, 0.8F, 1.2F);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.fail(stack);
    }
}
