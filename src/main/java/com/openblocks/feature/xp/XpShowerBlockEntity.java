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
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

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

        ResourceHandler<FluidResource> source = level.getCapability(Capabilities.Fluid.BLOCK, sourcePos, facing);
        if (source == null) {
            return;
        }

        int maxMb = Config.XP_SHOWER_MB_PER_CYCLE.get();
        for (int tank = 0; tank < source.size(); tank++) {
            FluidResource resource = source.getResource(tank);
            if (resource.isEmpty() || !resource.toStack(1).is(ModTags.Fluids.EXPERIENCE)) {
                continue;
            }

            int simulatedAmount;
            try (Transaction simulation = Transaction.openRoot()) {
                simulatedAmount = source.extract(tank, resource, maxMb, simulation);
            }
            int xp = XpUtils.liquidToXp(simulatedAmount);
            if (xp <= 0) {
                continue;
            }

            int exactMb = XpUtils.xpToLiquid(xp);
            int drained;
            try (Transaction transaction = Transaction.openRoot()) {
                drained = source.extract(tank, resource, exactMb, transaction);
                if (drained == exactMb) {
                    transaction.commit();
                }
            }
            int actualXp = XpUtils.liquidToXp(drained);
            if (drained == exactMb && actualXp > 0) {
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
