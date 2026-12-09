package com.openblocks.feature.utility;

import com.openblocks.OpenBlocksConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Slime-chunk detector emitting redstone signal when placed inside a slime chunk.
 */
public class SlimalizerBlock extends Block {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public SlimalizerBlock() {
        super(com.openblocks.core.registry.ModBlocks.blockProperties("slimalizer")
            .mapColor(MapColor.COLOR_GREEN)
            .strength(1.5F, 4.0F)
            .sound(SoundType.SLIME_BLOCK));
        registerDefaultState(stateDefinition.any().setValue(POWERED, Boolean.FALSE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    public static boolean isSlimeChunk(ServerLevel level, BlockPos pos) {
        ChunkPos chunkPos = new ChunkPos(pos.getX() >> 4, pos.getZ() >> 4);
        return WorldgenRandom.seedSlimeChunk(chunkPos.x(), chunkPos.z(), level.getSeed(), 987234911L).nextInt(10) == 0;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        if (context.getLevel() instanceof ServerLevel serverLevel && OpenBlocksConfig.isFeatureEnabled("slimalizer")) {
            return defaultBlockState().setValue(POWERED, isSlimeChunk(serverLevel, context.getClickedPos()));
        }
        return defaultBlockState();
    }

    @Override
    protected InteractionResult useWithoutItem(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        BlockHitResult hitResult
    ) {
        if (!OpenBlocksConfig.isFeatureEnabled("slimalizer")) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel serverLevel) {
            boolean slime = isSlimeChunk(serverLevel, pos);
            if (state.getValue(POWERED) != slime) {
                level.setBlock(pos, state.setValue(POWERED, slime), Block.UPDATE_ALL);
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }
}
