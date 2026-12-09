package com.openblocks.feature.sponge;

import com.openblocks.core.util.OpenBlocksInteractionResults;

import com.openblocks.OpenBlocksConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Handheld Sponge on a Stick that drains fluids in a configurable radius on right-click.
 */
public class SpongeOnAStickItem extends Item {
    public SpongeOnAStickItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        return soakUp(context.getLevel(), context.getClickedPos(), player, context.getHand(), context.getItemInHand())
            ? OpenBlocksInteractionResults.sidedSuccess(context.getLevel().isClientSide())
            : InteractionResult.PASS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean success = soakUp(level, player.blockPosition(), player, hand, stack);
        return success
            ? InteractionResult.SUCCESS
            : InteractionResult.PASS;
    }

    private static boolean soakUp(
        Level level,
        BlockPos center,
        Player player,
        InteractionHand hand,
        ItemStack stack
    ) {
        if (!OpenBlocksConfig.isFeatureEnabled("sponge")
            || !OpenBlocksConfig.isFeatureEnabled("sponge_on_a_stick")) {
            return false;
        }
        if (level.isClientSide()) {
            return true;
        }

        OpenBlocksConfig.ConfigData cfg = OpenBlocksConfig.getData();
        SpongeHelper.DrainResult result = SpongeHelper.drainFluids(
            level,
            center,
            cfg.spongeStickRadius,
            cfg.spongeTriggerBlockUpdates
        );
        if (result.drainedCount() <= 0) {
            return false;
        }

        level.playSound(null, center, SoundEvents.SPONGE_ABSORB, SoundSource.PLAYERS, 1.0F, 1.0F);
        if (!player.getAbilities().instabuild) {
            if (result.hitLava() && cfg.spongeBurnOnLava) {
                stack.shrink(1);
                player.igniteForSeconds(4);
            } else {
                stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND
                    ? net.minecraft.world.entity.EquipmentSlot.MAINHAND
                    : net.minecraft.world.entity.EquipmentSlot.OFFHAND);
            }
        }
        return true;
    }
}
