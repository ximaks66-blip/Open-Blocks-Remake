package com.openblocks.feature.sleepingbag;

import com.openblocks.Config;
import com.openblocks.core.registry.ModAttachments;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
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
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!Config.isFeatureEnabled("sleeping_bag")) {
            return InteractionResult.PASS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }

        if (serverPlayer.isSleeping()) {
            return InteractionResult.FAIL;
        }

        if (!serverPlayer.isCreative()) {
            Vec3 vec = Vec3.atBottomCenterOf(serverPlayer.blockPosition());
            List<Monster> monsters = level.getEntitiesOfClass(
                Monster.class,
                new AABB(vec.x - 8.0, vec.y - 5.0, vec.z - 8.0, vec.x + 8.0, vec.y + 5.0, vec.z + 8.0),
                m -> m.isPreventingPlayerRest(serverPlayer.level(), serverPlayer)
            );
            if (!monsters.isEmpty()) {
                serverPlayer.sendSystemMessage(Component.translatable("block.minecraft.bed.not_safe"), true);
                return InteractionResult.FAIL;
            }
        }

        BlockPos sleepPos = serverPlayer.blockPosition();
        serverPlayer.setData(ModAttachments.SLEEPING_IN_BAG, Boolean.TRUE);
        AbstractBedBlock bed = (AbstractBedBlock) Blocks.BED.pick(net.minecraft.world.item.DyeColor.WHITE);
        var bedState = Blocks.BED.pick(net.minecraft.world.item.DyeColor.WHITE).defaultBlockState()
            .setValue(HorizontalDirectionalBlock.FACING, serverPlayer.getDirection());
        BedRule worldBedRule = bed.getBedRule(level, sleepPos);
        BedRule sleepingBagRule = new BedRule(
            worldBedRule.canSleep(),
            BedRule.Rule.NEVER,
            false,
            false,
            worldBedRule.errorMessage()
        );
        var result = serverPlayer.startSleepInBed(bed, bedState, sleepingBagRule, sleepPos);
        if (result.left().isPresent()) {
            serverPlayer.setData(ModAttachments.SLEEPING_IN_BAG, Boolean.FALSE);
            Component msg = result.left().get().message();
            if (msg != null) {
                serverPlayer.sendSystemMessage(msg, true);
            }
            return InteractionResult.FAIL;
        }
        return InteractionResult.CONSUME;
    }
}
