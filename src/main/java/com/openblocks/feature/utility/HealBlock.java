package com.openblocks.feature.utility;

import com.openblocks.OpenBlocksConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/**
 * Creative/mapmaker utility block healing and feeding players standing on top (no crafting recipe).
 */
public class HealBlock extends Block {
    public HealBlock() {
        super(com.openblocks.core.registry.ModBlocks.blockProperties("heal_block")
            .mapColor(MapColor.COLOR_PINK)
            .strength(1.5F, 6.0F)
            .sound(SoundType.STONE)
            .lightLevel(state -> 8));
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (level.isClientSide() || !OpenBlocksConfig.isFeatureEnabled("heal_block")) {
            return;
        }
        if (entity instanceof Player player && (level.getGameTime() % 20L == 0L)) {
            if (player.getHealth() < player.getMaxHealth()) {
                player.heal(2.0F);
            }
            if (player.getFoodData().needsFood()) {
                player.getFoodData().eat(2, 0.5F);
            }
        }
    }
}
