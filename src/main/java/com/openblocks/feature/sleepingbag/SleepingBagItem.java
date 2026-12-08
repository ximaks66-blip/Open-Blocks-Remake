package com.openblocks.feature.sleepingbag;

import com.openblocks.Config;
import com.openblocks.core.registry.ModAttachments;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Portable Sleeping Bag item allowing players to sleep anywhere at night without changing their respawn point.
 */
public class SleepingBagItem extends Item {
    public SleepingBagItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!Config.isFeatureEnabled("sleeping_bag")) {
            return InteractionResultHolder.pass(stack);
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        if (!level.dimensionType().natural()) {
            serverPlayer.displayClientMessage(Component.translatable("block.minecraft.bed.not_possible_here"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (serverPlayer.isSleeping()) {
            return InteractionResultHolder.fail(stack);
        }
        if (level.isDay() && !level.isThundering()) {
            serverPlayer.displayClientMessage(Component.translatable("block.minecraft.bed.no_sleep"), true);
            return InteractionResultHolder.fail(stack);
        }

        if (!serverPlayer.isCreative()) {
            Vec3 vec = Vec3.atBottomCenterOf(serverPlayer.blockPosition());
            List<Monster> monsters = level.getEntitiesOfClass(
                Monster.class,
                new AABB(vec.x - 8.0, vec.y - 5.0, vec.z - 8.0, vec.x + 8.0, vec.y + 5.0, vec.z + 8.0),
                m -> m.isPreventingPlayerRest(serverPlayer)
            );
            if (!monsters.isEmpty()) {
                serverPlayer.displayClientMessage(Component.translatable("block.minecraft.bed.not_safe"), true);
                return InteractionResultHolder.fail(stack);
            }
        }

        BlockPos sleepPos = serverPlayer.blockPosition();
        serverPlayer.setData(ModAttachments.SLEEPING_IN_BAG, Boolean.TRUE);
        var result = serverPlayer.startSleepInBed(sleepPos);
        if (result.left().isPresent()) {
            serverPlayer.setData(ModAttachments.SLEEPING_IN_BAG, Boolean.FALSE);
            Component msg = result.left().get().getMessage();
            if (msg != null) {
                serverPlayer.displayClientMessage(msg, true);
            }
            return InteractionResultHolder.fail(stack);
        }
        return InteractionResultHolder.consume(stack);
    }
}
