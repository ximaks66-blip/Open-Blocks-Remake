package com.openblocks.feature.grave;

import com.openblocks.Config;
import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Captures player death drops at {@link EventPriority#LOWEST}, saves compressed backups,
 * and places a Grave safely without overwriting indestructible blocks or existing BlockEntities.
 */
@EventBusSubscriber(modid = OpenBlocks.MOD_ID)
public final class GraveEventHandler {
    private GraveEventHandler() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Component deathMsg = event.getSource().getLocalizedDeathMessage(player);
        handlePlayerDeathDrops(player, event.getDrops(), deathMsg);
    }

    public static Optional<BlockPos> handlePlayerDeathDrops(
        ServerPlayer player,
        Collection<ItemEntity> drops,
        @Nullable Component deathMessage
    ) {
        if (!Config.isFeatureEnabled("grave")) {
            return Optional.empty();
        }
        ServerLevel level = player.serverLevel();
        if (level.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
            return Optional.empty();
        }

        List<ItemStack> toStore = new ArrayList<>();
        for (ItemEntity itemEntity : drops) {
            ItemStack stack = itemEntity.getItem();
            if (!stack.isEmpty()) {
                toStore.add(stack.copy());
            }
        }
        for (IGraveExtraInventoryProvider provider : IGraveExtraInventoryProvider.Registry.getProviders()) {
            for (ItemStack extra : provider.collectAndClearExtraDrops(player)) {
                if (!extra.isEmpty()) {
                    toStore.add(extra);
                }
            }
        }

        if (toStore.isEmpty()) {
            return Optional.empty();
        }

        // Always persist a server-side backup before placing the grave
        InventoryBackupManager.saveBackup(player, toStore);

        Optional<BlockPos> gravePosOpt = findSafeGravePos(
            level,
            player.blockPosition(),
            Config.GRAVE_SEARCH_RADIUS.get()
        );
        if (gravePosOpt.isEmpty()) {
            // Do not delete drops if no safe grave spot exists
            return Optional.empty();
        }

        BlockPos gravePos = gravePosOpt.get();
        BlockState graveState = ModBlocks.GRAVE.get().defaultBlockState()
            .setValue(GraveBlock.FACING, player.getDirection().getOpposite());
        if (!level.setBlock(gravePos, graveState, Block.UPDATE_ALL)) {
            return Optional.empty();
        }

        if (level.getBlockEntity(gravePos) instanceof GraveBlockEntity grave) {
            grave.setDeathData(
                toStore,
                player.getGameProfile().getName(),
                player.getUUID(),
                System.currentTimeMillis(),
                deathMessage != null ? deathMessage.getString() : ""
            );
            drops.clear();
            return Optional.of(gravePos);
        }
        return Optional.empty();
    }

    public static Optional<BlockPos> findSafeGravePos(ServerLevel level, BlockPos deathPos, int radius) {
        int clampedY = Math.clamp(deathPos.getY(), level.getMinBuildHeight() + 1, level.getMaxBuildHeight() - 1);
        BlockPos start = new BlockPos(deathPos.getX(), clampedY, deathPos.getZ());

        if (isSafeToReplace(level, start)) {
            return Optional.of(start);
        }

        // Prefer moving upward from void / lava / buried spots first
        for (int dy = 1; dy <= Math.max(radius, 16); dy++) {
            BlockPos candidate = start.above(dy);
            if (!level.isOutsideBuildHeight(candidate) && isSafeToReplace(level, candidate)) {
                return Optional.of(candidate);
            }
        }

        // Spiral outward around start position
        for (int r = 1; r <= radius; r++) {
            for (int dy = 0; dy <= r; dy++) {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        BlockPos candidate = start.offset(dx, dy, dz);
                        if (isSafeToReplace(level, candidate)) {
                            return Optional.of(candidate);
                        }
                    }
                }
            }
        }
        return Optional.empty();
    }

    public static boolean isSafeToReplace(ServerLevel level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos) || !level.isLoaded(pos)) {
            return false;
        }
        if (level.getBlockEntity(pos) != null) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (state.getDestroySpeed(level, pos) < 0.0F) {
            return false;
        }
        return state.isAir() || state.canBeReplaced();
    }
}
