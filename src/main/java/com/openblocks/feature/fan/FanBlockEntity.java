package com.openblocks.feature.fan;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlockEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Server-side airflow simulation for {@link FanBlock}.
 */
public class FanBlockEntity extends BlockEntity {
    public FanBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FAN, pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FanBlockEntity blockEntity) {
        if (!OpenBlocksConfig.isFeatureEnabled("fan") || !state.getValue(FanBlock.POWERED)) {
            return;
        }

        int signal = level.getBestNeighborSignal(pos);
        if (signal <= 0) {
            return;
        }

        OpenBlocksConfig.ConfigData cfg = OpenBlocksConfig.getData();
        Direction facing = state.getValue(FanBlock.FACING);
        double maxRange = FanMath.computeScaledRange(cfg.fanMaxRange, signal);
        double effectiveRange = computeEffectiveRange(level, pos, facing, maxRange);
        if (effectiveRange <= 0.05) {
            return;
        }

        AABB searchBox = buildAirflowBox(pos, facing, effectiveRange);
        List<Entity> entities = level.getEntitiesOfClass(Entity.class, searchBox);
        if (entities.isEmpty()) {
            return;
        }

        double maxForce = FanMath.computeScaledForce(cfg.fanForce, signal);
        for (Entity entity : entities) {
            if (entity instanceof Player player
                && (player.isSpectator() || player.getAbilities().flying || player.isShiftKeyDown())) {
                continue;
            }

            double distance = Math.max(
                0.0,
                (entity.getX() - (pos.getX() + 0.5)) * facing.getStepX()
                    + (entity.getZ() - (pos.getZ() + 0.5)) * facing.getStepZ()
                    - 0.5
            );
            double force = FanMath.computePushForce(distance, effectiveRange, maxForce);
            if (force <= 0.0) {
                continue;
            }

            Vec3 motion = entity.getDeltaMovement();
            entity.setDeltaMovement(
                motion.x + facing.getStepX() * force,
                motion.y,
                motion.z + facing.getStepZ() * force
            );
            entity.syncVelocity = true;
        }
    }

    public static double computeEffectiveRange(Level level, BlockPos pos, Direction facing, double maxRange) {
        int steps = (int) Math.ceil(maxRange);
        for (int i = 1; i <= steps; i++) {
            BlockPos checkPos = pos.relative(facing, i);
            if (!level.isLoaded(checkPos) || level.isOutsideBuildHeight(checkPos)) {
                return Math.max(0.0, i - 1.0);
            }
            BlockState checkState = level.getBlockState(checkPos);
            if (checkState.isCollisionShapeFullBlock(level, checkPos)) {
                return Math.max(0.0, i - 1.0);
            }
        }
        return maxRange;
    }

    private static AABB buildAirflowBox(BlockPos pos, Direction facing, double range) {
        double minX = pos.getX() - 0.2;
        double maxX = pos.getX() + 1.2;
        double minY = pos.getY() - 0.25;
        double maxY = pos.getY() + 1.5;
        double minZ = pos.getZ() - 0.2;
        double maxZ = pos.getZ() + 1.2;

        switch (facing) {
            case EAST -> {
                minX = pos.getX() + 1.0;
                maxX = pos.getX() + 1.0 + range;
            }
            case WEST -> {
                minX = pos.getX() - range;
                maxX = pos.getX();
            }
            case SOUTH -> {
                minZ = pos.getZ() + 1.0;
                maxZ = pos.getZ() + 1.0 + range;
            }
            case NORTH -> {
                minZ = pos.getZ() - range;
                maxZ = pos.getZ();
            }
            default -> {}
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }
}
