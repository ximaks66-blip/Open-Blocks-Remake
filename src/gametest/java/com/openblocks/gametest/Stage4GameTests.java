package com.openblocks.gametest;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModItems;
import com.openblocks.feature.guide.GuideBlockEntity;
import com.openblocks.feature.guide.GuideShape;
import com.openblocks.feature.paint.CanvasBlockEntity;
import com.openblocks.feature.paint.PaintBrushData;
import com.openblocks.feature.paint.PaintBrushItem;
import com.openblocks.feature.paint.PaintCanData;
import com.openblocks.feature.paint.PaintCanItem;
import com.openblocks.feature.paint.PaintColorMath;
import com.openblocks.feature.paint.PaintMixerBlockEntity;
import com.openblocks.feature.skyblock.SkyBlock;
import com.openblocks.feature.skyblock.SkyBlockEntity;
import com.openblocks.feature.trophy.TrophyBlockEntity;
import com.openblocks.feature.trophy.TrophyData;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Stage 4 Fabric GameTests validating Building Guide, Canvas/Paint System, Paint Mixer,
 * Sky Blocks, and Trophy mechanics.
 */
@SuppressWarnings("UnstableApiUsage")
public class Stage4GameTests extends GameTestBase {
    private static final String ARENA = "openblocks:empty_arena";

    @GameTest(structure = ARENA)
    public void buildingGuideClampsRadiusToConfigMax(GameTestHelper helper) {
        BlockPos relPos = new BlockPos(4, 2, 4);
        helper.setBlock(relPos, ModBlocks.BUILDING_GUIDE);
        GuideBlockEntity guide = helper.getBlockEntity(relPos, GuideBlockEntity.class);
        helper.assertTrue(guide != null, "GuideBlockEntity should exist");

        int maxRadius = OpenBlocksConfig.getData().guideMaxRadius;
        int initialVersion = guide.getGeometryVersion();

        guide.applyValidatedConfig(GuideShape.CUBOID, 999, 0, maxRadius + 50, 0x11223344, true);

        helper.assertTrue(guide.getShape() == GuideShape.CUBOID, "Shape should update to CUBOID");
        helper.assertTrue(guide.getSizeX() == maxRadius, "sizeX must clamp to guideMaxRadius=" + maxRadius);
        helper.assertTrue(guide.getSizeY() == 1, "sizeY must clamp minimum to 1");
        helper.assertTrue(guide.getSizeZ() == maxRadius, "sizeZ must clamp to guideMaxRadius=" + maxRadius);
        helper.assertTrue(guide.getColor() == 0x223344, "Color must mask to 24-bit RGB");
        helper.assertTrue(guide.getGeometryVersion() > initialVersion, "Geometry version must increment");
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    @SuppressWarnings("deprecation")
    public void canvasPaintBrushAndSqueegeeFlow(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        try {
            BlockPos relPos = new BlockPos(4, 2, 4);
            BlockPos absPos = helper.absolutePos(relPos);
            helper.setBlock(relPos, ModBlocks.CANVAS);
            CanvasBlockEntity canvas = helper.getBlockEntity(relPos, CanvasBlockEntity.class);
            helper.assertTrue(canvas != null, "CanvasBlockEntity should exist");

            ItemStack can = PaintCanItem.createFilled(0xFF3366, 5);
            ItemStack brush = new ItemStack(ModItems.PAINT_BRUSH);
            helper.assertTrue(PaintBrushItem.dipIntoCan(brush, can, false), "Dipping brush into can must succeed");

            PaintCanData canData = PaintCanItem.getData(can);
            PaintBrushData brushData = PaintBrushItem.getData(brush);
            helper.assertTrue(canData.amount() == 4, "Paint can amount should decrement by 1");
            helper.assertTrue(brushData.color() == 0xFF3366, "Brush color should match paint can");
            helper.assertTrue(
                brushData.charges() == OpenBlocksConfig.getData().paintBrushMaxCharges,
                "Brush charges should equal configured paintBrushMaxCharges"
            );

            player.setItemInHand(InteractionHand.MAIN_HAND, brush);
            BlockHitResult northHit = new BlockHitResult(Vec3.atCenterOf(absPos), Direction.NORTH, absPos, false);
            brush.useOn(new UseOnContext(level, player, InteractionHand.MAIN_HAND, brush, northHit));

            helper.assertTrue(canvas.getFaceColor(Direction.NORTH) == 0xFF3366, "North face must be painted 0xFF3366");
            helper.assertTrue(
                canvas.getFaceColor(Direction.SOUTH) == CanvasBlockEntity.DEFAULT_COLOR,
                "Unpainted South face must stay default white"
            );
            helper.assertTrue(
                canvas.getRenderData() instanceof int[] colors
                    && colors[Direction.NORTH.get3DDataValue()] == 0xFF3366,
                "RenderDataBlockEntity must expose painted face color"
            );
            helper.assertTrue(
                PaintBrushItem.getData(brush).charges() == OpenBlocksConfig.getData().paintBrushMaxCharges - 1,
                "Painting Canvas face must consume 1 brush charge"
            );

            ItemStack squeegee = new ItemStack(ModItems.SQUEEGEE);
            player.setItemInHand(InteractionHand.MAIN_HAND, squeegee);
            squeegee.useOn(new UseOnContext(level, player, InteractionHand.MAIN_HAND, squeegee, northHit));
            helper.assertTrue(
                canvas.getFaceColor(Direction.NORTH) == CanvasBlockEntity.DEFAULT_COLOR,
                "Squeegee must clear painted North face back to default"
            );
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    public void paintMixerCombinesMilkAndDyeIntoPaintCan(GameTestHelper helper) {
        BlockPos relPos = new BlockPos(4, 2, 4);
        helper.setBlock(relPos, ModBlocks.PAINT_MIXER);
        PaintMixerBlockEntity mixer = helper.getBlockEntity(relPos, PaintMixerBlockEntity.class);
        helper.assertTrue(mixer != null, "PaintMixerBlockEntity should exist");

        mixer.getInventory().setItem(PaintMixerBlockEntity.SLOT_MILK_BUCKET, new ItemStack(Items.MILK_BUCKET));
        helper.assertTrue(
            mixer.getMilkDroplets() == FluidConstants.BUCKET,
            "Milk bucket must fill 81,000 droplets (1 bucket)"
        );
        helper.assertTrue(
            mixer.getInventory().getItem(PaintMixerBlockEntity.SLOT_MILK_BUCKET).is(Items.BUCKET),
            "Milk bucket slot must return empty bucket"
        );
        helper.assertTrue(mixer.getDataAccess().get(0) == 1000, "GUI ContainerData must report 1000 mB milk");

        mixer.getInventory().setItem(PaintMixerBlockEntity.SLOT_CAN, new ItemStack(ModItems.PAINT_CAN));
        mixer.getInventory().setItem(PaintMixerBlockEntity.SLOT_CYAN, new ItemStack(Items.DYE.pick(DyeColor.CYAN)));
        mixer.getInventory().setItem(PaintMixerBlockEntity.SLOT_YELLOW, new ItemStack(Items.DYE.pick(DyeColor.YELLOW)));

        helper.assertTrue(mixer.mixPaint(-1), "mixPaint(-1) should succeed with milk, paint can, and dyes");
        helper.assertTrue(mixer.getMilkDroplets() == 0L, "Mixing must consume 81,000 droplets of milk");
        helper.assertTrue(
            mixer.getInventory().getItem(PaintMixerBlockEntity.SLOT_CYAN).isEmpty()
                && mixer.getInventory().getItem(PaintMixerBlockEntity.SLOT_YELLOW).isEmpty(),
            "Mixing must consume 1 of each present CMYK dye"
        );

        ItemStack resultCan = mixer.getInventory().getItem(PaintMixerBlockEntity.SLOT_CAN);
        PaintCanData resultData = PaintCanItem.getData(resultCan);
        helper.assertTrue(
            resultData.color() == PaintColorMath.mixCmyk(1.0F, 0.0F, 1.0F, 0.0F),
            "Cyan + Yellow must mix to green (0x00FF00)"
        );
        helper.assertTrue(
            resultData.amount() == OpenBlocksConfig.getData().paintCanCapacity,
            "Mixed Paint Can must have configured paintCanCapacity charges"
        );
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    public void skyBlockAndInvertedSkyBlockRespondToRedstone(GameTestHelper helper) {
        BlockPos normalPos = new BlockPos(2, 2, 2);
        BlockPos invertedPos = new BlockPos(6, 2, 2);

        helper.setBlock(normalPos, ModBlocks.SKY_BLOCK);
        helper.setBlock(invertedPos, ModBlocks.INVERTED_SKY_BLOCK);

        SkyBlockEntity normalBe = helper.getBlockEntity(normalPos, SkyBlockEntity.class);
        SkyBlockEntity invertedBe = helper.getBlockEntity(invertedPos, SkyBlockEntity.class);
        helper.assertTrue(normalBe != null && invertedBe != null, "Both SkyBlocks must have SkyBlockEntity");

        BlockState normalUnpowered = helper.getBlockState(normalPos);
        BlockState invertedUnpowered = helper.getBlockState(invertedPos);
        helper.assertFalse(ModBlocks.SKY_BLOCK.isActive(normalUnpowered), "Unpowered SkyBlock must be inactive");
        helper.assertTrue(
            ModBlocks.INVERTED_SKY_BLOCK.isActive(invertedUnpowered),
            "Unpowered Inverted SkyBlock must be active"
        );

        helper.setBlock(new BlockPos(2, 2, 3), Blocks.REDSTONE_BLOCK);
        helper.setBlock(new BlockPos(6, 2, 3), Blocks.REDSTONE_BLOCK);

        BlockState normalPowered = helper.getBlockState(normalPos);
        BlockState invertedPowered = helper.getBlockState(invertedPos);
        helper.assertTrue(
            normalPowered.getValue(SkyBlock.POWERED) && ModBlocks.SKY_BLOCK.isActive(normalPowered),
            "Powered SkyBlock must become active"
        );
        helper.assertTrue(
            invertedPowered.getValue(SkyBlock.POWERED) && !ModBlocks.INVERTED_SKY_BLOCK.isActive(invertedPowered),
            "Powered Inverted SkyBlock must become inactive"
        );
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    @SuppressWarnings("deprecation")
    public void trophyActivationCooldownAndComponentDrop(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        try {
            BlockPos relPos = new BlockPos(4, 2, 4);
            BlockPos absPos = helper.absolutePos(relPos);
            helper.setBlock(relPos, ModBlocks.TROPHY);
            TrophyBlockEntity trophy = helper.getBlockEntity(relPos, TrophyBlockEntity.class);
            helper.assertTrue(trophy != null, "TrophyBlockEntity should exist");

            Identifier cowId = Identifier.withDefaultNamespace("cow");
            trophy.setEntityTypeId(cowId);

            helper.assertTrue(trophy.activate(player), "First trophy activation should succeed");
            helper.assertFalse(trophy.activate(player), "Second immediate activation must respect cooldown");

            BlockState state = helper.getBlockState(relPos);
            List<ItemStack> drops = Block.getDrops(state, level, absPos, trophy, player, new ItemStack(Items.IRON_PICKAXE));
            helper.assertTrue(drops.size() == 1, "Breaking Trophy must yield 1 stack");

            TrophyData droppedData = drops.get(0).get(ModDataComponents.TROPHY_DATA);
            helper.assertTrue(
                droppedData != null && cowId.equals(droppedData.entityTypeId()),
                "Trophy loot drop must preserve TrophyData entityTypeId via copy_components"
            );
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }
}
