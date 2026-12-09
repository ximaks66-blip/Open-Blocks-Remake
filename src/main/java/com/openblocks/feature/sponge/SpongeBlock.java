package com.openblocks.feature.sponge;

import com.openblocks.OpenBlocksConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/**
 * Drains all fluids and un-waterlogs blocks within a configurable cubic radius when placed or updated.
 */
public class SpongeBlock extends Block {
    public SpongeBlock() {
        super(com.openblocks.core.registry.ModBlocks.blockProperties("sponge")
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(0.6F)
            .sound(SoundType.SPONGE));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && !oldState.is(this)) {
            tryDrain(level, pos);
        }
    }

    @Override
    protected void neighborChanged(
        BlockState state,
        Level level,
        BlockPos pos,
        Block neighborBlock,
        net.minecraft.world.level.redstone.Orientation orientation,
        boolean movedByPiston
    ) {
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
        if (!level.isClientSide()) {
            tryDrain(level, pos);
        }
    }

    private void tryDrain(Level level, BlockPos pos) {
        if (!OpenBlocksConfig.isFeatureEnabled("sponge")) {
            return;
        }
        OpenBlocksConfig.ConfigData cfg = OpenBlocksConfig.getData();
        SpongeHelper.DrainResult result = SpongeHelper.drainFluids(
            level,
            pos,
            cfg.spongeRadius,
            cfg.spongeTriggerBlockUpdates
        );
        if (result.hitLava() && cfg.spongeBurnOnLava) {
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8F, 1.0F);
            level.setBlock(pos, Blocks.FIRE.defaultBlockState(), Block.UPDATE_ALL);
        } else if (result.drainedCount() > 0) {
            level.playSound(null, pos, SoundEvents.SPONGE_ABSORB, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }
}
