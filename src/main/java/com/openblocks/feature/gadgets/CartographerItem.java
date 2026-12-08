package com.openblocks.feature.gadgets;

import com.openblocks.Config;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.util.PlayerMessageUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;

public class CartographerItem extends Item {
    public static final int GRID_SIZE = 16;

    public CartographerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!Config.isFeatureEnabled("height_map")) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        int centerX = player.getBlockX();
        int centerZ = player.getBlockZ();
        int half = GRID_SIZE / 2;
        List<Integer> heights = new ArrayList<>(GRID_SIZE * GRID_SIZE);
        List<Integer> colors = new ArrayList<>(GRID_SIZE * GRID_SIZE);

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dz = -half; dz < half; dz++) {
            for (int dx = -half; dx < half; dx++) {
                int wx = centerX + dx;
                int wz = centerZ + dz;
                int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz);
                cursor.set(wx, Math.max(level.getMinY(), y - 1), wz);
                MapColor mapColor = level.getBlockState(cursor).getMapColor(level, cursor);
                heights.add(y);
                colors.add(mapColor.col);
            }
        }

        stack.set(ModDataComponents.HEIGHT_MAP_DATA.get(),
                new HeightMapData(centerX, centerZ, GRID_SIZE, heights, colors));
        level.playSound(null, player.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT,
                SoundSource.PLAYERS, 0.8F, 1.0F);
        PlayerMessageUtil.sendActionBar(player, Component.translatable("message.openblocks.cartographer.recorded"));
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipComponents,
            TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        HeightMapData data = stack.get(ModDataComponents.HEIGHT_MAP_DATA.get());
        if (data != null) {
            tooltipComponents.accept(Component.translatable(
                    "tooltip.openblocks.cartographer.recorded",
                    data.centerX(), data.centerZ())
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
