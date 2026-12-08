package com.openblocks.gametest;

import com.openblocks.Config;
import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModItems;
import com.openblocks.feature.guide.GuideBlockEntity;
import com.openblocks.feature.guide.GuideShape;
import com.openblocks.feature.paint.CanvasBlockEntity;
import com.openblocks.feature.paint.PaintBrushData;
import com.openblocks.feature.paint.PaintCanData;
import com.openblocks.feature.paint.PaintMixerBlockEntity;
import com.openblocks.feature.skyblock.SkyBlock;
import com.openblocks.feature.trophy.TrophyBlockEntity;
import com.openblocks.feature.trophy.TrophyBlockItem;
import com.openblocks.feature.trophy.TrophyData;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(OpenBlocks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class Stage4GameTests {
    private Stage4GameTests() {}

    @GameTest(template = "empty_arena")
    public static void canvasPaintBrushAndSqueegee(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos, ModBlocks.CANVAS.get().defaultBlockState());

        CanvasBlockEntity canvas = helper.getBlockEntity(pos);
        helper.assertTrue(canvas != null, "Expected CanvasBlockEntity");
        helper.assertTrue(
            canvas.getFaceColor(Direction.UP) == CanvasBlockEntity.DEFAULT_COLOR,
            "Expected default white color on UP face"
        );

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack brush = new ItemStack(ModItems.PAINT_BRUSH.get());
        brush.set(ModDataComponents.PAINT_BRUSH_DATA.get(), new PaintBrushData(0x00FF00, 5));
        player.setItemInHand(InteractionHand.MAIN_HAND, brush);

        BlockPos absPos = helper.absolutePos(pos);
        BlockHitResult hitUp = new BlockHitResult(Vec3.atCenterOf(absPos), Direction.UP, absPos, false);
        brush.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hitUp));

        helper.assertTrue(
            canvas.getFaceColor(Direction.UP) == 0x00FF00,
            "Expected UP face painted green (0x00FF00)"
        );
        helper.assertTrue(
            canvas.getFaceColor(Direction.NORTH) == CanvasBlockEntity.DEFAULT_COLOR,
            "Expected NORTH face to remain unpainted"
        );
        PaintBrushData afterPaint = brush.get(ModDataComponents.PAINT_BRUSH_DATA.get());
        helper.assertTrue(afterPaint != null && afterPaint.charges() == 4, "Expected brush charges decremented to 4");

        ItemStack squeegee = new ItemStack(ModItems.SQUEEGEE.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, squeegee);
        squeegee.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hitUp));

        helper.assertTrue(
            canvas.getFaceColor(Direction.UP) == CanvasBlockEntity.DEFAULT_COLOR,
            "Expected squeegee to clear UP face back to default white"
        );
        helper.succeed();
    }

    @GameTest(template = "empty_arena")
    public static void paintMixerProducesColoredPaintCan(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos, ModBlocks.PAINT_MIXER.get().defaultBlockState());

        PaintMixerBlockEntity mixer = helper.getBlockEntity(pos);
        helper.assertTrue(mixer != null, "Expected PaintMixerBlockEntity");

        mixer.getInventory().setStackInSlot(PaintMixerBlockEntity.SLOT_CAN, new ItemStack(ModItems.PAINT_CAN.get()));
        mixer.getInventory().setStackInSlot(PaintMixerBlockEntity.SLOT_MILK_BUCKET, new ItemStack(Items.MILK_BUCKET));
        mixer.getInventory().setStackInSlot(PaintMixerBlockEntity.SLOT_CYAN, new ItemStack(Items.CYAN_DYE));
        mixer.getInventory().setStackInSlot(PaintMixerBlockEntity.SLOT_YELLOW, new ItemStack(Items.YELLOW_DYE));

        boolean mixed = mixer.mixPaint(-1);
        helper.assertTrue(mixed, "Expected PaintMixerBlockEntity.mixPaint to succeed");

        ItemStack resultCan = mixer.getInventory().getStackInSlot(PaintMixerBlockEntity.SLOT_CAN);
        PaintCanData canData = resultCan.get(ModDataComponents.PAINT_CAN_DATA.get());
        helper.assertTrue(canData != null, "Expected PaintCanData component on mixed paint can");
        helper.assertTrue(canData.color() == 0x00FF00, "Expected cyan + yellow CMYK mix to produce green (0x00FF00)");
        helper.assertTrue(canData.amount() > 0, "Expected non-zero paint amount in mixed paint can");
        helper.assertTrue(
            mixer.getFluidHandler().getFluidInTank(0).getAmount() == 0,
            "Expected 1000 mB milk to be consumed"
        );
        helper.assertTrue(
            mixer.getInventory().getStackInSlot(PaintMixerBlockEntity.SLOT_CYAN).isEmpty(),
            "Expected cyan dye to be consumed"
        );
        helper.assertTrue(
            mixer.getInventory().getStackInSlot(PaintMixerBlockEntity.SLOT_YELLOW).isEmpty(),
            "Expected yellow dye to be consumed"
        );
        helper.succeed();
    }

    @GameTest(template = "empty_arena")
    public static void trophyPersistenceAndRightClickAction(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        ItemStack trophyStack = TrophyBlockItem.createStack(ResourceLocation.withDefaultNamespace("chicken"));
        player.setItemInHand(InteractionHand.MAIN_HAND, trophyStack);

        BlockPos groundAbs = helper.absolutePos(pos.below());
        helper.setBlock(pos.below(), Blocks.STONE.defaultBlockState());
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(groundAbs), Direction.UP, groundAbs, false);
        trophyStack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));

        TrophyBlockEntity trophy = helper.getBlockEntity(pos);
        helper.assertTrue(trophy != null, "Expected TrophyBlockEntity after placement");
        helper.assertTrue(
            trophy.getEntityTypeId().equals(ResourceLocation.withDefaultNamespace("chicken")),
            "Expected chicken trophy entity type after placement"
        );

        boolean firstActivated = trophy.activate(player);
        helper.assertTrue(firstActivated, "Expected first trophy activation to succeed");

        List<ItemEntity> eggs = helper.getLevel().getEntitiesOfClass(
            ItemEntity.class,
            new AABB(helper.absolutePos(pos)).inflate(2.0),
            item -> item.getItem().is(Items.EGG)
        );
        helper.assertTrue(!eggs.isEmpty(), "Expected chicken trophy to drop an egg on activation");

        boolean secondActivated = trophy.activate(player);
        helper.assertTrue(!secondActivated, "Expected immediate second activation to be blocked by cooldown");

        BlockState state = helper.getBlockState(pos);
        ItemStack cloned = state.getCloneItemStack(hit, helper.getLevel(), helper.absolutePos(pos), player);
        TrophyData clonedData = cloned.get(ModDataComponents.TROPHY_DATA.get());
        helper.assertTrue(
            clonedData != null && clonedData.entityTypeId().equals(ResourceLocation.withDefaultNamespace("chicken")),
            "Expected cloned trophy stack to preserve chicken TrophyData"
        );
        helper.succeed();
    }

    @GameTest(template = "empty_arena")
    public static void buildingGuideAndSkyBlockMechanics(GameTestHelper helper) {
        BlockPos guidePos = new BlockPos(2, 2, 2);
        helper.setBlock(guidePos, ModBlocks.GUIDE.get().defaultBlockState());

        GuideBlockEntity guide = helper.getBlockEntity(guidePos);
        helper.assertTrue(guide != null, "Expected GuideBlockEntity");

        guide.applyValidatedConfig(GuideShape.DOME, 999, -5, 10, 0xFF00AA, true);
        helper.assertTrue(guide.getShape() == GuideShape.DOME, "Expected DOME shape");
        helper.assertTrue(guide.getSizeX() == Config.GUIDE_MAX_RADIUS.get(), "Expected sizeX clamped to GUIDE_MAX_RADIUS");
        helper.assertTrue(guide.getSizeY() == 1, "Expected sizeY clamped to minimum 1");
        helper.assertTrue(guide.getSizeZ() == 10, "Expected sizeZ == 10");
        helper.assertTrue(guide.getColor() == 0xFF00AA, "Expected color 0xFF00AA");

        BlockPos skyPos = new BlockPos(3, 2, 2);
        BlockPos leverPos = new BlockPos(3, 2, 3);
        helper.setBlock(skyPos, ModBlocks.SKY_BLOCK.get().defaultBlockState());
        BlockState inactiveState = helper.getBlockState(skyPos);
        helper.assertTrue(
            !((SkyBlock) inactiveState.getBlock()).isActive(inactiveState),
            "Expected unpowered SkyBlock to be inactive"
        );

        helper.setBlock(leverPos, Blocks.REDSTONE_BLOCK.defaultBlockState());
        BlockState activeState = helper.getBlockState(skyPos);
        helper.assertTrue(
            ((SkyBlock) activeState.getBlock()).isActive(activeState),
            "Expected powered SkyBlock to become active"
        );
        helper.succeed();
    }
}
