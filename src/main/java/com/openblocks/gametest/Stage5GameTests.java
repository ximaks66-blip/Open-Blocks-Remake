package com.openblocks.gametest;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.registry.ModItems;
import com.openblocks.feature.gadgets.CursorTargetData;
import com.openblocks.feature.utility.BigButtonBlock;
import com.openblocks.feature.utility.BlockBreakerBlock;
import com.openblocks.feature.utility.BlockPlacerBlock;
import com.openblocks.feature.utility.BlockPlacerBlockEntity;
import com.openblocks.feature.utility.RopeLadderBlock;
import com.openblocks.feature.utility.SlimalizerBlock;
import com.openblocks.feature.xp.XpBottlerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(OpenBlocks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class Stage5GameTests {
    private Stage5GameTests() {}

    @GameTest(template = "empty_arena", timeoutTicks = 80)
    public static void xpBottlerConvertsLiquidXpAndGlassBottle(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos, ModBlocks.XP_BOTTLER.get().defaultBlockState());

        XpBottlerBlockEntity bottler = helper.getBlockEntity(pos);
        helper.assertTrue(bottler != null, "Expected XpBottlerBlockEntity");

        IFluidHandler fluidCap = helper.getLevel().getCapability(
                Capabilities.FluidHandler.BLOCK, helper.absolutePos(pos), Direction.UP);
        helper.assertTrue(fluidCap != null, "Expected FluidHandler capability on XpBottler");
        int filled = fluidCap.fill(new FluidStack(ModFluids.LIQUID_XP_SOURCE.get(), 160), IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(filled == 160, "Expected 160 mB filled, got " + filled);

        bottler.getInventory().setStackInSlot(XpBottlerBlockEntity.SLOT_INPUT, new ItemStack(Items.GLASS_BOTTLE));

        helper.runAfterDelay(50, () -> {
            ItemStack output = bottler.getInventory().getStackInSlot(XpBottlerBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(output.is(Items.EXPERIENCE_BOTTLE),
                    "Expected Experience Bottle in output slot, progress=" + bottler.getProgress()
                    + ", fluid=" + bottler.getFluidHandler().getFluidInTank(0).getAmount());
            helper.assertTrue(bottler.getFluidHandler().getFluidInTank(0).getAmount() == 0, "Expected 160 mB drained");
            helper.succeed();
        });
    }

    @GameTest(template = "empty_arena")
    public static void blockPlacerAndBlockBreakerCycle(GameTestHelper helper) {
        BlockPos placerPos = new BlockPos(2, 2, 2);
        BlockPos targetPos = new BlockPos(3, 2, 2);
        BlockPos redstonePos = new BlockPos(2, 2, 3);

        helper.setBlock(placerPos, ModBlocks.BLOCK_PLACER.get().defaultBlockState()
                .setValue(BlockPlacerBlock.FACING, Direction.EAST));
        BlockPlacerBlockEntity placer = helper.getBlockEntity(placerPos);
        helper.assertTrue(placer != null, "Expected BlockPlacerBlockEntity");
        placer.getInventory().setStackInSlot(0, new ItemStack(Items.STONE));

        helper.setBlock(redstonePos, Blocks.REDSTONE_BLOCK.defaultBlockState());
        helper.assertBlockPresent(Blocks.STONE, targetPos);

        // Now test BlockBreaker breaking that stone into a chest behind it
        BlockPos breakerPos = new BlockPos(4, 2, 2);
        BlockPos chestPos = new BlockPos(5, 2, 2);
        BlockPos breakerSignal = new BlockPos(4, 2, 3);
        helper.setBlock(chestPos, Blocks.CHEST.defaultBlockState());
        helper.setBlock(breakerPos, ModBlocks.BLOCK_BREAKER.get().defaultBlockState()
                .setValue(BlockBreakerBlock.FACING, Direction.WEST));
        helper.setBlock(breakerSignal, Blocks.REDSTONE_BLOCK.defaultBlockState());

        helper.assertBlockPresent(Blocks.AIR, targetPos);
        ChestBlockEntity chest = helper.getBlockEntity(chestPos);
        helper.assertTrue(chest != null && chest.getItem(0).is(Items.COBBLESTONE),
                "Expected BlockBreaker to deposit mined cobblestone into chest");
        helper.succeed();
    }

    @GameTest(template = "empty_arena")
    public static void ropeLadderAutoExtendsAndCascades(GameTestHelper helper) {
        BlockPos topPos = new BlockPos(4, 5, 4);
        BlockPos supportPos = new BlockPos(4, 5, 3);
        helper.setBlock(supportPos, Blocks.STONE.defaultBlockState());

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = new ItemStack(ModItems.ROPE_LADDER.get(), 4);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);

        BlockPos supportAbs = helper.absolutePos(supportPos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(supportAbs), Direction.SOUTH, supportAbs, false);
        stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));

        helper.assertBlockPresent(ModBlocks.ROPE_LADDER.get(), topPos);
        helper.assertBlockPresent(ModBlocks.ROPE_LADDER.get(), topPos.below());
        helper.assertBlockPresent(ModBlocks.ROPE_LADDER.get(), topPos.below(2));
        helper.assertBlockPresent(ModBlocks.ROPE_LADDER.get(), topPos.below(3));
        helper.assertTrue(stack.isEmpty(), "Expected all 4 rope ladders consumed across y=5..2, remaining=" + stack.getCount());

        helper.destroyBlock(topPos);
        helper.assertBlockPresent(Blocks.AIR, topPos.below());
        helper.assertBlockPresent(Blocks.AIR, topPos.below(2));
        helper.succeed();
    }

    @GameTest(template = "empty_arena")
    public static void slimalizerDetectsSlimeChunkAndRedstone(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos, ModBlocks.SLIMALIZER.get().defaultBlockState());

        boolean expected = SlimalizerBlock.isSlimeChunk(helper.getLevel(), helper.absolutePos(pos));
        helper.setBlock(pos, ModBlocks.SLIMALIZER.get().defaultBlockState()
                .setValue(SlimalizerBlock.POWERED, expected));
        int signal = helper.getBlockState(pos).getSignal(helper.getLevel(), helper.absolutePos(pos), Direction.NORTH);
        helper.assertTrue(signal == (expected ? 15 : 0), "Expected Slimalizer signal to match slime chunk check");
        helper.succeed();
    }

    @GameTest(template = "empty_arena")
    public static void cursorRemoteInteractionAndDistanceLimit(GameTestHelper helper) {
        BlockPos btnPos = new BlockPos(2, 2, 2);
        helper.setBlock(btnPos, ModBlocks.BIG_BUTTON.get().defaultBlockState());

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.moveTo(helper.absolutePos(new BlockPos(4, 2, 4)).getCenter());

        ItemStack cursor = new ItemStack(ModItems.CURSOR.get());
        cursor.set(ModDataComponents.CURSOR_TARGET.get(),
                new CursorTargetData(helper.absolutePos(btnPos), helper.getLevel().dimension(), Direction.UP));
        player.setItemInHand(InteractionHand.MAIN_HAND, cursor);

        cursor.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(
                helper.getBlockState(btnPos).getValue(BigButtonBlock.POWERED),
                "Expected Cursor remote click to activate Big Button"
        );

        // Exceed Config.CURSOR_MAX_DISTANCE
        cursor.set(ModDataComponents.CURSOR_TARGET.get(),
                new CursorTargetData(helper.absolutePos(btnPos).offset(500, 0, 0),
                        helper.getLevel().dimension(), Direction.UP));
        var farResult = cursor.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(!farResult.getResult().consumesAction(),
                "Expected Cursor to reject targets beyond max distance");
        helper.succeed();
    }
}
