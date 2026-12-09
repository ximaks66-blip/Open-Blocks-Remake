package com.openblocks.feature.xp;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.util.XpUtils;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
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

/**
 * Grate block that drains standing players' XP and XP orbs into a {@link FluidStorage} directly below,
 * implemented without any {@code BlockEntity} or {@code BlockEntityTicker}.
 */
public class XpDrainBlock extends Block {
    public static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);
    private static final int MAX_PLAYER_XP_PER_TICK = 4;

    public XpDrainBlock() {
        super(com.openblocks.core.registry.ModBlocks.blockProperties("xp_drain")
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
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, net.minecraft.world.entity.InsideBlockEffectApplier effectApplier, boolean isInside) {
        if (level.isClientSide() || !OpenBlocksConfig.isFeatureEnabled("xp_drain")) {
            return;
        }
        tryDrainEntity(level, pos, entity);
    }

    public static boolean tryDrainEntity(Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide() || !OpenBlocksConfig.isFeatureEnabled("xp_drain")) {
            return false;
        }
        BlockPos belowPos = pos.below();
        if (!level.isLoaded(belowPos)) {
            return false;
        }
        Storage<FluidVariant> belowStorage = FluidStorage.SIDED.find(level, belowPos, Direction.UP);
        if (belowStorage == null || !belowStorage.supportsInsertion()) {
            return false;
        }

        if (entity instanceof Player player && !player.isSpectator()) {
            return drainPlayer(level, pos, belowStorage, player);
        }
        if (entity instanceof ExperienceOrb orb && orb.isAlive()) {
            return drainOrb(belowStorage, orb);
        }
        return false;
    }

    private static boolean drainPlayer(Level level, BlockPos pos, Storage<FluidVariant> tank, Player player) {
        int playerXp = XpUtils.getPlayerTotalXp(player);
        if (playerXp <= 0) {
            return false;
        }

        int attemptXp = Math.min(MAX_PLAYER_XP_PER_TICK, playerXp);
        FluidVariant xpVariant = FluidVariant.of(ModFluids.LIQUID_XP_STILL);
        long simAccepted;
        try (Transaction sim = Transaction.openOuter()) {
            simAccepted = tank.insert(xpVariant, XpUtils.xpToDroplets(attemptXp), sim);
        }

        int acceptedXp = XpUtils.dropletsToXp(simAccepted);
        if (acceptedXp <= 0) {
            return false;
        }

        long exactDroplets = XpUtils.xpToDroplets(acceptedXp);
        long inserted;
        try (Transaction tx = Transaction.openOuter()) {
            inserted = tank.insert(xpVariant, exactDroplets, tx);
            if (XpUtils.dropletsToXp(inserted) > 0) {
                tx.commit();
            }
        }

        int actualXp = XpUtils.dropletsToXp(inserted);
        if (actualXp <= 0) {
            return false;
        }

        XpUtils.addPlayerXp(player, -actualXp);
        if (level.getGameTime() % 4 == 0) {
            float pitch = 0.5F * ((level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.7F + 1.8F);
            level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.1F, pitch);
        }
        return true;
    }

    private static boolean drainOrb(Storage<FluidVariant> tank, ExperienceOrb orb) {
        int xp = orb.getValue();
        if (xp <= 0) {
            orb.discard();
            return false;
        }
        FluidVariant xpVariant = FluidVariant.of(ModFluids.LIQUID_XP_STILL);
        long needed = XpUtils.xpToDroplets(xp);
        try (Transaction tx = Transaction.openOuter()) {
            long inserted = tank.insert(xpVariant, needed, tx);
            if (inserted == needed) {
                tx.commit();
                orb.discard();
                return true;
            }
        }
        return false;
    }
}
