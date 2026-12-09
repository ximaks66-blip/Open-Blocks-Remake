package com.openblocks.feature.utility;

import com.mojang.serialization.MapCodec;
import com.openblocks.OpenBlocksConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Redstone Target outputting signal strength 1–15 proportional to projectile hit accuracy.
 */
public class TargetBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<TargetBlock> CODEC = simpleCodec(TargetBlock::new);
    public static final IntegerProperty POWER = BlockStateProperties.POWER;

    public TargetBlock() {
        this(com.openblocks.core.registry.ModBlocks.blockProperties("target")
            .mapColor(MapColor.METAL)
            .strength(1.5F, 4.0F)
            .sound(SoundType.METAL));
    }

    private TargetBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
            .setValue(FACING, Direction.NORTH)
            .setValue(POWER, 0));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWER);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        if (level.isClientSide() || !OpenBlocksConfig.isFeatureEnabled("target")) {
            return;
        }
        int power = computeAccuracyPower(hit);
        BlockPos pos = hit.getBlockPos();
        if (state.getValue(POWER) != power) {
            level.setBlock(pos, state.setValue(POWER, power), Block.UPDATE_ALL);
        }
        level.scheduleTick(pos, this, 20);
        level.playSound(null, pos, SoundEvents.ARROW_HIT, SoundSource.BLOCKS, 0.8F, 1.0F);
    }

    public static int computeAccuracyPower(BlockHitResult hit) {
        Direction dir = hit.getDirection();
        Vec3 loc = hit.getLocation();
        double u = Math.abs(Mth.frac(loc.x) - 0.5);
        double v = Math.abs(Mth.frac(loc.y) - 0.5);
        double w = Math.abs(Mth.frac(loc.z) - 0.5);
        double distFromCenter = switch (dir.getAxis()) {
            case X -> Math.max(v, w);
            case Y -> Math.max(u, w);
            case Z -> Math.max(u, v);
        };
        return Math.max(1, Mth.ceil(15.0 * Mth.clamp(1.0 - distFromCenter * 2.0, 0.0, 1.0)));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(POWER) != 0) {
            level.setBlock(pos, state.setValue(POWER, 0), Block.UPDATE_ALL);
        }
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(POWER);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }
}
