package com.openblocks.feature.utility;

import com.mojang.serialization.MapCodec;
import com.openblocks.OpenBlocksConfig;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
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
import org.jetbrains.annotations.Nullable;

/**
 * Block Breaker triggered strictly on the rising redstone edge ({@code POWERED: false -> true}),
 * exporting drops into a rear {@link ItemStorage#SIDED}.
 */
public class BlockBreakerBlock extends DirectionalBlock {
    public static final MapCodec<BlockBreakerBlock> CODEC = simpleCodec(BlockBreakerBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public BlockBreakerBlock() {
        this(com.openblocks.core.registry.ModBlocks.blockProperties("block_breaker")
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
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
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
    protected void neighborChanged(
        BlockState state,
        Level level,
        BlockPos pos,
        Block neighborBlock,
        net.minecraft.world.level.redstone.Orientation orientation,
        boolean movedByPiston
    ) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        boolean powered = level.hasNeighborSignal(pos);
        boolean wasPowered = state.getValue(POWERED);
        if (powered != wasPowered) {
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
            if (powered && OpenBlocksConfig.isFeatureEnabled("block_breaker")) {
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
        Storage<ItemVariant> backStorage = level.isLoaded(backPos)
            ? ItemStorage.SIDED.find(level, backPos, facing)
            : null;
        Vec3 dropOrigin = Vec3.atCenterOf(backPos);

        for (ItemStack drop : drops) {
            if (drop.isEmpty()) {
                continue;
            }
            int remaining = drop.getCount();
            if (backStorage != null) {
                try (Transaction tx = Transaction.openOuter()) {
                    long inserted = backStorage.insert(ItemVariant.of(drop), drop.getCount(), tx);
                    if (inserted > 0L) {
                        tx.commit();
                        remaining -= (int) inserted;
                    }
                }
            }
            if (remaining > 0) {
                Containers.dropItemStack(level, dropOrigin.x, dropOrigin.y, dropOrigin.z, drop.copyWithCount(remaining));
            }
        }
    }
}
