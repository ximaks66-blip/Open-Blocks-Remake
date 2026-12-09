package com.openblocks.gametest;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.util.XpUtils;
import com.openblocks.feature.gadgets.CursorItem;
import com.openblocks.feature.gadgets.CursorTargetData;
import com.openblocks.feature.utility.BigButtonBlock;
import com.openblocks.feature.utility.BlockBreakerBlock;
import com.openblocks.feature.utility.BlockPlacerBlock;
import com.openblocks.feature.utility.BlockPlacerBlockEntity;
import com.openblocks.feature.utility.RopeLadderBlock;
import com.openblocks.feature.utility.SlimalizerBlock;
import com.openblocks.feature.xp.XpBottlerBlockEntity;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.WorldgenRandom;

/**
 * Stage 5 Fabric GameTests validating XP Bottler (droplets), Block Placer/Breaker + Chest export,
 * Rope Ladder auto-deployment, Slimalizer chunk detection, and Cursor remote safety checks.
 */
@SuppressWarnings("UnstableApiUsage")
public class Stage5GameTests extends GameTestBase {
    private static final String ARENA = "openblocks:empty_arena";

    @GameTest(structure = ARENA)
    public void xpBottlerConvertsBottleAndXpDroplets(GameTestHelper helper) {
        BlockPos relPos = new BlockPos(4, 2, 4);
        helper.setBlock(relPos, ModBlocks.XP_BOTTLER);
        XpBottlerBlockEntity bottler = helper.getBlockEntity(relPos, XpBottlerBlockEntity.class);
        helper.assertTrue(bottler != null, "XpBottlerBlockEntity should exist");

        long costDroplets = XpUtils.mbToDroplets(OpenBlocksConfig.getData().xpBottlerMbPerBottle); // 12,960 droplets
        try (Transaction tx = Transaction.openOuter()) {
            long inserted = bottler.getTank().insert(FluidVariant.of(ModFluids.LIQUID_XP_STILL), costDroplets, tx);
            helper.assertTrue(inserted == costDroplets, "Tank must accept exact costDroplets (" + costDroplets + ")");
            tx.commit();
        }
        bottler.getInventory().setItem(XpBottlerBlockEntity.SLOT_INPUT, new ItemStack(Items.GLASS_BOTTLE));

        for (int i = 0; i < XpBottlerBlockEntity.PROGRESS_TICKS; i++) {
            bottler.tickServer();
        }

        helper.assertTrue(bottler.getTank().getAmount() == 0L, "XP tank must be drained to 0 droplets");
        helper.assertTrue(
            bottler.getInventory().getItem(XpBottlerBlockEntity.SLOT_INPUT).isEmpty(),
            "Glass bottle input must be consumed"
        );
        helper.assertTrue(
            bottler.getInventory().getItem(XpBottlerBlockEntity.SLOT_OUTPUT).is(Items.EXPERIENCE_BOTTLE),
            "Output slot must contain Items.EXPERIENCE_BOTTLE"
        );
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    public void blockPlacerAndBreakerCycleWithChestExport(GameTestHelper helper) {
        BlockPos targetRel = new BlockPos(4, 2, 4);
        BlockPos placerRel = new BlockPos(3, 2, 4);
        BlockPos placerPowerRel = new BlockPos(3, 3, 4);
        BlockPos breakerRel = new BlockPos(5, 2, 4);
        BlockPos breakerChestRel = new BlockPos(6, 2, 4);
        BlockPos breakerPowerRel = new BlockPos(5, 3, 4);

        helper.setBlock(placerRel, ModBlocks.BLOCK_PLACER.defaultBlockState().setValue(BlockPlacerBlock.FACING, Direction.EAST));
        BlockPlacerBlockEntity placer = helper.getBlockEntity(placerRel, BlockPlacerBlockEntity.class);
        helper.assertTrue(placer != null, "BlockPlacerBlockEntity should exist");
        placer.getInventory().setItem(0, new ItemStack(Blocks.STONE));

        // Power Block Placer on rising edge -> places STONE at targetRel
        helper.setBlock(placerPowerRel, Blocks.REDSTONE_BLOCK);
        helper.assertBlockPresent(Blocks.STONE, targetRel);
        helper.assertTrue(placer.getInventory().getItem(0).isEmpty(), "Block Placer must consume 1 STONE");

        // Place Block Breaker facing WEST toward targetRel with chest behind it at EAST
        helper.setBlock(breakerChestRel, Blocks.CHEST);
        helper.setBlock(breakerRel, ModBlocks.BLOCK_BREAKER.defaultBlockState().setValue(BlockBreakerBlock.FACING, Direction.WEST));

        // Power Block Breaker on rising edge -> breaks STONE and exports COBBLESTONE into chest
        helper.setBlock(breakerPowerRel, Blocks.REDSTONE_BLOCK);
        helper.assertBlockPresent(Blocks.AIR, targetRel);

        ChestBlockEntity chest = helper.getBlockEntity(breakerChestRel, ChestBlockEntity.class);
        helper.assertTrue(chest != null, "Rear chest should exist");
        boolean hasCobble = false;
        for (int i = 0; i < chest.getContainerSize(); i++) {
            if (chest.getItem(i).is(Items.COBBLESTONE)) {
                hasCobble = true;
                break;
            }
        }
        helper.assertTrue(hasCobble, "Block Breaker must export broken block drops into rear Chest");
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    @SuppressWarnings("deprecation")
    public void ropeLadderAutoDeploysDownward(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        try {
            BlockPos topRel = new BlockPos(4, 6, 4);
            BlockPos absTop = helper.absolutePos(topRel);
            var ladderState = ModBlocks.ROPE_LADDER.defaultBlockState().setValue(RopeLadderBlock.FACING, Direction.NORTH);

            helper.setBlock(topRel, ladderState);
            ItemStack stack = new ItemStack(ModItems.ROPE_LADDER, 5);
            ModBlocks.ROPE_LADDER.setPlacedBy(level, absTop, ladderState, player, stack);

            helper.assertBlockPresent(ModBlocks.ROPE_LADDER, new BlockPos(4, 5, 4));
            helper.assertBlockPresent(ModBlocks.ROPE_LADDER, new BlockPos(4, 4, 4));
            helper.assertBlockPresent(ModBlocks.ROPE_LADDER, new BlockPos(4, 3, 4));
            helper.assertBlockPresent(ModBlocks.ROPE_LADDER, new BlockPos(4, 2, 4));
            helper.assertTrue(stack.getCount() == 1, "4 downward segments should consume 4 extra items (leaving 1)");
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    public void slimalizerDetectsSlimeChunk(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos relPos = new BlockPos(4, 2, 4);
        BlockPos absPos = helper.absolutePos(relPos);
        ChunkPos chunkPos = new ChunkPos(absPos.getX() >> 4, absPos.getZ() >> 4);
        boolean expected = WorldgenRandom.seedSlimeChunk(chunkPos.x(), chunkPos.z(), level.getSeed(), 987234911L).nextInt(10) == 0;

        helper.setBlock(relPos, ModBlocks.SLIMALIZER.defaultBlockState().setValue(SlimalizerBlock.POWERED, !expected));
        helper.assertTrue(SlimalizerBlock.isSlimeChunk(level, absPos) == expected, "Slimalizer seed math must match vanilla");

        // Trigger state update check via useWithoutItem
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        try {
            var hit = new net.minecraft.world.phys.BlockHitResult(
                net.minecraft.world.phys.Vec3.atCenterOf(absPos), Direction.UP, absPos, false
            );
            helper.getBlockState(relPos).useWithoutItem(level, player, hit);
            helper.assertTrue(
                helper.getBlockState(relPos).getValue(SlimalizerBlock.POWERED) == expected,
                "Slimalizer POWERED state must match slime chunk status"
            );
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    @SuppressWarnings("deprecation")
    public void cursorRemoteClicksWithinRangeAndRejectsOutOfRange(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        try {
            BlockPos buttonRel = new BlockPos(4, 2, 4);
            BlockPos absButton = helper.absolutePos(buttonRel);
            helper.setBlock(buttonRel, ModBlocks.BIG_BUTTON.defaultBlockState());

            ItemStack cursor = new ItemStack(ModItems.CURSOR);
            cursor.set(
                ModDataComponents.CURSOR_TARGET_DATA,
                new CursorTargetData(absButton, level.dimension(), Direction.UP)
            );

            // Within range -> triggers BigButtonBlock remotely
            player.teleportTo(absButton.getX() + 0.5, absButton.getY(), absButton.getZ() + 4.5);
            var inRangeRes = CursorItem.triggerRemote(level, player, cursor);
            helper.assertTrue(inRangeRes.consumesAction(), "Cursor within range must trigger Big Button");
            helper.assertTrue(
                helper.getBlockState(buttonRel).getValue(BigButtonBlock.POWERED),
                "Big Button must become POWERED after remote Cursor activation"
            );

            // Reset button and move outside cursorMaxDistance
            helper.setBlock(buttonRel, ModBlocks.BIG_BUTTON.defaultBlockState().setValue(BigButtonBlock.POWERED, Boolean.FALSE));
            int outDist = OpenBlocksConfig.getData().cursorMaxDistance + 20;
            player.teleportTo(absButton.getX() + 0.5, absButton.getY(), absButton.getZ() + outDist);
            var outRangeRes = CursorItem.triggerRemote(level, player, cursor);
            helper.assertFalse(
                outRangeRes.consumesAction(),
                "Cursor beyond cursorMaxDistance must reject remote activation"
            );
            helper.assertFalse(
                helper.getBlockState(buttonRel).getValue(BigButtonBlock.POWERED),
                "Big Button must remain unpowered when Cursor is out of range"
            );
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }
}
