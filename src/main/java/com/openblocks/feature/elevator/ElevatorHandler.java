package com.openblocks.feature.elevator;

import com.openblocks.Config;
import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModTags;
import com.openblocks.core.util.XpUtils;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.portal.TeleportTransition;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Server-authoritative Elevator validation, search, XP consumption, and teleportation logic.
 */
@EventBusSubscriber(modid = OpenBlocks.MOD_ID)
public final class ElevatorHandler {
    private static final Map<UUID, Long> LAST_TELEPORT_TICK = new ConcurrentHashMap<>();

    private ElevatorHandler() {}

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_TELEPORT_TICK.remove(event.getEntity().getUUID());
    }

    public static void clearCooldown(UUID playerId) {
        LAST_TELEPORT_TICK.remove(playerId);
    }

    public static boolean tryTeleport(ServerLevel level, Player player, Direction direction) {
        if (!Config.isFeatureEnabled("elevator")) {
            return false;
        }
        if (direction != Direction.UP && direction != Direction.DOWN) {
            return false;
        }
        if (player.isSpectator() || player.isPassenger()) {
            return false;
        }
        if (!level.isLoaded(player.blockPosition())) {
            return false;
        }

        long gameTime = level.getGameTime();
        int cooldown = Config.ELEVATOR_COOLDOWN_TICKS.get();
        Long lastTick = LAST_TELEPORT_TICK.get(player.getUUID());
        if (cooldown > 0 && lastTick != null && (gameTime - lastTick) < cooldown) {
            return false;
        }

        Optional<BlockPos> originOpt = findStandingElevator(level, player);
        if (originOpt.isEmpty()) {
            return false;
        }
        BlockPos originPos = originOpt.get();
        if (!level.isLoaded(originPos) || player.distanceToSqr(Vec3.atCenterOf(originPos)) > 64.0) {
            return false;
        }
        BlockState originState = level.getBlockState(originPos);
        DyeColor originColor = originState.getBlock() instanceof ElevatorBlock elevator ? elevator.getColor() : null;

        Optional<BlockPos> targetOpt = findTargetElevator(
            level,
            originPos,
            originColor,
            direction,
            Config.ELEVATOR_MAX_SEARCH_DISTANCE.get(),
            Config.ELEVATOR_MAX_PASS_THROUGH_BLOCKS.get(),
            Config.ELEVATOR_REQUIRE_SAME_COLOR.get()
        );
        if (targetOpt.isEmpty()) {
            return false;
        }

        int xpDrain = Config.ELEVATOR_XP_DRAIN.get();
        if (xpDrain > 0 && !player.getAbilities().instabuild) {
            if (XpUtils.getPlayerTotalXp(player) < xpDrain) {
                return false;
            }
            XpUtils.addPlayerXp(player, -xpDrain);
        }

        BlockPos targetPos = targetOpt.get();
        double destX = Config.ELEVATOR_CENTER_ON_BLOCK.get() ? targetPos.getX() + 0.5 : player.getX();
        double destY = targetPos.getY() + 1.0;
        double destZ = Config.ELEVATOR_CENTER_ON_BLOCK.get() ? targetPos.getZ() + 0.5 : player.getZ();
        Vec3 motion = player.getDeltaMovement();
        Vec3 destinationMotion = new Vec3(motion.x, 0.0, motion.z);

        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.teleport(new TeleportTransition(
                level,
                new Vec3(destX, destY, destZ),
                destinationMotion,
                serverPlayer.getYRot(),
                serverPlayer.getXRot(),
                TeleportTransition.DO_NOTHING
            ));
        } else {
            player.setPos(destX, destY, destZ);
        }

        player.fallDistance = 0.0F;
        player.setDeltaMovement(destinationMotion);

        level.playSound(null, destX, destY, destZ, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0F, 1.0F);
        LAST_TELEPORT_TICK.put(player.getUUID(), gameTime);
        return true;
    }

    public static Optional<BlockPos> findStandingElevator(Level level, Player player) {
        BlockPos onPos = player.getOnPos();
        if (level.getBlockState(onPos).is(ModTags.Blocks.ELEVATORS)) {
            return Optional.of(onPos);
        }
        BlockPos belowFeet = BlockPos.containing(player.getX(), player.getBoundingBox().minY - 0.05, player.getZ());
        if (level.getBlockState(belowFeet).is(ModTags.Blocks.ELEVATORS)) {
            return Optional.of(belowFeet);
        }
        return Optional.empty();
    }

    public static Optional<BlockPos> findTargetElevator(
        Level level,
        BlockPos originPos,
        @Nullable DyeColor originColor,
        Direction direction,
        int maxDistance,
        int maxPassThrough,
        boolean requireSameColor
    ) {
        int obstacles = 0;
        for (int step = 1; step <= maxDistance; step++) {
            BlockPos checkPos = originPos.relative(direction, step);
            if (!level.isLoaded(checkPos) || level.isOutsideBuildHeight(checkPos)) {
                break;
            }

            BlockState state = level.getBlockState(checkPos);
            if (state.is(ModTags.Blocks.ELEVATORS)) {
                boolean colorMatches = !requireSameColor
                    || originColor == null
                    || !(state.getBlock() instanceof ElevatorBlock targetElevator)
                    || targetElevator.getColor() == originColor;
                if (colorMatches && hasHeadroom(level, checkPos)) {
                    return Optional.of(checkPos);
                }
            }

            if (!state.isAir() && !state.getCollisionShape(level, checkPos).isEmpty()) {
                obstacles++;
                if (obstacles > maxPassThrough) {
                    break;
                }
            }
        }
        return Optional.empty();
    }

    public static boolean hasHeadroom(Level level, BlockPos elevatorPos) {
        BlockPos head1 = elevatorPos.above(1);
        BlockPos head2 = elevatorPos.above(2);
        return level.isLoaded(head1)
            && level.isLoaded(head2)
            && !level.isOutsideBuildHeight(head2)
            && level.getBlockState(head1).getCollisionShape(level, head1).isEmpty()
            && level.getBlockState(head2).getCollisionShape(level, head2).isEmpty();
    }
}
