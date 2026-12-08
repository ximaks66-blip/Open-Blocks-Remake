package com.openblocks.feature.utility;
import com.openblocks.core.util.OpenBlocksBlockProperties;

import com.openblocks.Config;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

public class BlockBreakerBlock extends DirectionalBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public BlockBreakerBlock() {
        this(OpenBlocksBlockProperties.of()
                .mapColor(MapColor.STONE)
                .strength(2.5F, 6.0F)
                .sound(SoundType.STONE));
    }

    private BlockBreakerBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(POWERED, Boolean.FALSE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState()
                .setValue(FACING, context.getNearestLookingDirection().getOpposite())
                .setValue(POWERED, Boolean.FALSE);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
            net.minecraft.world.level.redstone.Orientation orientation, boolean movedByPiston) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        boolean powered = level.hasNeighborSignal(pos);
        boolean wasPowered = state.getValue(POWERED);
        if (powered != wasPowered) {
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
            if (powered && Config.isFeatureEnabled("block_breaker")) {
                tryBreakFrontBlock(serverLevel, pos, state.getValue(FACING));
            }
        }
    }

    private static void tryBreakFrontBlock(ServerLevel level, BlockPos pos, Direction facing) {
        BlockPos targetPos = pos.relative(facing);
        if (!level.isLoaded(targetPos)) {
            return;
        }
        BlockState targetState = level.getBlockState(targetPos);
        if (targetState.isAir() || targetState.getDestroySpeed(level, targetPos) < 0.0F) {
            return;
        }

        List<ItemStack> drops = Block.getDrops(
                targetState,
                level,
                targetPos,
                level.getBlockEntity(targetPos),
                null,
                ItemStack.EMPTY
        );
        if (!level.destroyBlock(targetPos, false)) {
            return;
        }

        BlockPos backPos = pos.relative(facing.getOpposite());
        ResourceHandler<ItemResource> backHandler = level.getCapability(Capabilities.Item.BLOCK, backPos, facing);
        Vec3 dropOrigin = Vec3.atCenterOf(backPos);
        for (ItemStack drop : drops) {
            int inserted = 0;
            if (backHandler != null) {
                try (Transaction transaction = Transaction.openRoot()) {
                    inserted = backHandler.insert(ItemResource.of(drop), drop.getCount(), transaction);
                    if (inserted > 0) {
                        transaction.commit();
                    }
                }
            }
            int remainingCount = drop.getCount() - inserted;
            ItemStack remaining = remainingCount == 0 ? ItemStack.EMPTY : drop.copyWithCount(remainingCount);
            if (!remaining.isEmpty()) {
                Containers.dropItemStack(level, dropOrigin.x, dropOrigin.y, dropOrigin.z, remaining);
            }
        }
    }
}
