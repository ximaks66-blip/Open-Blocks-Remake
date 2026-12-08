package com.openblocks.feature.grave;

import com.openblocks.OpenBlocksConfig;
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
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Intercepts player equipment drops via {@code PlayerDropEquipmentMixin}, writes compressed backups,
 * and places a Grave safely without overwriting indestructible blocks or existing BlockEntities.
 */
public final class GraveEventHandler {
    private GraveEventHandler() {}

    /**
     * Called at {@code HEAD} of {@link net.minecraft.world.entity.player.Player#dropEquipment()}.
     *
     * @return {@code true} if items were safely moved into a placed Grave (cancelling vanilla drop scatter).
     */
    public static boolean handlePlayerDropEquipment(ServerPlayer player) {
        if (!OpenBlocksConfig.isFeatureEnabled("grave")) {
            return false;
        }
        ServerLevel level = player.serverLevel();
        if (level.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
            return false;
        }

        Inventory inv = player.getInventory();
        List<ItemStack> toStore = new ArrayList<>();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && !EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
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
            return false;
        }

        InventoryBackupManager.saveBackup(player, toStore);

        Optional<BlockPos> gravePosOpt = findSafeGravePos(
            level,
            player.blockPosition(),
            OpenBlocksConfig.getData().graveSearchRadius
        );
        if (gravePosOpt.isEmpty()) {
            return false;
        }

        BlockPos gravePos = gravePosOpt.get();
        BlockState graveState = ModBlocks.GRAVE.defaultBlockState()
            .setValue(GraveBlock.FACING, player.getDirection().getOpposite());
        if (!level.setBlock(gravePos, graveState, Block.UPDATE_ALL)) {
            return false;
        }

        if (level.getBlockEntity(gravePos) instanceof GraveBlockEntity grave) {
            grave.setDeathData(
                toStore,
                player.getGameProfile().getName(),
                player.getUUID(),
                System.currentTimeMillis(),
                player.getCombatTracker().getDeathMessage().getString()
            );
            inv.clearContent();
            return true;
        }
        return false;
    }

    /**
     * Direct drop-collection helper for unit/GameTest verification.
     */
    public static Optional<BlockPos> handlePlayerDeathDrops(
        ServerPlayer player,
        Collection<ItemEntity> drops,
        @Nullable Component deathMessage
    ) {
        if (!OpenBlocksConfig.isFeatureEnabled("grave")) {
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

        InventoryBackupManager.saveBackup(player, toStore);

        Optional<BlockPos> gravePosOpt = findSafeGravePos(
            level,
            player.blockPosition(),
            OpenBlocksConfig.getData().graveSearchRadius
        );
        if (gravePosOpt.isEmpty()) {
            return Optional.empty();
        }

        BlockPos gravePos = gravePosOpt.get();
        BlockState graveState = ModBlocks.GRAVE.defaultBlockState()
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

        for (int dy = 1; dy <= Math.max(radius, 16); dy++) {
            BlockPos candidate = start.above(dy);
            if (!level.isOutsideBuildHeight(candidate) && isSafeToReplace(level, candidate)) {
                return Optional.of(candidate);
            }
        }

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
