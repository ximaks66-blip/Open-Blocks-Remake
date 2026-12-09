package com.openblocks.feature.luggage;

import java.util.function.Consumer;

import net.minecraft.world.item.component.TooltipDisplay;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModEntities;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Item form of {@link LuggageEntity} preserving inventory contents and special state via {@link LuggageData}.
 */
public class LuggageItem extends Item {
    public LuggageItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!OpenBlocksConfig.isFeatureEnabled("luggage")) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        BlockPos clicked = context.getClickedPos();
        Direction face = context.getClickedFace();
        BlockPos spawnPos = level.getBlockState(clicked).getCollisionShape(level, clicked).isEmpty()
            ? clicked
            : clicked.relative(face);

        LuggageEntity luggage = ModEntities.LUGGAGE.create(serverLevel, EntitySpawnReason.SPAWN_ITEM_USE);
        if (luggage == null) {
            return InteractionResult.FAIL;
        }

        Vec3 center = Vec3.atBottomCenterOf(spawnPos);
        luggage.setPos(center.x, center.y, center.z);
        luggage.setYRot(context.getRotation());
        luggage.setXRot(0.0F);
        Player player = context.getPlayer();
        if (player != null) {
            luggage.setOwnerUuid(player.getUUID());
        }

        ItemStack stack = context.getItemInHand();
        LuggageData data = stack.get(ModDataComponents.LUGGAGE_DATA);
        if (data != null) {
            luggage.applyItemData(data);
        }

        serverLevel.addFreshEntity(luggage);
        if (player == null || !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder,
        TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        LuggageData data = stack.get(ModDataComponents.LUGGAGE_DATA);
        if (data != null && data.special()) {
            tooltipAdder.accept(
                Component.translatable("tooltip.openblocks.luggage.special").withStyle(ChatFormatting.GOLD)
            );
        }
    }
}
