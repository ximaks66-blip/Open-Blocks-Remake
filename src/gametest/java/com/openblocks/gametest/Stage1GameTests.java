package com.openblocks.gametest;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.util.XpUtils;
import com.openblocks.feature.beartrap.BearTrapBlock;
import com.openblocks.feature.beartrap.BearTrapBlockEntity;
import com.openblocks.feature.elevator.ElevatorHandler;
import com.openblocks.feature.elevator.ElevatorTeleportPayload;
import com.openblocks.feature.fan.FanBlock;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Stage 1 MVP Fabric GameTests running on a real server tick.
 */
public class Stage1GameTests extends GameTestBase {
    private static final String ARENA = "openblocks:empty_arena";

    @GameTest(structure = ARENA)
    public void elevatorTeleportUpAndDownWithXpAndFallReset(GameTestHelper helper) {
        BlockPos lower = new BlockPos(4, 2, 4);
        BlockPos upper = new BlockPos(4, 7, 4);
        helper.setBlock(lower, ModBlocks.ELEVATORS.get(DyeColor.WHITE));
        helper.setBlock(upper, ModBlocks.ELEVATORS.get(DyeColor.WHITE));

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 start = helper.absoluteVec(new Vec3(4.5, 3.0, 4.5));
        player.setPos(start.x, start.y, start.z);
        player.fallDistance = 12.0F;
        XpUtils.addPlayerXp(player, 20);
        ElevatorHandler.clearCooldown(player.getUUID());

        int origXpDrain = OpenBlocksConfig.getData().elevatorXpDrain;
        try {
            OpenBlocksConfig.getData().elevatorXpDrain = 5;

            boolean wentUp = ElevatorHandler.tryTeleport(helper.getLevel(), player, Direction.UP);
            helper.assertTrue(wentUp, "Elevator should teleport player upward");
            BlockPos absUpper = helper.absolutePos(upper);
            helper.assertTrue(Math.abs(player.getY() - (absUpper.getY() + 1.0)) < 0.01, "Player Y should match upper elevator");
            helper.assertTrue(player.fallDistance == 0.0F, "fallDistance must reset to 0 after teleport");
            helper.assertTrue(XpUtils.getPlayerTotalXp(player) == 15, "Elevator should consume configured XP");

            ElevatorHandler.clearCooldown(player.getUUID());
            boolean wentDown = ElevatorHandler.tryTeleport(helper.getLevel(), player, Direction.DOWN);
            helper.assertTrue(wentDown, "Elevator should teleport player downward");
            BlockPos absLower = helper.absolutePos(lower);
            helper.assertTrue(Math.abs(player.getY() - (absLower.getY() + 1.0)) < 0.01, "Player Y should match lower elevator");
            helper.assertTrue(XpUtils.getPlayerTotalXp(player) == 10, "Downward teleport should consume configured XP");
        } finally {
            OpenBlocksConfig.getData().elevatorXpDrain = origXpDrain;
            ElevatorHandler.clearCooldown(player.getUUID());
        }
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    public void elevatorBlockedWithoutHeadroomAndMatchesColor(GameTestHelper helper) {
        BlockPos lower = new BlockPos(4, 2, 4);
        BlockPos upperMismatch = new BlockPos(4, 6, 4);
        BlockPos upperBlocked = new BlockPos(4, 9, 4);
        BlockPos upperValid = new BlockPos(4, 12, 4);

        helper.setBlock(lower, ModBlocks.ELEVATORS.get(DyeColor.RED));
        helper.setBlock(upperMismatch, ModBlocks.ELEVATORS.get(DyeColor.GREEN));
        helper.setBlock(upperBlocked, ModBlocks.ELEVATORS.get(DyeColor.RED));
        helper.setBlock(upperBlocked.above(2), Blocks.STONE);
        helper.setBlock(upperValid, ModBlocks.ELEVATORS.get(DyeColor.RED));

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 start = helper.absoluteVec(new Vec3(4.5, 3.0, 4.5));
        player.setPos(start.x, start.y, start.z);
        ElevatorHandler.clearCooldown(player.getUUID());

        boolean origRequireSameColor = OpenBlocksConfig.getData().elevatorRequireSameColor;
        try {
            OpenBlocksConfig.getData().elevatorRequireSameColor = true;
            boolean wentUp = ElevatorHandler.tryTeleport(helper.getLevel(), player, Direction.UP);
            helper.assertTrue(wentUp, "Elevator should skip mismatched GREEN and blocked RED to reach valid RED");
            BlockPos absValid = helper.absolutePos(upperValid);
            helper.assertTrue(
                Math.abs(player.getY() - (absValid.getY() + 1.0)) < 0.01,
                "Player must land on valid RED elevator with headroom"
            );

            // Also confirm a lone obstructed elevator refuses teleport
            helper.setBlock(upperValid.above(2), Blocks.STONE);
            player.setPos(start.x, start.y, start.z);
            ElevatorHandler.clearCooldown(player.getUUID());
            boolean blocked = ElevatorHandler.tryTeleport(helper.getLevel(), player, Direction.UP);
            helper.assertFalse(blocked, "Elevator must refuse teleport when no target has 2 blocks of headroom");
        } finally {
            OpenBlocksConfig.getData().elevatorRequireSameColor = origRequireSameColor;
            ElevatorHandler.clearCooldown(player.getUUID());
        }
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    public void elevatorPayloadRespectsDisabledFeatureFlag(GameTestHelper helper) {
        BlockPos lower = new BlockPos(4, 2, 4);
        BlockPos upper = new BlockPos(4, 7, 4);
        helper.setBlock(lower, ModBlocks.ELEVATORS.get(DyeColor.BLUE));
        helper.setBlock(upper, ModBlocks.ELEVATORS.get(DyeColor.BLUE));

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 start = helper.absoluteVec(new Vec3(4.5, 3.0, 4.5));
        player.setPos(start.x, start.y, start.z);
        ElevatorHandler.clearCooldown(player.getUUID());

        try {
            OpenBlocksConfig.setFeatureOverride("elevator", false);
            boolean teleported = ElevatorTeleportPayload.processTeleportRequest(
                helper.getLevel(),
                player,
                new ElevatorTeleportPayload(true)
            );
            helper.assertFalse(teleported, "ElevatorTeleportPayload must reject teleport when elevator feature is disabled");
            helper.assertTrue(Math.abs(player.getY() - start.y) < 0.01, "Player must remain at starting position");
        } finally {
            OpenBlocksConfig.clearFeatureOverrides();
            ElevatorHandler.clearCooldown(player.getUUID());
        }
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    public void spongeAndStickDrainWaterAndUnwaterlog(GameTestHelper helper) {
        BlockPos waterPos = new BlockPos(3, 2, 4);
        BlockPos slabPos = new BlockPos(5, 2, 4);
        BlockPos stairPos = new BlockPos(4, 2, 5);
        BlockPos spongePos = new BlockPos(4, 2, 4);

        helper.setBlock(waterPos, Blocks.WATER);
        helper.setBlock(slabPos, Blocks.OAK_SLAB.defaultBlockState().setValue(SlabBlock.WATERLOGGED, Boolean.TRUE));
        helper.setBlock(stairPos, Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.WATERLOGGED, Boolean.TRUE));

        helper.setBlock(spongePos, ModBlocks.SPONGE);

        helper.assertBlockPresent(Blocks.AIR, waterPos);
        helper.assertBlockPresent(Blocks.OAK_SLAB, slabPos);
        helper.assertBlockProperty(slabPos, BlockStateProperties.WATERLOGGED, Boolean.FALSE);
        helper.assertBlockPresent(Blocks.OAK_STAIRS, stairPos);
        helper.assertBlockProperty(stairPos, BlockStateProperties.WATERLOGGED, Boolean.FALSE);

        // Remove Sponge block, refill water + waterlog slab, and drain via Sponge on a Stick
        helper.setBlock(spongePos, Blocks.AIR);
        helper.setBlock(waterPos, Blocks.WATER);
        helper.setBlock(slabPos, Blocks.OAK_SLAB.defaultBlockState().setValue(SlabBlock.WATERLOGGED, Boolean.TRUE));

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 playerPos = helper.absoluteVec(new Vec3(4.5, 2.0, 4.5));
        player.setPos(playerPos.x, playerPos.y, playerPos.z);
        ItemStack stick = new ItemStack(ModItems.SPONGE_ON_A_STICK);
        player.setItemInHand(InteractionHand.MAIN_HAND, stick);

        InteractionResult result = stick.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(result.consumesAction(), "Sponge on a Stick should succeed on water/waterlogged blocks");
        helper.assertBlockPresent(Blocks.AIR, waterPos);
        helper.assertBlockProperty(slabPos, BlockStateProperties.WATERLOGGED, Boolean.FALSE);
        helper.assertTrue(stick.getDamageValue() == 1, "Survival Sponge on a Stick must lose 1 durability");
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    public void fanPushesWhenPoweredAndIdleWhenUnpowered(GameTestHelper helper) {
        for (int x = 1; x <= 7; x++) {
            helper.setBlock(new BlockPos(x, 1, 4), Blocks.STONE);
        }
        BlockPos fanPos = new BlockPos(2, 2, 4);
        helper.setBlock(fanPos, ModBlocks.FAN.defaultBlockState().setValue(FanBlock.FACING, Direction.EAST));

        ItemEntity item = helper.spawnItem(Items.DIAMOND, new Vec3(4.5, 2.2, 4.5));
        double startX = item.getX();

        helper.runAfterDelay(5, () -> {
            helper.assertTrue(
                Math.abs(item.getX() - startX) < 0.05,
                "Unpowered fan must not push item"
            );
            helper.setBlock(new BlockPos(1, 2, 4), Blocks.REDSTONE_BLOCK);
        });

        helper.runAfterDelay(20, () -> {
            helper.assertTrue(
                item.getX() > startX + 0.5,
                "Powered fan must push item east along FACING; startX=" + startX + " currentX=" + item.getX()
            );
            helper.succeed();
        });
    }

    @GameTest(structure = ARENA)
    public void bearTrapCapturesHoldsAndReleasesOnRedstone(GameTestHelper helper) {
        for (int x = 3; x <= 5; x++) {
            for (int z = 3; z <= 5; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        BlockPos trapPos = new BlockPos(4, 2, 4);
        helper.setBlock(trapPos, ModBlocks.BEAR_TRAP);

        Sheep sheep = helper.spawnWithNoFreeWill(
            (EntityType<Sheep>) (EntityType<?>) BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse("minecraft:sheep")),
            new Vec3(4.5, 2.3, 4.5)
        );

        helper.runAfterDelay(8, () -> {
            helper.assertBlockProperty(trapPos, BearTrapBlock.OPEN, Boolean.FALSE);
            helper.assertBlockEntityData(
                trapPos,
                BearTrapBlockEntity.class,
                (BearTrapBlockEntity trap) -> trap.hasTrappedEntity(),
                () -> Component.literal("Bear Trap should store trapped entity UUID")
            );
            sheep.setDeltaMovement(0.3, 0.0, 0.0);
        });

        helper.runAfterDelay(15, () -> {
            Vec3 center = helper.absoluteVec(new Vec3(4.5, 2.0, 4.5));
            double distSqr = sheep.distanceToSqr(center.x, center.y, center.z);
            helper.assertTrue(distSqr < 1.0, "Trapped sheep should remain held near trap center; distSqr=" + distSqr);

            helper.setBlock(new BlockPos(3, 2, 4), Blocks.REDSTONE_BLOCK);
        });

        helper.runAfterDelay(20, () -> {
            helper.assertBlockProperty(trapPos, BearTrapBlock.OPEN, Boolean.TRUE);
            helper.assertBlockEntityData(
                trapPos,
                BearTrapBlockEntity.class,
                (BearTrapBlockEntity trap) -> !trap.hasTrappedEntity(),
                () -> Component.literal("Bear Trap must clear trapped entity on redstone open")
            );
            helper.succeed();
        });
    }
}
