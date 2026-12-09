package com.openblocks.feature.sponge;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Shared fluid-draining helper for {@link SpongeBlock} and {@link SpongeOnAStickItem}.
 */
public final class SpongeHelper {
    private static final ThreadLocal<Boolean> DRAINING = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private SpongeHelper() {}

    public record DrainResult(int drainedCount, boolean hitLava) {}

    public static DrainResult drainFluids(Level level, BlockPos origin, int radius, boolean triggerBlockUpdates) {
        if (level.isClientSide() || Boolean.TRUE.equals(DRAINING.get())) {
            return new DrainResult(0, false);
        }

        DRAINING.set(Boolean.TRUE);
        try {
            int flags = triggerBlockUpdates ? Block.UPDATE_ALL : Block.UPDATE_CLIENTS;
            int drained = 0;
            boolean hitLava = false;

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        BlockPos pos = origin.offset(dx, dy, dz);
                        if (!level.isLoaded(pos) || level.isOutsideBuildHeight(pos)) {
                            continue;
                        }
                        if (level.getBlockEntity(pos) != null) {
                            continue;
                        }

                        BlockState state = level.getBlockState(pos);
                        if (state.hasProperty(BlockStateProperties.WATERLOGGED)
                            && state.getValue(BlockStateProperties.WATERLOGGED)) {
                            level.setBlock(pos, state.setValue(BlockStateProperties.WATERLOGGED, false), flags);
                            drained++;
                        } else if (state.getBlock() instanceof LiquidBlock
                            || (!state.getFluidState().isEmpty() && state.canBeReplaced())) {
                            if (state.getFluidState().is(FluidTags.LAVA)) {
                                hitLava = true;
                            }
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), flags);
                            drained++;
                        }
                    }
                }
            }
            return new DrainResult(drained, hitLava);
        } finally {
            DRAINING.set(Boolean.FALSE);
        }
    }
}
