package com.openblocks.feature.xp;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModTags;
import com.openblocks.core.util.XpUtils;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Extracts any fluid tagged {@code c:experience} from behind {@link XpShowerBlock} and spawns {@link ExperienceOrb}s.
 */
public class XpShowerBlockEntity extends BlockEntity {
    public XpShowerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.XP_SHOWER, pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, XpShowerBlockEntity shower) {
        if (!OpenBlocksConfig.isFeatureEnabled("xp_shower") || level.hasNeighborSignal(pos)) {
            return;
        }

        OpenBlocksConfig.ConfigData cfg = OpenBlocksConfig.getData();
        int interval = Math.max(1, cfg.xpShowerInterval);
        if (level.getGameTime() % interval != 0) {
            return;
        }

        Direction facing = state.getValue(XpShowerBlock.FACING);
        BlockPos sourcePos = pos.relative(facing.getOpposite());
        if (!level.isLoaded(sourcePos)) {
            return;
        }

        Storage<FluidVariant> source = FluidStorage.SIDED.find(level, sourcePos, facing);
        if (source == null || !source.supportsExtraction()) {
            return;
        }

        long maxDroplets = Math.max(XpUtils.XP_TO_DROPLETS_RATIO, XpUtils.mbToDroplets(cfg.xpShowerMbPerCycle));
        for (StorageView<FluidVariant> view : source) {
            FluidVariant variant = view.getResource();
            if (variant.isBlank() || view.getAmount() < XpUtils.XP_TO_DROPLETS_RATIO) {
                continue;
            }
            if (!BuiltInRegistries.FLUID.wrapAsHolder(variant.getFluid()).is(ModTags.Fluids.EXPERIENCE)) {
                continue;
            }

            long simExtracted;
            try (Transaction sim = Transaction.openOuter()) {
                simExtracted = source.extract(variant, maxDroplets, sim);
            }

            int xp = XpUtils.dropletsToXp(simExtracted);
            if (xp <= 0) {
                continue;
            }

            long exactDroplets = XpUtils.xpToDroplets(xp);
            long extracted;
            try (Transaction tx = Transaction.openOuter()) {
                extracted = source.extract(variant, exactDroplets, tx);
                if (XpUtils.dropletsToXp(extracted) > 0) {
                    tx.commit();
                }
            }

            int actualXp = XpUtils.dropletsToXp(extracted);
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
