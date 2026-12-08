package com.openblocks.feature.xp;

import com.openblocks.Config;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModTags;
import com.openblocks.core.util.XpUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Extracts any fluid tagged {@code c:experience} from behind {@link XpShowerBlock} and spawns {@link ExperienceOrb}s.
 */
public class XpShowerBlockEntity extends BlockEntity {
    public XpShowerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.XP_SHOWER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, XpShowerBlockEntity shower) {
        if (!Config.isFeatureEnabled("xp_shower") || level.hasNeighborSignal(pos)) {
            return;
        }

        int interval = Config.XP_SHOWER_INTERVAL.get();
        if (level.getGameTime() % interval != 0) {
            return;
        }

        Direction facing = state.getValue(XpShowerBlock.FACING);
        BlockPos sourcePos = pos.relative(facing.getOpposite());
        if (!level.isLoaded(sourcePos)) {
            return;
        }

        IFluidHandler source = level.getCapability(Capabilities.FluidHandler.BLOCK, sourcePos, facing);
        if (source == null) {
            return;
        }

        int maxMb = Config.XP_SHOWER_MB_PER_CYCLE.get();
        for (int tank = 0; tank < source.getTanks(); tank++) {
            FluidStack inTank = source.getFluidInTank(tank);
            if (inTank.isEmpty() || !inTank.is(ModTags.Fluids.EXPERIENCE)) {
                continue;
            }

            FluidStack request = new FluidStack(inTank.getFluidHolder(), maxMb);
            FluidStack sim = source.drain(request, IFluidHandler.FluidAction.SIMULATE);
            int xp = XpUtils.liquidToXp(sim.getAmount());
            if (xp <= 0) {
                continue;
            }

            int exactMb = XpUtils.xpToLiquid(xp);
            FluidStack drained = source.drain(
                new FluidStack(inTank.getFluidHolder(), exactMb),
                IFluidHandler.FluidAction.EXECUTE
            );
            int actualXp = XpUtils.liquidToXp(drained.getAmount());
            if (actualXp > 0) {
                ExperienceOrb orb = new ExperienceOrb(
                    level,
                    pos.getX() + 0.5,
                    pos.getY() + 0.1,
                    pos.getZ() + 0.5,
                    actualXp
                );
                orb.setDeltaMovement(0.0, -0.05, 0.0);
                level.addFreshEntity(orb);
            }
            return;
        }
    }
}
