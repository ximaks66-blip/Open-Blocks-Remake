package com.openblocks.gametest;

import com.openblocks.core.registry.ModAttachments;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModEntities;
import com.openblocks.core.registry.ModItems;
import com.openblocks.feature.devnull.DevNullData;
import com.openblocks.feature.glider.GliderHandler;
import com.openblocks.feature.grave.GraveBlockEntity;
import com.openblocks.feature.grave.GraveEventHandler;
import com.openblocks.feature.grave.InventoryBackupManager;
import com.openblocks.feature.luggage.LuggageData;
import com.openblocks.feature.luggage.LuggageEntity;
import com.openblocks.feature.sleepingbag.SleepingBagEvents;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Stage 3 Fabric GameTests validating Grave (plus Mixin + backups + /ob_inventory),
 * Hang Glider, Luggage, Sleeping Bag (Zero-Mixin EntitySleepEvents), and Dev Null (plus Mixin).
 */
@SuppressWarnings("UnstableApiUsage")
public class Stage3GameTests extends GameTestBase {
    private static final String ARENA = "openblocks:empty_arena";

    @GameTest(structure = ARENA)
    @SuppressWarnings("deprecation")
    public void graveSpawnsProtectsChestKeepInventoryBackupAndRestore(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        BlockPos chestRel = new BlockPos(4, 2, 4);
        BlockPos chestAbs = helper.absolutePos(chestRel);
        helper.setBlock(new BlockPos(4, 1, 4), Blocks.STONE);
        helper.setBlock(chestRel, Blocks.CHEST);

        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        boolean origKeepInv = level.getGameRules().get(GameRules.KEEP_INVENTORY);

        try {
            player.teleportTo(chestAbs.getX() + 0.5, chestAbs.getY(), chestAbs.getZ() + 0.5);
            player.getInventory().clearContent();

            List<ItemEntity> drops = new ArrayList<>();
            drops.add(new ItemEntity(level, chestAbs.getX(), chestAbs.getY(), chestAbs.getZ(), new ItemStack(Items.DIAMOND, 5)));

            // 1) keepInventory = true must NOT place a grave
            level.getGameRules().set(GameRules.KEEP_INVENTORY, true, server);
            Optional<BlockPos> skipped = GraveEventHandler.handlePlayerDeathDrops(player, drops, Component.literal("test"));
            helper.assertTrue(skipped.isEmpty(), "Grave must not spawn when keepInventory is true");
            helper.assertTrue(drops.size() == 1, "Drops must remain intact when keepInventory is true");

            // 2) keepInventory = false must place Grave without overwriting the Chest
            level.getGameRules().set(GameRules.KEEP_INVENTORY, false, server);
            Optional<BlockPos> placedOpt = GraveEventHandler.handlePlayerDeathDrops(player, drops, Component.literal("test"));
            helper.assertTrue(placedOpt.isPresent(), "Grave must spawn when keepInventory is false");
            BlockPos graveAbs = placedOpt.get();
            helper.assertFalse(graveAbs.equals(chestAbs), "Grave must NEVER overwrite an existing Chest BlockEntity");
            helper.assertBlockPresent(Blocks.CHEST, chestRel);
            helper.assertTrue(level.getBlockState(graveAbs).is(ModBlocks.GRAVE), "Grave block must exist at safe pos");
            helper.assertTrue(drops.isEmpty(), "Drops should be cleared into Grave");

            if (level.getBlockEntity(graveAbs) instanceof GraveBlockEntity grave) {
                helper.assertTrue(
                    grave.getItems().size() == 1 && grave.getItems().getFirst().getCount() == 5,
                    "Grave must store the 5 diamonds"
                );
            } else {
                helper.fail("Missing GraveBlockEntity at " + graveAbs);
            }

            // 3) Backup file created + restore via InventoryBackupManager & /ob_inventory command
            List<Path> backups = InventoryBackupManager.listBackups(server, player.getUUID());
            helper.assertTrue(!backups.isEmpty() && Files.exists(backups.getFirst()), "Backup NBT file must exist");

            player.getInventory().clearContent();
            int restored = InventoryBackupManager.restoreBackup(player, null);
            helper.assertTrue(restored == 1, "Backup restore must restore 1 stack");
            helper.assertTrue(player.getInventory().countItem(Items.DIAMOND) == 5, "Player should receive 5 diamonds");
        } finally {
            level.getGameRules().set(GameRules.KEEP_INVENTORY, origKeepInv, server);
            server.getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    public void luggageCollectsItemsExpandsOnLightningAndPacksIntoItem(GameTestHelper helper) {
        for (int x = 2; x <= 6; x++) {
            for (int z = 2; z <= 6; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        ServerLevel level = helper.getLevel();
        LuggageEntity luggage = ModEntities.LUGGAGE.create(level, EntitySpawnReason.COMMAND);
        helper.assertTrue(luggage != null, "LuggageEntity should instantiate");
        Vec3 pos = helper.absoluteVec(new Vec3(4.5, 2.0, 4.5));
        luggage.teleportTo(pos.x, pos.y, pos.z);
        level.addFreshEntity(luggage);

        ItemEntity drop = new ItemEntity(level, pos.x, pos.y, pos.z, new ItemStack(Items.EMERALD, 3));
        drop.setNoPickUpDelay();
        level.addFreshEntity(drop);

        boolean picked = luggage.tryPickupItem(drop);
        helper.assertTrue(picked, "Luggage must pick up nearby ItemEntity");
        helper.assertTrue(luggage.getInventorySize() == LuggageEntity.NORMAL_SLOTS, "Normal Luggage has 27 slots");

        // Lightning strike expands Luggage to 54 slots
        LightningBolt bolt = (LightningBolt) BuiltInRegistries.ENTITY_TYPE
            .getValue(Identifier.parse("minecraft:lightning_bolt")).create(level, EntitySpawnReason.EVENT);
        helper.assertTrue(bolt != null, "LightningBolt should instantiate");
        luggage.thunderHit(level, bolt);
        helper.assertTrue(luggage.isSpecial(), "Luggage struck by lightning must become special");
        helper.assertTrue(luggage.getInventorySize() == LuggageEntity.SPECIAL_SLOTS, "Special Luggage has 54 slots");

        // Store item in slot 30 (>27) and round-trip through LuggageItem
        luggage.getInventory().setItem(30, new ItemStack(Items.GOLD_INGOT, 2));
        ItemStack packed = luggage.toItemStack();
        LuggageData data = packed.get(ModDataComponents.LUGGAGE_DATA);
        helper.assertTrue(data != null && data.special(), "Packed LuggageItem must persist special=true in LuggageData");
        luggage.discard();

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, packed);
        BlockPos floorAbs = helper.absolutePos(new BlockPos(4, 1, 4));
        UseOnContext useCtx = new UseOnContext(
            level,
            player,
            InteractionHand.MAIN_HAND,
            packed,
            new BlockHitResult(Vec3.atCenterOf(floorAbs), Direction.UP, floorAbs, false)
        );
        packed.useOn(useCtx);

        List<LuggageEntity> respawned = level.getEntitiesOfClass(
            LuggageEntity.class,
            new AABB(helper.absolutePos(new BlockPos(4, 1, 4))).inflate(4.0)
        );
        helper.assertTrue(respawned.size() == 1, "LuggageItem#useOn must spawn 1 LuggageEntity");
        LuggageEntity restored = respawned.getFirst();
        helper.assertTrue(restored.isSpecial(), "Restored LuggageEntity must retain special=true");
        helper.assertTrue(
            restored.getInventory().getItem(0).is(Items.EMERALD) && restored.getInventory().getItem(0).getCount() == 3,
            "Restored Luggage must retain 3 emeralds in slot 0"
        );
        helper.assertTrue(
            restored.getInventory().getItem(30).is(Items.GOLD_INGOT) && restored.getInventory().getItem(30).getCount() == 2,
            "Restored Special Luggage must retain 2 gold ingots in slot 30"
        );
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    public void devNullVoidsOverflowViaMixinAndPlacesBlock(GameTestHelper helper) {
        helper.setBlock(new BlockPos(4, 1, 4), Blocks.STONE);
        ServerLevel level = helper.getLevel();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 posVec = helper.absoluteVec(new Vec3(4.5, 2.0, 4.5));
        player.setPos(posVec.x, posVec.y, posVec.z);

        ItemStack devNull = new ItemStack(ModItems.DEV_NULL);
        devNull.set(ModDataComponents.DEV_NULL_DATA, DevNullData.of(new ItemStack(Items.COBBLESTONE, 60)));
        player.setItemInHand(InteractionHand.MAIN_HAND, devNull);

        ItemEntity cobbleDrop = new ItemEntity(level, posVec.x, posVec.y, posVec.z, new ItemStack(Items.COBBLESTONE, 20));
        cobbleDrop.setNoPickUpDelay();
        level.addFreshEntity(cobbleDrop);

        // Exercises ItemEntityPickupMixin -> DevNullEventHandler.handlePickup
        cobbleDrop.playerTouch(player);
        helper.assertTrue(cobbleDrop.isRemoved(), "Excess cobble entity must be voided/discarded by ItemEntityPickupMixin");

        DevNullData updated = devNull.get(ModDataComponents.DEV_NULL_DATA);
        helper.assertTrue(updated != null && updated.getStoredStack().getCount() == 64, "DevNull must fill to 64");
        helper.assertTrue(player.getInventory().countItem(Items.COBBLESTONE) == 0, "Overflow must not enter player inventory");

        BlockPos stoneAbs = helper.absolutePos(new BlockPos(4, 1, 4));
        UseOnContext placeCtx = new UseOnContext(
            level,
            player,
            InteractionHand.MAIN_HAND,
            devNull,
            new BlockHitResult(Vec3.atCenterOf(stoneAbs), Direction.UP, stoneAbs, false)
        );
        devNull.useOn(placeCtx);

        helper.assertBlockPresent(Blocks.COBBLESTONE, new BlockPos(4, 2, 4));
        DevNullData afterPlace = devNull.get(ModDataComponents.DEV_NULL_DATA);
        helper.assertTrue(
            afterPlace != null && afterPlace.getStoredStack().getCount() == 63,
            "Placing from Dev Null must decrement internal stack to 63"
        );
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    @SuppressWarnings("deprecation")
    public void hangGliderTogglesAndAutoFoldsOnGround(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.HANG_GLIDER));
            player.setOnGround(false);

            helper.assertFalse(GliderHandler.isDeployed(player), "Glider should start folded");
            GliderHandler.toggleGlider(player);
            helper.assertTrue(GliderHandler.isDeployed(player), "Glider should deploy on toggle");

            // While airborne and holding glider, tickPlayer keeps it deployed and applies glide
            GliderHandler.tickPlayer(player);
            helper.assertTrue(GliderHandler.isDeployed(player), "Glider must remain deployed while airborne");

            // Landing on ground must auto-fold the glider
            player.setOnGround(true);
            GliderHandler.tickPlayer(player);
            helper.assertFalse(GliderHandler.isDeployed(player), "Glider must auto-fold when landing on ground");
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    @SuppressWarnings("deprecation")
    public void sleepingBagSleepsWithoutOverwritingSpawnPoint(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        long origTime = level.getOverworldClockTime();
        try {
            helper.setBlock(new BlockPos(4, 1, 4), Blocks.STONE);
            BlockPos bagPos = helper.absolutePos(new BlockPos(4, 2, 4));
            player.teleportTo(bagPos.getX() + 0.5, bagPos.getY(), bagPos.getZ() + 0.5);
            player.setOnGround(true);

            BlockPos homeBed = new BlockPos(10, 64, 10);
            player.setRespawnPosition(new ServerPlayer.RespawnConfig(LevelData.RespawnData.of(Level.OVERWORLD, homeBed, 0.0F, 0.0F), true), false);
            helper.assertTrue(homeBed.equals(player.getRespawnConfig().respawnData().pos()), "Initial spawn point should be homeBed");

            level.clockManager().setTotalTicks(level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD), 18000L);
            level.updateSkyBrightness();
            player.setAttached(ModAttachments.SLEEPING_IN_BAG, Boolean.TRUE);
            helper.assertTrue(SleepingBagEvents.isSleepingInBag(player), "SLEEPING_IN_BAG attachment must be active");
            helper.assertFalse(
                EntitySleepEvents.ALLOW_SETTING_SPAWN.invoker().allowSettingSpawn(player, bagPos),
                "ALLOW_SETTING_SPAWN must return false while sleeping in Sleeping Bag"
            );

            boolean sleepStarted = startSleepingInVirtualBed(player, level, bagPos);
            helper.assertTrue(
                sleepStarted && player.isSleeping(),
                "Player should sleep in Sleeping Bag"
            );
            helper.assertTrue(
                homeBed.equals(player.getRespawnConfig().respawnData().pos()),
                "Sleeping in Sleeping Bag must NOT overwrite existing bed spawn point"
            );

            player.stopSleepInBed(true, true);
            helper.assertFalse(SleepingBagEvents.isSleepingInBag(player), "Waking up must reset SLEEPING_IN_BAG");
        } finally {
            level.clockManager().setTotalTicks(level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD), origTime);
            level.updateSkyBrightness();
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }
}
