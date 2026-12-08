package com.openblocks.gametest;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModAttachments;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModEntities;
import com.openblocks.core.registry.ModItems;
import com.openblocks.feature.devnull.DevNullData;
import com.openblocks.feature.devnull.DevNullEventHandler;
import com.openblocks.feature.glider.GliderHandler;
import com.openblocks.feature.grave.GraveBlockEntity;
import com.openblocks.feature.grave.GraveEventHandler;
import com.openblocks.feature.grave.InventoryBackupManager;
import com.openblocks.feature.luggage.LuggageData;
import com.openblocks.feature.luggage.LuggageEntity;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(OpenBlocks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class Stage3GameTests {
    private Stage3GameTests() {}

    @GameTest(template = "empty_arena")
    @SuppressWarnings("deprecation")
    public static void graveSpawnsProtectsChestKeepInventoryBackupAndRestore(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        BlockPos chestRel = new BlockPos(4, 2, 4);
        BlockPos chestAbs = helper.absolutePos(chestRel);
        helper.setBlock(new BlockPos(4, 1, 4), Blocks.STONE);
        helper.setBlock(chestRel, Blocks.CHEST);

        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameRules.BooleanValue keepInvRule = level.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY);
        boolean origKeepInv = keepInvRule.get();

        try {
            player.moveTo(chestAbs.getX() + 0.5, chestAbs.getY(), chestAbs.getZ() + 0.5);
            player.getInventory().clearContent();

            List<ItemEntity> drops = new ArrayList<>();
            drops.add(new ItemEntity(level, chestAbs.getX(), chestAbs.getY(), chestAbs.getZ(), new ItemStack(Items.DIAMOND, 5)));

            // 1) keepInventory = true must NOT place a grave
            keepInvRule.set(true, server);
            Optional<BlockPos> skipped = GraveEventHandler.handlePlayerDeathDrops(player, drops, Component.literal("test"));
            helper.assertTrue(skipped.isEmpty(), "Grave must not spawn when keepInventory is true");
            helper.assertTrue(drops.size() == 1, "Drops must remain intact when keepInventory is true");

            // 2) keepInventory = false must place Grave without overwriting the Chest
            keepInvRule.set(false, server);
            Optional<BlockPos> placedOpt = GraveEventHandler.handlePlayerDeathDrops(player, drops, Component.literal("test"));
            helper.assertTrue(placedOpt.isPresent(), "Grave must spawn when keepInventory is false");
            BlockPos graveAbs = placedOpt.get();
            helper.assertFalse(graveAbs.equals(chestAbs), "Grave must NEVER overwrite an existing Chest BlockEntity");
            helper.assertBlockPresent(Blocks.CHEST, chestRel);
            helper.assertTrue(level.getBlockState(graveAbs).is(ModBlocks.GRAVE.get()), "Grave block must exist at safe pos");
            helper.assertTrue(drops.isEmpty(), "Drops should be cleared into Grave");

            if (level.getBlockEntity(graveAbs) instanceof GraveBlockEntity grave) {
                helper.assertTrue(
                    grave.getItems().size() == 1 && grave.getItems().getFirst().getCount() == 5,
                    "Grave must store the 5 diamonds"
                );
            } else {
                helper.fail("Missing GraveBlockEntity at " + graveAbs);
            }

            // 3) Backup file created + /ob_inventory restore works
            List<Path> backups = InventoryBackupManager.listBackups(server, player.getUUID());
            helper.assertFalse(backups.isEmpty(), "Compressed NBT backup file must be created");
            helper.assertTrue(Files.exists(backups.getFirst()), "Backup file must exist on disk");

            player.getInventory().clearContent();
            server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack(),
                "ob_inventory restore " + player.getGameProfile().getName()
            );
            int restoredDiamonds = player.getInventory().countItem(Items.DIAMOND);
            helper.assertTrue(restoredDiamonds == 5, "Expected 5 diamonds restored via /ob_inventory, got " + restoredDiamonds);
        } finally {
            keepInvRule.set(origKeepInv, server);
            server.getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = "empty_arena")
    public static void luggageCollectsItemsExpandsOnSpecialAndPersists(GameTestHelper helper) {
        for (int x = 2; x <= 6; x++) {
            for (int z = 2; z <= 6; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        ServerLevel level = helper.getLevel();
        LuggageEntity luggage = ModEntities.LUGGAGE.get().create(level);
        helper.assertTrue(luggage != null, "LuggageEntity must instantiate");
        Vec3 spawnVec = helper.absoluteVec(new Vec3(4.5, 2.0, 4.5));
        luggage.moveTo(spawnVec.x, spawnVec.y, spawnVec.z);
        level.addFreshEntity(luggage);

        ItemEntity emeraldDrop = new ItemEntity(level, spawnVec.x, spawnVec.y, spawnVec.z, new ItemStack(Items.EMERALD, 3));
        emeraldDrop.setNoPickUpDelay();
        level.addFreshEntity(emeraldDrop);

        helper.assertTrue(luggage.tryPickupItem(emeraldDrop), "Luggage should pick up ItemEntity");
        helper.assertTrue(emeraldDrop.isRemoved(), "Picked ItemEntity should be discarded");

        // Expand via lightning / special state
        luggage.setSpecial(true);
        helper.assertTrue(luggage.getInventorySize() == LuggageEntity.SPECIAL_SLOTS, "Special Luggage must have 54 slots");
        luggage.getInventory().setStackInSlot(30, new ItemStack(Items.GOLD_INGOT, 2));

        // Pack into LuggageItem and verify DataComponent persistence
        ItemStack packed = luggage.toItemStack();
        LuggageData data = packed.get(ModDataComponents.LUGGAGE_DATA.get());
        helper.assertTrue(data != null && data.special(), "LuggageItem must store special=true in LuggageData");
        luggage.discard();

        // Respawn from LuggageItem onto stone floor
        Player placer = helper.makeMockPlayer(GameType.SURVIVAL);
        placer.setItemInHand(InteractionHand.MAIN_HAND, packed);
        BlockPos floorAbs = helper.absolutePos(new BlockPos(5, 1, 5));
        UseOnContext useCtx = new UseOnContext(
            level,
            placer,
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
            restored.getInventory().getStackInSlot(0).is(Items.EMERALD)
                && restored.getInventory().getStackInSlot(0).getCount() == 3,
            "Restored Luggage must retain 3 emeralds in slot 0"
        );
        helper.assertTrue(
            restored.getInventory().getStackInSlot(30).is(Items.GOLD_INGOT)
                && restored.getInventory().getStackInSlot(30).getCount() == 2,
            "Restored Special Luggage must retain 2 gold ingots in slot 30"
        );
        helper.succeed();
    }

    @GameTest(template = "empty_arena")
    public static void devNullVoidsOverflowAndPlacesBlock(GameTestHelper helper) {
        helper.setBlock(new BlockPos(4, 1, 4), Blocks.STONE);
        ServerLevel level = helper.getLevel();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        ItemStack devNull = new ItemStack(ModItems.DEV_NULL.get());
        devNull.set(ModDataComponents.DEV_NULL_DATA.get(), DevNullData.of(new ItemStack(Items.COBBLESTONE, 60)));
        player.setItemInHand(InteractionHand.MAIN_HAND, devNull);

        Vec3 posVec = helper.absoluteVec(new Vec3(4.5, 2.0, 4.5));
        ItemEntity cobbleDrop = new ItemEntity(level, posVec.x, posVec.y, posVec.z, new ItemStack(Items.COBBLESTONE, 20));
        level.addFreshEntity(cobbleDrop);

        boolean intercepted = DevNullEventHandler.handlePickup(player, cobbleDrop);
        helper.assertTrue(intercepted, "DevNullEventHandler must intercept matching item pickup");
        helper.assertTrue(cobbleDrop.isRemoved(), "Excess cobble entity must be voided/discarded");

        DevNullData updated = devNull.get(ModDataComponents.DEV_NULL_DATA.get());
        helper.assertTrue(updated != null && updated.getStoredStack().getCount() == 64, "DevNull must fill to 64");
        helper.assertTrue(player.getInventory().countItem(Items.COBBLESTONE) == 0, "Overflow must not enter player inventory");

        // Place block directly from Dev Null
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
        DevNullData afterPlace = devNull.get(ModDataComponents.DEV_NULL_DATA.get());
        helper.assertTrue(
            afterPlace != null && afterPlace.getStoredStack().getCount() == 63,
            "Placing from Dev Null must decrement internal stack to 63"
        );
        helper.succeed();
    }

    @GameTest(template = "empty_arena")
    @SuppressWarnings("deprecation")
    public static void hangGliderToggleAndSleepingBagPreservesSpawn(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        try {
            // 1) Hang Glider deployment toggle
            helper.assertFalse(GliderHandler.isDeployed(player), "Glider should start folded");
            GliderHandler.toggleGlider(player);
            helper.assertTrue(GliderHandler.isDeployed(player), "Glider should deploy on toggle");
            GliderHandler.toggleGlider(player);
            helper.assertFalse(GliderHandler.isDeployed(player), "Glider should fold on second toggle");

            // 2) Sleeping Bag preserves existing spawn point via PlayerSetSpawnEvent
            BlockPos homeBed = new BlockPos(10, 64, 10);
            player.setRespawnPosition(Level.OVERWORLD, homeBed, 0.0F, true, false);
            helper.assertTrue(homeBed.equals(player.getRespawnPosition()), "Initial spawn point should be homeBed");

            player.setData(ModAttachments.SLEEPING_IN_BAG, Boolean.TRUE);
            BlockPos bagPos = helper.absolutePos(new BlockPos(4, 2, 4));
            player.setRespawnPosition(Level.OVERWORLD, bagPos, 0.0F, false, false);
            helper.assertTrue(
                homeBed.equals(player.getRespawnPosition()),
                "Sleeping in Sleeping Bag must NOT overwrite existing spawn point"
            );
            player.setData(ModAttachments.SLEEPING_IN_BAG, Boolean.FALSE);
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }
}
