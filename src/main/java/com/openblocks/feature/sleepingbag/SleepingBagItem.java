package com.openblocks.feature.sleepingbag;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModAttachments;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Portable Sleeping Bag item allowing players to sleep anywhere without overwriting their bed respawn point.
 */
@SuppressWarnings("UnstableApiUsage")
public class SleepingBagItem extends Item {
    public SleepingBagItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!OpenBlocksConfig.isFeatureEnabled("sleeping_bag")) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }
        if (serverPlayer.isSleeping() || serverPlayer.isPassenger() || !serverPlayer.onGround()) {
            return InteractionResult.FAIL;
        }

        if (level.isBrightOutside() && !level.isThundering()) {
            serverPlayer.sendOverlayMessage(Component.translatable("block.minecraft.bed.no_sleep"));
            return InteractionResult.FAIL;
        }

        if (!serverPlayer.isCreative()) {
            Vec3 vec = Vec3.atBottomCenterOf(serverPlayer.blockPosition());
            List<Monster> monsters = level.getEntitiesOfClass(
                Monster.class,
                new AABB(vec.x - 8.0, vec.y - 5.0, vec.z - 8.0, vec.x + 8.0, vec.y + 5.0, vec.z + 8.0),
                m -> m.isPreventingPlayerRest((net.minecraft.server.level.ServerLevel) level, serverPlayer)
            );
            if (!monsters.isEmpty()) {
                serverPlayer.sendOverlayMessage(Component.translatable("block.minecraft.bed.not_safe"));
                return InteractionResult.FAIL;
            }
        }

        BlockPos sleepPos = serverPlayer.blockPosition();
        serverPlayer.setAttached(ModAttachments.SLEEPING_IN_BAG, Boolean.TRUE);
        BlockState virtualBedState = Blocks.BED.pick(DyeColor.WHITE).defaultBlockState();
        AbstractBedBlock virtualBed = (AbstractBedBlock) virtualBedState.getBlock();
        var result = serverPlayer.startSleepInBed(
            virtualBed,
            virtualBedState,
            virtualBed.getBedRule(level, sleepPos),
            sleepPos
        );
        if (result.left().isPresent()) {
            serverPlayer.setAttached(ModAttachments.SLEEPING_IN_BAG, Boolean.FALSE);
            Component msg = result.left().get().message();
            if (msg != null) {
                serverPlayer.sendOverlayMessage(msg);
            }
            return InteractionResult.FAIL;
        }
        return InteractionResult.CONSUME;
    }
}
