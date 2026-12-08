package com.openblocks.feature.xp;

import com.openblocks.Config;
import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.util.XpUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Grate block that drains standing players' XP and XP orbs into a fluid container directly below,
 * implemented without any {@code BlockEntity} or {@code BlockEntityTicker}.
 */
public class XpDrainBlock extends Block {
    public static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);
    private static final int MAX_PLAYER_XP_PER_TICK = 4;

    public XpDrainBlock() {
        super(Properties.of()
            .mapColor(MapColor.METAL)
            .strength(1.5F)
            .sound(SoundType.METAL)
            .noOcclusion()
            .requiresCorrectToolForDrops());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !Config.isFeatureEnabled("xp_drain")) {
            return;
        }
        tryDrainEntity(level, pos, entity);
    }

    public static boolean tryDrainEntity(Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !Config.isFeatureEnabled("xp_drain")) {
            return false;
        }
        BlockPos belowPos = pos.below();
        if (!level.isLoaded(belowPos)) {
            return false;
        }
        IFluidHandler belowHandler = level.getCapability(Capabilities.FluidHandler.BLOCK, belowPos, Direction.UP);
        if (belowHandler == null) {
            return false;
        }

        if (entity instanceof Player player && !player.isSpectator()) {
            return drainPlayer(level, pos, belowHandler, player);
        }
        if (entity instanceof ExperienceOrb orb && orb.isAlive()) {
            return drainOrb(belowHandler, orb);
        }
        return false;
    }

    private static boolean drainPlayer(Level level, BlockPos pos, IFluidHandler tank, Player player) {
        int playerXp = XpUtils.getPlayerTotalXp(player);
        if (playerXp <= 0) {
            return false;
        }

        int attemptXp = Math.min(MAX_PLAYER_XP_PER_TICK, playerXp);
        FluidStack simStack = new FluidStack(ModFluids.LIQUID_XP_SOURCE.get(), XpUtils.xpToLiquid(attemptXp));
        int acceptedMb = tank.fill(simStack, IFluidHandler.FluidAction.SIMULATE);
        int acceptedXp = XpUtils.liquidToXp(acceptedMb);
        if (acceptedXp <= 0) {
            return false;
        }

        int exactMb = XpUtils.xpToLiquid(acceptedXp);
        int filled = tank.fill(
            new FluidStack(ModFluids.LIQUID_XP_SOURCE.get(), exactMb),
            IFluidHandler.FluidAction.EXECUTE
        );
        int actualXp = XpUtils.liquidToXp(filled);
        if (actualXp <= 0) {
            return false;
        }

        XpUtils.addPlayerXp(player, -actualXp);
        if (level.getGameTime() % 4 == 0) {
            float pitch = 0.5F * ((level.random.nextFloat() - level.random.nextFloat()) * 0.7F + 1.8F);
            level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.1F, pitch);
        }
        return true;
    }

    private static boolean drainOrb(IFluidHandler tank, ExperienceOrb orb) {
        int xp = orb.getValue();
        if (xp <= 0) {
            orb.discard();
            return false;
        }
        FluidStack stack = new FluidStack(ModFluids.LIQUID_XP_SOURCE.get(), XpUtils.xpToLiquid(xp));
        if (tank.fill(stack, IFluidHandler.FluidAction.SIMULATE) == stack.getAmount()) {
            tank.fill(stack, IFluidHandler.FluidAction.EXECUTE);
            orb.discard();
            return true;
        }
        return false;
    }
}
