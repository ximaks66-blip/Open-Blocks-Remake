package com.openblocks.gametest;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.util.XpUtils;
import com.openblocks.feature.tank.TankBlockEntity;
import com.openblocks.feature.vacuum.VacuumHopperBlockEntity;
import com.openblocks.feature.xp.XpDrainBlock;
import com.openblocks.feature.xp.XpShowerBlock;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public final class Stage2GameTests {
    private Stage2GameTests() {}
    public static void tankEqualizationAndItemPersistence(GameTestHelper helper) {
        BlockPos tankAPos = new BlockPos(3, 2, 4);
        BlockPos tankBPos = new BlockPos(4, 2, 4);
        BlockPos tankCPos = new BlockPos(6, 2, 4);
        BlockPos emptyTankPos = new BlockPos(7, 2, 4);

        helper.setBlock(tankAPos, ModBlocks.TANK.get());
        helper.setBlock(tankBPos, ModBlocks.TANK.get());
        helper.setBlock(tankCPos, ModBlocks.TANK.get());
        helper.setBlock(emptyTankPos, ModBlocks.TANK.get());

        TankBlockEntity tankA = helper.getBlockEntity(tankAPos, TankBlockEntity.class);
        TankBlockEntity tankB = helper.getBlockEntity(tankBPos, TankBlockEntity.class);
        TankBlockEntity tankC = helper.getBlockEntity(tankCPos, TankBlockEntity.class);
        TankBlockEntity emptyTank = helper.getBlockEntity(emptyTankPos, TankBlockEntity.class);

        int filled = tankA.getFluidHandler().fill(
            new FluidStack(ModFluids.LIQUID_XP_SOURCE.get(), 4000),
            true
        );
        helper.assertTrue(filled == 4000, "Tank A should accept 4000 mB Liquid XP");

        // Verify item FluidHandler capability and empty-stackability
        ItemStack itemTank = new ItemStack(ModItems.TANK.get());
        ResourceHandler<FluidResource> itemCap = ItemAccess.forStack(itemTank).getCapability(Capabilities.Fluid.ITEM);
        helper.assertTrue(itemCap != null, "TankBlockItem must expose Capabilities.Fluid.ITEM");
        FluidResource xpResource = FluidResource.of(new FluidStack(ModFluids.LIQUID_XP_SOURCE.get(), 1500));
        try (Transaction transaction = Transaction.openRoot()) {
            helper.assertTrue(itemCap.insert(0, xpResource, 1500, transaction) == 1500, "Tank item should accept XP fluid");
            transaction.commit();
        }
        helper.assertTrue(
            itemTank.has(ModDataComponents.FLUID_CONTENT.get()),
            "Filled TankBlockItem must store SimpleFluidContent"
        );
        try (Transaction transaction = Transaction.openRoot()) {
            helper.assertTrue(itemCap.extract(0, xpResource, 1500, transaction) == 1500, "Tank item should extract XP fluid");
            transaction.commit();
        }
        helper.assertFalse(
            itemTank.has(ModDataComponents.FLUID_CONTENT.get()),
            "Drained TankBlockItem must remove FLUID_CONTENT component so empty tanks stack"
        );

        helper.assertFalse(
            emptyTank.collectComponents().has(ModDataComponents.FLUID_CONTENT.get()),
            "Empty Tank BlockEntity must not emit FLUID_CONTENT component"
        );

        helper.runAfterDelay(12, () -> {
            int amountA = tankA.getFluidAmount();
            int amountB = tankB.getFluidAmount();
            helper.assertTrue(
                amountA + amountB == 4000 && Math.abs(amountA - amountB) <= 1,
                "Adjacent tanks must equalize (~2000 each), got A=" + amountA + ", B=" + amountB
            );

            // Persist fluid via DataComponents into ItemStack and restore into Tank C
            ItemStack droppedTank = new ItemStack(ModItems.TANK.get());
            droppedTank.applyComponents(tankA.collectComponents());
            helper.assertTrue(
                droppedTank.has(ModDataComponents.FLUID_CONTENT.get()),
                "Tank components must carry FLUID_CONTENT"
            );
            tankC.applyComponentsFromItemStack(droppedTank);
            helper.assertTrue(
                tankC.getFluidAmount() == amountA,
                "Restored Tank C should have " + amountA + " mB, got " + tankC.getFluidAmount()
            );
            helper.succeed();
        });
    }
    public static void vacuumHopperAbsorbsItemsXpAndExports(GameTestHelper helper) {
        for (int x = 2; x <= 6; x++) {
            for (int z = 2; z <= 6; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        BlockPos chestPos = new BlockPos(3, 2, 4);
        BlockPos hopperPos = new BlockPos(4, 2, 4);
        BlockPos tankPos = new BlockPos(5, 2, 4);

        helper.setBlock(chestPos, Blocks.CHEST);
        helper.setBlock(hopperPos, ModBlocks.VACUUM_HOPPER.get());
        helper.setBlock(tankPos, ModBlocks.TANK.get());

        VacuumHopperBlockEntity hopper = helper.getBlockEntity(hopperPos, VacuumHopperBlockEntity.class);
        hopper.setItemOutput(Direction.WEST, true);
        hopper.setFluidOutput(Direction.EAST, true);

        helper.spawnItem(Items.DIAMOND, new Vec3(4.5, 2.5, 5.5));
        Vec3 orbVec = helper.absoluteVec(new Vec3(4.5, 2.5, 5.5));
        helper.getLevel().addFreshEntity(new ExperienceOrb(helper.getLevel(), orbVec.x, orbVec.y, orbVec.z, 10));

        helper.runAfterDelay(30, () -> {
            ResourceHandler<ItemResource> chestCap = helper.getLevel().getCapability(
                Capabilities.Item.BLOCK,
                helper.absolutePos(chestPos),
                Direction.EAST
            );
            helper.assertTrue(chestCap != null, "Chest ItemHandler should exist");
            boolean foundDiamond = false;
            for (int i = 0; i < chestCap.size(); i++) {
                if (chestCap.getResource(i).is(Items.DIAMOND) && chestCap.getAmountAsLong(i) > 0) {
                    foundDiamond = true;
                    break;
                }
            }
            helper.assertTrue(foundDiamond, "Vacuum Hopper must absorb diamond and export it to Chest");

            TankBlockEntity tank = helper.getBlockEntity(tankPos, TankBlockEntity.class);
            helper.assertTrue(
                tank.getFluidAmount() == 200,
                "10 XP orb must convert to exactly 200 mB and export to Tank, got " + tank.getFluidAmount()
            );
            helper.succeed();
        });
    }
    public static void xpDrainTransfersPlayerXpToTank(GameTestHelper helper) {
        BlockPos tankPos = new BlockPos(4, 2, 4);
        BlockPos drainPos = new BlockPos(4, 3, 4);
        helper.setBlock(tankPos, ModBlocks.TANK.get());
        helper.setBlock(drainPos, ModBlocks.XP_DRAIN.get());

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        XpUtils.addPlayerXp(player, 20);
        Vec3 posVec = helper.absoluteVec(new Vec3(4.5, 3.0625, 4.5));
        player.setPos(posVec.x, posVec.y, posVec.z);

        BlockPos absDrain = helper.absolutePos(drainPos);
        for (int i = 0; i < 6; i++) {
            XpDrainBlock.tryDrainEntity(helper.getLevel(), absDrain, player);
        }

        TankBlockEntity tank = helper.getBlockEntity(tankPos, TankBlockEntity.class);
        helper.assertTrue(
            XpUtils.getPlayerTotalXp(player) == 0,
            "Player XP should be drained to 0, remaining=" + XpUtils.getPlayerTotalXp(player)
        );
        helper.assertTrue(
            tank.getFluidAmount() == 400,
            "20 XP must drain into 400 mB Liquid XP in Tank, got " + tank.getFluidAmount()
        );
        helper.succeed();
    }
    public static void xpShowerSpawnsOrbsAndStopsOnRedstone(GameTestHelper helper) {
        BlockPos tankPos = new BlockPos(4, 3, 4);
        BlockPos showerPos = new BlockPos(5, 3, 4);
        helper.setBlock(tankPos, ModBlocks.TANK.get());
        helper.setBlock(
            showerPos,
            ModBlocks.XP_SHOWER.get().defaultBlockState().setValue(XpShowerBlock.FACING, Direction.EAST)
        );

        TankBlockEntity tank = helper.getBlockEntity(tankPos, TankBlockEntity.class);
        tank.getFluidHandler().fill(
            new FluidStack(ModFluids.LIQUID_XP_SOURCE.get(), 1000),
            true
        );

        final int[] amountAfterRedstone = new int[1];

        helper.runAfterDelay(10, () -> {
            int current = tank.getFluidAmount();
            helper.assertTrue(current < 1000, "XP Shower must drain Liquid XP from Tank; current=" + current);

            BlockPos absShower = helper.absolutePos(showerPos);
            List<ExperienceOrb> orbs = helper.getLevel().getEntitiesOfClass(
                ExperienceOrb.class,
                new AABB(absShower).inflate(3.0)
            );
            helper.assertFalse(orbs.isEmpty(), "XP Shower must spawn ExperienceOrb entities");

            amountAfterRedstone[0] = current;
            helper.setBlock(new BlockPos(5, 4, 4), Blocks.REDSTONE_BLOCK);
        });

        helper.runAfterDelay(30, () -> {
            helper.assertTrue(
                tank.getFluidAmount() == amountAfterRedstone[0],
                "XP Shower must stop draining when powered by redstone"
            );
            helper.succeed();
        });
    }
}
