package com.openblocks.gametest;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.util.XpUtils;
import com.openblocks.feature.tank.TankBlockEntity;
import com.openblocks.feature.tank.TankData;
import com.openblocks.feature.vacuum.VacuumHopperBlockEntity;
import com.openblocks.feature.vacuum.VacuumHopperSidePayload;
import com.openblocks.feature.xp.XpDrainBlock;
import com.openblocks.feature.xp.XpShowerBlock;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Stage 2 Fabric GameTests validating Liquid XP (droplets), Tank, Vacuum Hopper, XP Drain, and XP Shower.
 */
public class Stage2GameTests extends GameTestBase {
    private static final String ARENA = "openblocks:empty_arena";

    @GameTest(structure = ARENA, maxTicks = 60)
    public void tankEqualizesDownAndSidewaysAndPersistsData(GameTestHelper helper) {
        BlockPos topPos = new BlockPos(4, 3, 4);
        BlockPos bottomLeftPos = new BlockPos(4, 2, 4);
        BlockPos bottomRightPos = new BlockPos(5, 2, 4);

        helper.setBlock(bottomLeftPos, ModBlocks.TANK);
        helper.setBlock(bottomRightPos, ModBlocks.TANK);
        helper.setBlock(topPos, ModBlocks.TANK);

        TankBlockEntity topTank = helper.getBlockEntity(topPos, TankBlockEntity.class);
        FluidVariant xpFluid = FluidVariant.of(ModFluids.LIQUID_XP_STILL);
        long initialDroplets = FluidConstants.BUCKET * 4L; // 324,000 droplets
        try (Transaction tx = Transaction.openOuter()) {
            long inserted = topTank.getFluidStorage().insert(xpFluid, initialDroplets, tx);
            helper.assertTrue(inserted == initialDroplets, "Top tank must accept 4 buckets in droplets");
            tx.commit();
        }

        // Verify drop persistence on filled tank & stackability on empty tank
        List<ItemStack> emptyDrops = Block.getDrops(
            helper.getBlockState(bottomRightPos),
            helper.getLevel(),
            helper.absolutePos(bottomRightPos),
            helper.getBlockEntity(bottomRightPos, TankBlockEntity.class)
        );
        helper.assertTrue(emptyDrops.size() == 1, "Empty tank must drop 1 item");
        helper.assertTrue(
            emptyDrops.getFirst().get(ModDataComponents.TANK_DATA) == null,
            "Empty tank drop must omit TankData so empty tanks stack to 64"
        );
        helper.assertTrue(
            ItemStack.isSameItemSameComponents(emptyDrops.getFirst(), new ItemStack(ModItems.TANK)),
            "Empty tank drop must stack with freshly crafted tank"
        );

        helper.runAfterDelay(25, () -> {
            TankBlockEntity bottomLeft = helper.getBlockEntity(bottomLeftPos, TankBlockEntity.class);
            TankBlockEntity bottomRight = helper.getBlockEntity(bottomRightPos, TankBlockEntity.class);

            helper.assertTrue(topTank.getAmountDroplets() == 0L, "Top tank must drain completely into bottom tank");
            long sumBottom = bottomLeft.getAmountDroplets() + bottomRight.getAmountDroplets();
            helper.assertTrue(sumBottom == initialDroplets, "Total droplets across bottom tanks must remain conserved");
            helper.assertTrue(
                Math.abs(bottomLeft.getAmountDroplets() - bottomRight.getAmountDroplets()) <= 1L,
                "Adjacent bottom tanks must equalize; left=" + bottomLeft.getAmountDroplets()
                    + " right=" + bottomRight.getAmountDroplets()
            );

            List<ItemStack> filledDrops = Block.getDrops(
                helper.getBlockState(bottomLeftPos),
                helper.getLevel(),
                helper.absolutePos(bottomLeftPos),
                bottomLeft
            );
            helper.assertTrue(filledDrops.size() == 1, "Filled tank must drop 1 item");
            TankData persisted = filledDrops.getFirst().get(ModDataComponents.TANK_DATA);
            helper.assertTrue(persisted != null && !persisted.isEmpty(), "Filled tank drop must persist TankData");
            helper.assertTrue(
                persisted.variant().equals(xpFluid) && persisted.amount() == bottomLeft.getAmountDroplets(),
                "Persisted TankData must match exact fluid variant and droplet volume"
            );
            helper.succeed();
        });
    }

    @GameTest(structure = ARENA, maxTicks = 60)
    public void vacuumHopperCollectsItemsAndXpAndAutoExports(GameTestHelper helper) {
        BlockPos hopperPos = new BlockPos(4, 2, 4);
        BlockPos chestPos = new BlockPos(5, 2, 4);
        BlockPos tankPos = new BlockPos(3, 2, 4);

        helper.setBlock(hopperPos, ModBlocks.VACUUM_HOPPER);
        helper.setBlock(chestPos, Blocks.CHEST);
        helper.setBlock(tankPos, ModBlocks.TANK);

        VacuumHopperBlockEntity hopper = helper.getBlockEntity(hopperPos, VacuumHopperBlockEntity.class);

        // Spawn ItemEntity + ExperienceOrb(5) nearby
        helper.spawnItem(Items.EMERALD, new Vec3(4.5, 3.2, 4.5));
        Vec3 orbPos = helper.absoluteVec(new Vec3(4.5, 3.2, 4.5));
        ExperienceOrb orb = new ExperienceOrb(helper.getLevel(), orbPos.x, orbPos.y, orbPos.z, 5);
        helper.getLevel().addFreshEntity(orb);

        long expectedDroplets = XpUtils.xpToDroplets(5); // 5 * 1620 = 8100 droplets

        helper.runAfterDelay(15, () -> {
            helper.assertTrue(
                hopper.getInventory().getItem(0).is(Items.EMERALD),
                "Vacuum Hopper must collect nearby emerald into slot 0"
            );
            helper.assertTrue(
                hopper.getFluidStorage().getAmount() == expectedDroplets,
                "Vacuum Hopper must store exact 5 XP = 8,100 droplets; got=" + hopper.getFluidStorage().getAmount()
            );

            // Enable auto-export EAST (to chest) and WEST (to tank)
            hopper.setItemOutput(Direction.EAST, true);
            hopper.setFluidOutput(Direction.WEST, true);
        });

        helper.runAfterDelay(25, () -> {
            ChestBlockEntity chest = helper.getBlockEntity(chestPos, ChestBlockEntity.class);
            TankBlockEntity tank = helper.getBlockEntity(tankPos, TankBlockEntity.class);
            helper.assertTrue(chest.getItem(0).is(Items.EMERALD), "Vacuum Hopper must export item to EAST chest");
            helper.assertTrue(
                tank.getAmountDroplets() == expectedDroplets,
                "Vacuum Hopper must export exact 8,100 droplets to WEST tank; got=" + tank.getAmountDroplets()
            );
            helper.succeed();
        });
    }

    @GameTest(structure = ARENA)
    public void xpDrainTransfersPlayerXpToTankBelow(GameTestHelper helper) {
        BlockPos tankPos = new BlockPos(4, 2, 4);
        BlockPos drainPos = new BlockPos(4, 3, 4);

        helper.setBlock(tankPos, ModBlocks.TANK);
        helper.setBlock(drainPos, ModBlocks.XP_DRAIN);

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 pos = helper.absoluteVec(new Vec3(4.5, 3.1, 4.5));
        player.setPos(pos.x, pos.y, pos.z);
        XpUtils.addPlayerXp(player, 20);

        boolean drained = XpDrainBlock.tryDrainEntity(helper.getLevel(), helper.absolutePos(drainPos), player);
        helper.assertTrue(drained, "XP Drain must drain XP from player standing on it");

        TankBlockEntity tank = helper.getBlockEntity(tankPos, TankBlockEntity.class);
        int remainingXp = XpUtils.getPlayerTotalXp(player);
        int drainedXp = 20 - remainingXp;
        helper.assertTrue(drainedXp > 0, "Player XP must decrease");
        helper.assertTrue(
            tank.getAmountDroplets() == XpUtils.xpToDroplets(drainedXp),
            "Tank droplets must match drained XP at 1,620 droplets/XP"
        );
        helper.succeed();
    }

    @GameTest(structure = ARENA, maxTicks = 60)
    public void xpShowerExtractsExperienceAndPausesOnRedstone(GameTestHelper helper) {
        BlockPos tankPos = new BlockPos(4, 2, 4);
        BlockPos showerPos = new BlockPos(5, 2, 4);

        helper.setBlock(tankPos, ModBlocks.TANK);
        helper.setBlock(showerPos, ModBlocks.XP_SHOWER.defaultBlockState().setValue(XpShowerBlock.FACING, Direction.EAST));

        TankBlockEntity tank = helper.getBlockEntity(tankPos, TankBlockEntity.class);
        long initialDroplets = XpUtils.xpToDroplets(20); // 32,400 droplets
        try (Transaction tx = Transaction.openOuter()) {
            tank.getFluidStorage().insert(FluidVariant.of(ModFluids.LIQUID_XP_STILL), initialDroplets, tx);
            tx.commit();
        }

        helper.runAfterDelay(10, () -> {
            Vec3 center = helper.absoluteVec(new Vec3(5.5, 2.0, 4.5));
            List<ExperienceOrb> orbs = helper.getLevel().getEntitiesOfClass(
                ExperienceOrb.class,
                new AABB(center.x - 2.0, center.y - 2.0, center.z - 2.0, center.x + 2.0, center.y + 2.0, center.z + 2.0)
            );
            helper.assertTrue(!orbs.isEmpty(), "XP Shower must spawn ExperienceOrb when unpowered");
            helper.assertTrue(tank.getAmountDroplets() < initialDroplets, "Tank droplets must decrease after shower");

            // Power with redstone block above shower to pause
            helper.setBlock(showerPos.above(), Blocks.REDSTONE_BLOCK);
        });

        final long[] amountAtPause = new long[1];
        helper.runAfterDelay(15, () -> amountAtPause[0] = tank.getAmountDroplets());

        helper.runAfterDelay(25, () -> {
            helper.assertTrue(
                tank.getAmountDroplets() == amountAtPause[0],
                "XP Shower must pause extraction while receiving redstone power"
            );
            helper.succeed();
        });
    }

    @GameTest(structure = ARENA)
    public void vacuumHopperSidePayloadRespectsFeatureFlag(GameTestHelper helper) {
        BlockPos hopperPos = new BlockPos(4, 2, 4);
        helper.setBlock(hopperPos, ModBlocks.VACUUM_HOPPER);

        VacuumHopperBlockEntity hopper = helper.getBlockEntity(hopperPos, VacuumHopperBlockEntity.class);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 playerPos = helper.absoluteVec(new Vec3(4.5, 2.0, 5.5));
        player.setPos(playerPos.x, playerPos.y, playerPos.z);

        try {
            OpenBlocksConfig.setFeatureOverride("vacuum_hopper", false);
            boolean toggled = VacuumHopperSidePayload.processToggle(
                helper.getLevel(),
                player,
                new VacuumHopperSidePayload(helper.absolutePos(hopperPos), Direction.NORTH, false)
            );
            helper.assertFalse(toggled, "VacuumHopperSidePayload must reject toggle when vacuum_hopper feature is disabled");
            helper.assertTrue(
                hopper.getItemOutputMode(Direction.NORTH) == VacuumHopperBlockEntity.OutputMode.NONE,
                "Side mode must remain NONE when feature flag is disabled"
            );
        } finally {
            OpenBlocksConfig.clearFeatureOverrides();
        }
        helper.succeed();
    }
}
