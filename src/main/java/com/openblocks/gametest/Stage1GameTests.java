package com.openblocks.gametest;

import com.openblocks.Config;
import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.feature.beartrap.BearTrapBlock;
import com.openblocks.feature.beartrap.BearTrapBlockEntity;
import com.openblocks.feature.elevator.ElevatorHandler;
import com.openblocks.feature.fan.FanBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(OpenBlocks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class Stage1GameTests {
    private Stage1GameTests() {}

    @GameTest(template = "empty_arena")
    public static void elevatorTeleportUpAndDown(GameTestHelper helper) {
        BlockPos lower = new BlockPos(4, 2, 4);
        BlockPos upper = new BlockPos(4, 7, 4);
        helper.setBlock(lower, ModBlocks.ELEVATORS.get(DyeColor.WHITE).get());
        helper.setBlock(upper, ModBlocks.ELEVATORS.get(DyeColor.WHITE).get());

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 start = helper.absoluteVec(new Vec3(4.5, 3.0, 4.5));
        player.setPos(start.x, start.y, start.z);
        player.fallDistance = 12.0F;
        ElevatorHandler.clearCooldown(player.getUUID());

        boolean wentUp = ElevatorHandler.tryTeleport(helper.getLevel(), player, Direction.UP);
        helper.assertTrue(wentUp, "Elevator should teleport player upward");
        BlockPos absUpper = helper.absolutePos(upper);
        helper.assertTrue(Math.abs(player.getY() - (absUpper.getY() + 1.0)) < 0.01, "Player Y should match upper elevator");
        helper.assertTrue(player.fallDistance == 0.0F, "fallDistance must reset to 0 after teleport");

        ElevatorHandler.clearCooldown(player.getUUID());
        boolean wentDown = ElevatorHandler.tryTeleport(helper.getLevel(), player, Direction.DOWN);
        helper.assertTrue(wentDown, "Elevator should teleport player downward");
        BlockPos absLower = helper.absolutePos(lower);
        helper.assertTrue(Math.abs(player.getY() - (absLower.getY() + 1.0)) < 0.01, "Player Y should match lower elevator");
        helper.succeed();
    }

    @GameTest(template = "empty_arena")
    public static void elevatorBlockedWithoutHeadroom(GameTestHelper helper) {
        BlockPos lower = new BlockPos(4, 2, 4);
        BlockPos upper = new BlockPos(4, 7, 4);
        helper.setBlock(lower, ModBlocks.ELEVATORS.get(DyeColor.BLUE).get());
        helper.setBlock(upper, ModBlocks.ELEVATORS.get(DyeColor.BLUE).get());
        // Obstruct 2nd block above target elevator
        helper.setBlock(upper.above(2), Blocks.STONE);

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 start = helper.absoluteVec(new Vec3(4.5, 3.0, 4.5));
        player.setPos(start.x, start.y, start.z);
        ElevatorHandler.clearCooldown(player.getUUID());

        boolean wentUp = ElevatorHandler.tryTeleport(helper.getLevel(), player, Direction.UP);
        helper.assertFalse(wentUp, "Elevator must refuse teleport when target lacks 2 blocks of headroom");
        helper.succeed();
    }

    @GameTest(template = "empty_arena")
    public static void elevatorColorMatching(GameTestHelper helper) {
        BlockPos lower = new BlockPos(4, 2, 4);
        BlockPos upperMismatch = new BlockPos(4, 6, 4);
        BlockPos upperMatch = new BlockPos(4, 10, 4);
        helper.setBlock(lower, ModBlocks.ELEVATORS.get(DyeColor.RED).get());
        helper.setBlock(upperMismatch, ModBlocks.ELEVATORS.get(DyeColor.GREEN).get());
        helper.setBlock(upperMatch, ModBlocks.ELEVATORS.get(DyeColor.RED).get());

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 start = helper.absoluteVec(new Vec3(4.5, 3.0, 4.5));
        player.setPos(start.x, start.y, start.z);
        ElevatorHandler.clearCooldown(player.getUUID());

        boolean origRequireSameColor = Config.ELEVATOR_REQUIRE_SAME_COLOR.get();
        try {
            Config.ELEVATOR_REQUIRE_SAME_COLOR.set(true);
            boolean wentUp = ElevatorHandler.tryTeleport(helper.getLevel(), player, Direction.UP);
            helper.assertTrue(wentUp, "Elevator should skip mismatched color and reach matching RED elevator");
            BlockPos absMatch = helper.absolutePos(upperMatch);
            helper.assertTrue(
                Math.abs(player.getY() - (absMatch.getY() + 1.0)) < 0.01,
                "Player should land on matching RED elevator rather than GREEN"
            );
        } finally {
            Config.ELEVATOR_REQUIRE_SAME_COLOR.set(origRequireSameColor);
        }
        helper.succeed();
    }

    @GameTest(template = "empty_arena")
    public static void spongeDrainsWaterAndUnwaterlogs(GameTestHelper helper) {
        BlockPos waterPos = new BlockPos(3, 2, 4);
        BlockPos slabPos = new BlockPos(5, 2, 4);
        BlockPos stairPos = new BlockPos(4, 2, 5);
        BlockPos spongePos = new BlockPos(4, 2, 4);

        helper.setBlock(waterPos, Blocks.WATER);
        helper.setBlock(
            slabPos,
            Blocks.OAK_SLAB.defaultBlockState().setValue(SlabBlock.WATERLOGGED, Boolean.TRUE)
        );
        helper.setBlock(
            stairPos,
            Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.WATERLOGGED, Boolean.TRUE)
        );

        helper.setBlock(spongePos, ModBlocks.SPONGE.get());

        helper.assertBlockPresent(Blocks.AIR, waterPos);
        helper.assertBlockPresent(Blocks.OAK_SLAB, slabPos);
        helper.assertBlockProperty(slabPos, BlockStateProperties.WATERLOGGED, Boolean.FALSE);
        helper.assertBlockPresent(Blocks.OAK_STAIRS, stairPos);
        helper.assertBlockProperty(stairPos, BlockStateProperties.WATERLOGGED, Boolean.FALSE);
        helper.succeed();
    }

    @GameTest(template = "empty_arena")
    public static void fanPushesWhenPoweredAndIdleWhenUnpowered(GameTestHelper helper) {
        for (int x = 1; x <= 7; x++) {
            helper.setBlock(new BlockPos(x, 1, 4), Blocks.STONE);
        }
        BlockPos fanPos = new BlockPos(2, 2, 4);
        helper.setBlock(fanPos, ModBlocks.FAN.get().defaultBlockState().setValue(FanBlock.FACING, Direction.EAST));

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

    @GameTest(template = "empty_arena")
    public static void bearTrapCapturesHoldsAndReleasesOnRedstone(GameTestHelper helper) {
        for (int x = 3; x <= 5; x++) {
            for (int z = 3; z <= 5; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        BlockPos trapPos = new BlockPos(4, 2, 4);
        helper.setBlock(trapPos, ModBlocks.BEAR_TRAP.get());

        Sheep sheep = helper.spawnWithNoFreeWill(EntityType.SHEEP, new Vec3(4.5, 2.3, 4.5));

        helper.runAfterDelay(8, () -> {
            helper.assertBlockProperty(trapPos, BearTrapBlock.OPEN, Boolean.FALSE);
            helper.assertBlockEntityData(
                trapPos,
                (BearTrapBlockEntity trap) -> trap.hasTrappedEntity(),
                () -> "Bear Trap should store trapped entity UUID"
            );
            // Try pushing sheep away slightly; bear trap should hold it near center
            sheep.setDeltaMovement(0.3, 0.0, 0.0);
        });

        helper.runAfterDelay(15, () -> {
            Vec3 center = helper.absoluteVec(new Vec3(4.5, 2.0, 4.5));
            double distSqr = sheep.distanceToSqr(center.x, center.y, center.z);
            helper.assertTrue(distSqr < 1.0, "Trapped sheep should remain held near trap center; distSqr=" + distSqr);

            // Power trap with redstone block to release
            helper.setBlock(new BlockPos(3, 2, 4), Blocks.REDSTONE_BLOCK);
        });

        helper.runAfterDelay(20, () -> {
            helper.assertBlockProperty(trapPos, BearTrapBlock.OPEN, Boolean.TRUE);
            helper.assertBlockEntityData(
                trapPos,
                (BearTrapBlockEntity trap) -> !trap.hasTrappedEntity(),
                () -> "Bear Trap must clear trapped entity on redstone open"
            );
            helper.succeed();
        });
    }
}
