package com.openblocks.feature.utility;
import com.openblocks.core.util.OpenBlocksBlockProperties;

import com.openblocks.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class RopeLadderBlock extends HorizontalDirectionalBlock {

    private static final VoxelShape NORTH_SHAPE = Block.box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0);
    private static final VoxelShape SOUTH_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0);
    private static final VoxelShape WEST_SHAPE = Block.box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    private static final VoxelShape EAST_SHAPE = Block.box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0);

    public RopeLadderBlock() {
        this(OpenBlocksBlockProperties.of()
                .mapColor(MapColor.WOOD)
                .strength(0.4F)
                .sound(SoundType.LADDER)
                .noOcclusion());
    }

    private RopeLadderBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction dir = context.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(FACING, dir);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH_SHAPE;
            case WEST -> WEST_SHAPE;
            case EAST -> EAST_SHAPE;
            default -> NORTH_SHAPE;
        };
    }

    @Override
    public boolean isLadder(BlockState state, LevelReader level, BlockPos pos, LivingEntity entity) {
        return true;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide() || !Config.isFeatureEnabled("rope_ladder") || !(placer instanceof Player player)) {
            return;
        }
        BlockPos.MutableBlockPos cursor = pos.below().mutable();
        while (cursor.getY() >= level.getMinY() && level.getBlockState(cursor).isAir()) {
            if (!player.getAbilities().instabuild) {
                if (stack.getCount() <= 1) {
                    break;
                }
                stack.shrink(1);
            } else if (cursor.getY() < pos.getY() - 32) {
                break;
            }
            level.setBlock(cursor, state, Block.UPDATE_ALL);
            cursor.move(Direction.DOWN);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(
        BlockState state,
        net.minecraft.server.level.ServerLevel level,
        BlockPos pos,
        boolean movedByPiston
    ) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        BlockPos below = pos.below();
        if (level.getBlockState(below).is(this)) {
            level.destroyBlock(below, true);
        }
    }
}
