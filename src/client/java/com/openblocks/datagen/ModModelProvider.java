package com.openblocks.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModItems;
import com.openblocks.feature.beartrap.BearTrapBlock;
import com.openblocks.feature.elevator.ElevatorBlock;
import com.openblocks.feature.skyblock.SkyBlock;
import com.openblocks.feature.utility.BigButtonBlock;
import com.openblocks.feature.utility.BlockBreakerBlock;
import com.openblocks.feature.utility.BlockPlacerBlock;
import com.openblocks.feature.utility.SlimalizerBlock;
import com.openblocks.feature.utility.TargetBlock;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.core.Direction;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.PropertyDispatch;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.properties.AttachFace;

/**
 * Generates blockstate, block model, and item model JSON files for Stages 1–3.
 */
public class ModModelProvider extends FabricModelProvider {
    public ModModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generators) {
        // === Stage 1 ===
        ResourceLocation elevatorBase = OpenBlocks.id("block/elevator_base");
        generators.modelOutput.accept(elevatorBase, ModModelProvider::createElevatorBaseModel);

        for (DyeColor color : DyeColor.values()) {
            ElevatorBlock block = ModBlocks.ELEVATORS.get(color);
            ResourceLocation modelId = OpenBlocks.id("block/" + color.getName() + "_elevator");
            generators.modelOutput.accept(modelId, () -> createParentedModel(elevatorBase));
            generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, modelId));
            generators.delegateItemModel(block, modelId);
        }

        generators.createTrivialCube(ModBlocks.SPONGE);

        TextureMapping fanTextures = new TextureMapping()
            .put(TextureSlot.FRONT, OpenBlocks.id("block/fan_blades"))
            .put(TextureSlot.SIDE, OpenBlocks.id("block/fan_frame"))
            .put(TextureSlot.TOP, OpenBlocks.id("block/fan_frame"));
        ResourceLocation fanModel = ModelTemplates.CUBE_ORIENTABLE.create(ModBlocks.FAN, fanTextures, generators.modelOutput);
        generators.blockStateOutput.accept(
            MultiVariantGenerator.multiVariant(
                ModBlocks.FAN,
                Variant.variant().with(VariantProperties.MODEL, fanModel)
            ).with(BlockModelGenerators.createHorizontalFacingDispatch())
        );
        generators.delegateItemModel(ModBlocks.FAN, fanModel);

        ResourceLocation bearTrapOpen = OpenBlocks.id("block/bear_trap_open");
        ResourceLocation bearTrapClosed = OpenBlocks.id("block/bear_trap_closed");
        generators.modelOutput.accept(bearTrapOpen, ModModelProvider::createBearTrapOpenModel);
        generators.modelOutput.accept(bearTrapClosed, ModModelProvider::createBearTrapClosedModel);

        PropertyDispatch.C2<Direction, Boolean> bearTrapDispatch =
            PropertyDispatch.properties(BearTrapBlock.FACING, BearTrapBlock.OPEN);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            VariantProperties.Rotation rot = rotationFor(dir);
            bearTrapDispatch.select(
                dir,
                Boolean.TRUE,
                Variant.variant()
                    .with(VariantProperties.MODEL, bearTrapOpen)
                    .with(VariantProperties.Y_ROT, rot)
            );
            bearTrapDispatch.select(
                dir,
                Boolean.FALSE,
                Variant.variant()
                    .with(VariantProperties.MODEL, bearTrapClosed)
                    .with(VariantProperties.Y_ROT, rot)
            );
        }
        generators.blockStateOutput.accept(
            MultiVariantGenerator.multiVariant(ModBlocks.BEAR_TRAP).with(bearTrapDispatch)
        );
        generators.delegateItemModel(ModBlocks.BEAR_TRAP, bearTrapOpen);

        // === Stage 2 ===
        ResourceLocation liquidXpModel = ModelTemplates.PARTICLE_ONLY.create(
            ModBlocks.LIQUID_XP,
            TextureMapping.particle(OpenBlocks.id("block/xp_juice_still")),
            generators.modelOutput
        );
        generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(ModBlocks.LIQUID_XP, liquidXpModel));

        generators.createTrivialCube(ModBlocks.TANK);

        ResourceLocation vacuumModel = OpenBlocks.id("block/vacuum_hopper");
        generators.modelOutput.accept(
            vacuumModel,
            () -> createSingleBoxBlockModel(2, 2, 2, 14, 14, 14, "openblocks:block/vacuum_hopper")
        );
        generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(ModBlocks.VACUUM_HOPPER, vacuumModel));
        generators.delegateItemModel(ModBlocks.VACUUM_HOPPER, vacuumModel);

        ResourceLocation xpDrainModel = OpenBlocks.id("block/xp_drain");
        generators.modelOutput.accept(
            xpDrainModel,
            () -> createSingleBoxBlockModel(0, 0, 0, 16, 1, 16, "openblocks:block/xp_drain")
        );
        generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(ModBlocks.XP_DRAIN, xpDrainModel));
        generators.delegateItemModel(ModBlocks.XP_DRAIN, xpDrainModel);

        ResourceLocation xpShowerModel = OpenBlocks.id("block/xp_shower");
        generators.modelOutput.accept(
            xpShowerModel,
            () -> createSingleBoxBlockModel(6, 6, 8, 10, 10, 16, "openblocks:block/xp_shower")
        );
        generators.blockStateOutput.accept(
            MultiVariantGenerator.multiVariant(
                ModBlocks.XP_SHOWER,
                Variant.variant().with(VariantProperties.MODEL, xpShowerModel)
            ).with(BlockModelGenerators.createHorizontalFacingDispatch())
        );
        generators.delegateItemModel(ModBlocks.XP_SHOWER, xpShowerModel);

        // === Stage 3 ===
        ResourceLocation graveModel = OpenBlocks.id("block/grave");
        generators.modelOutput.accept(graveModel, ModModelProvider::createGraveModel);
        generators.blockStateOutput.accept(
            MultiVariantGenerator.multiVariant(
                ModBlocks.GRAVE,
                Variant.variant().with(VariantProperties.MODEL, graveModel)
            ).with(BlockModelGenerators.createHorizontalFacingDispatch())
        );
        generators.delegateItemModel(ModBlocks.GRAVE, graveModel);

        // === Stage 4 ===
        ResourceLocation guideModel = ModelTemplates.CUBE_ALL.create(
            ModBlocks.BUILDING_GUIDE,
            TextureMapping.cube(OpenBlocks.id("block/guide")),
            generators.modelOutput
        );
        generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(ModBlocks.BUILDING_GUIDE, guideModel));
        generators.delegateItemModel(ModBlocks.BUILDING_GUIDE, guideModel);

        ResourceLocation enhancedGuideModel = ModelTemplates.CUBE_ALL.create(
            ModBlocks.ENHANCED_BUILDING_GUIDE,
            TextureMapping.cube(OpenBlocks.id("block/guide_new")),
            generators.modelOutput
        );
        generators.blockStateOutput.accept(
            BlockModelGenerators.createSimpleBlock(ModBlocks.ENHANCED_BUILDING_GUIDE, enhancedGuideModel)
        );
        generators.delegateItemModel(ModBlocks.ENHANCED_BUILDING_GUIDE, enhancedGuideModel);

        generators.createTrivialCube(ModBlocks.CANVAS);

        TextureMapping paintMixerTextures = new TextureMapping()
            .put(TextureSlot.BOTTOM, OpenBlocks.id("block/paint_can_bottom"))
            .put(TextureSlot.SIDE, OpenBlocks.id("block/paint_mixer"))
            .put(TextureSlot.TOP, OpenBlocks.id("block/paint_can_top"));
        ResourceLocation paintMixerModel = ModelTemplates.CUBE_BOTTOM_TOP.create(
            ModBlocks.PAINT_MIXER,
            paintMixerTextures,
            generators.modelOutput
        );
        generators.blockStateOutput.accept(
            MultiVariantGenerator.multiVariant(
                ModBlocks.PAINT_MIXER,
                Variant.variant().with(VariantProperties.MODEL, paintMixerModel)
            ).with(BlockModelGenerators.createHorizontalFacingDispatch())
        );
        generators.delegateItemModel(ModBlocks.PAINT_MIXER, paintMixerModel);

        ResourceLocation skyInactiveModel = OpenBlocks.id("block/sky_inactive");
        ModelTemplates.CUBE_ALL.create(
            skyInactiveModel,
            TextureMapping.cube(skyInactiveModel),
            generators.modelOutput
        );
        registerSkyBlockState(generators, ModBlocks.SKY_BLOCK, skyInactiveModel);
        registerSkyBlockState(generators, ModBlocks.INVERTED_SKY_BLOCK, skyInactiveModel);

        ResourceLocation trophyModel = OpenBlocks.id("block/trophy");
        generators.modelOutput.accept(trophyModel, ModModelProvider::createTrophyModel);
        generators.blockStateOutput.accept(
            MultiVariantGenerator.multiVariant(
                ModBlocks.TROPHY,
                Variant.variant().with(VariantProperties.MODEL, trophyModel)
            ).with(BlockModelGenerators.createHorizontalFacingDispatch())
        );
        generators.delegateItemModel(ModBlocks.TROPHY, trophyModel);

        // === Stage 5 ===
        ResourceLocation xpBottlerModel = ModelTemplates.CUBE_ORIENTABLE_TOP_BOTTOM.create(
            ModBlocks.XP_BOTTLER,
            new TextureMapping()
                .put(TextureSlot.FRONT, OpenBlocks.id("block/xp_bottler_front"))
                .put(TextureSlot.SIDE, OpenBlocks.id("block/xp_bottler_sides"))
                .put(TextureSlot.TOP, OpenBlocks.id("block/xp_bottler_top"))
                .put(TextureSlot.BOTTOM, OpenBlocks.id("block/xp_bottler_bottom")),
            generators.modelOutput
        );
        generators.blockStateOutput.accept(
            MultiVariantGenerator.multiVariant(
                ModBlocks.XP_BOTTLER,
                Variant.variant().with(VariantProperties.MODEL, xpBottlerModel)
            ).with(BlockModelGenerators.createHorizontalFacingDispatch())
        );
        generators.delegateItemModel(ModBlocks.XP_BOTTLER, xpBottlerModel);

        ResourceLocation autoAnvilModel = ModelTemplates.CUBE_ALL.create(
            ModBlocks.AUTO_ANVIL,
            TextureMapping.cube(OpenBlocks.id("block/auto_anvil")),
            generators.modelOutput
        );
        generators.blockStateOutput.accept(
            MultiVariantGenerator.multiVariant(
                ModBlocks.AUTO_ANVIL,
                Variant.variant().with(VariantProperties.MODEL, autoAnvilModel)
            ).with(BlockModelGenerators.createHorizontalFacingDispatch())
        );
        generators.delegateItemModel(ModBlocks.AUTO_ANVIL, autoAnvilModel);

        ResourceLocation autoEnchantModel = OpenBlocks.id("block/auto_enchantment_table");
        generators.modelOutput.accept(autoEnchantModel, ModModelProvider::createAutoEnchantmentTableModel);
        generators.blockStateOutput.accept(
            BlockModelGenerators.createSimpleBlock(ModBlocks.AUTO_ENCHANTMENT_TABLE, autoEnchantModel)
        );
        generators.delegateItemModel(ModBlocks.AUTO_ENCHANTMENT_TABLE, autoEnchantModel);

        ResourceLocation sprinklerModel = OpenBlocks.id("block/sprinkler");
        generators.modelOutput.accept(
            sprinklerModel,
            () -> createSingleBoxBlockModel(2, 0, 2, 14, 6, 14, "openblocks:block/sprinkler")
        );
        generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(ModBlocks.SPRINKLER, sprinklerModel));
        generators.delegateItemModel(ModBlocks.SPRINKLER, sprinklerModel);

        ResourceLocation breakerInactive = ModelTemplates.CUBE_ORIENTABLE.createWithSuffix(
            ModBlocks.BLOCK_BREAKER,
            "_inactive",
            new TextureMapping()
                .put(TextureSlot.FRONT, OpenBlocks.id("block/block_breaker_inactive"))
                .put(TextureSlot.SIDE, OpenBlocks.id("block/block_breaker_side"))
                .put(TextureSlot.TOP, OpenBlocks.id("block/block_breaker_back")),
            generators.modelOutput
        );
        ResourceLocation breakerActive = ModelTemplates.CUBE_ORIENTABLE.createWithSuffix(
            ModBlocks.BLOCK_BREAKER,
            "_active",
            new TextureMapping()
                .put(TextureSlot.FRONT, OpenBlocks.id("block/block_breaker_active"))
                .put(TextureSlot.SIDE, OpenBlocks.id("block/block_breaker_side"))
                .put(TextureSlot.TOP, OpenBlocks.id("block/block_breaker_back")),
            generators.modelOutput
        );
        PropertyDispatch.C2<Direction, Boolean> breakerDispatch =
            PropertyDispatch.properties(BlockBreakerBlock.FACING, BlockBreakerBlock.POWERED);
        for (Direction dir : Direction.values()) {
            breakerDispatch.select(dir, Boolean.FALSE, applyDirectionalRotation(Variant.variant().with(VariantProperties.MODEL, breakerInactive), dir));
            breakerDispatch.select(dir, Boolean.TRUE, applyDirectionalRotation(Variant.variant().with(VariantProperties.MODEL, breakerActive), dir));
        }
        generators.blockStateOutput.accept(
            MultiVariantGenerator.multiVariant(ModBlocks.BLOCK_BREAKER).with(breakerDispatch)
        );
        generators.delegateItemModel(ModBlocks.BLOCK_BREAKER, breakerInactive);

        ResourceLocation placerModel = ModelTemplates.CUBE_ORIENTABLE.create(
            ModBlocks.BLOCK_PLACER,
            new TextureMapping()
                .put(TextureSlot.FRONT, OpenBlocks.id("block/block_placer_front"))
                .put(TextureSlot.SIDE, OpenBlocks.id("block/block_placer_side"))
                .put(TextureSlot.TOP, OpenBlocks.id("block/block_placer_back")),
            generators.modelOutput
        );
        PropertyDispatch.C2<Direction, Boolean> placerDispatch =
            PropertyDispatch.properties(BlockPlacerBlock.FACING, BlockPlacerBlock.POWERED);
        for (Direction dir : Direction.values()) {
            placerDispatch.select(dir, Boolean.FALSE, applyDirectionalRotation(Variant.variant().with(VariantProperties.MODEL, placerModel), dir));
            placerDispatch.select(dir, Boolean.TRUE, applyDirectionalRotation(Variant.variant().with(VariantProperties.MODEL, placerModel), dir));
        }
        generators.blockStateOutput.accept(
            MultiVariantGenerator.multiVariant(ModBlocks.BLOCK_PLACER).with(placerDispatch)
        );
        generators.delegateItemModel(ModBlocks.BLOCK_PLACER, placerModel);

        ResourceLocation cannonModel = ModelTemplates.CUBE_ALL.create(
            ModBlocks.ITEM_CANNON,
            TextureMapping.cube(OpenBlocks.id("block/cannon")),
            generators.modelOutput
        );
        generators.blockStateOutput.accept(
            MultiVariantGenerator.multiVariant(ModBlocks.ITEM_CANNON).with(
                PropertyDispatch.property(com.openblocks.feature.utility.ItemCannonBlock.POWERED)
                    .select(Boolean.FALSE, Variant.variant().with(VariantProperties.MODEL, cannonModel))
                    .select(Boolean.TRUE, Variant.variant().with(VariantProperties.MODEL, cannonModel))
            )
        );
        generators.delegateItemModel(ModBlocks.ITEM_CANNON, cannonModel);

        ResourceLocation bigButtonModel = OpenBlocks.id("block/big_button");
        generators.modelOutput.accept(
            bigButtonModel,
            () -> createSingleBoxBlockModel(2, 0, 2, 14, 3, 14, "openblocks:block/path")
        );
        PropertyDispatch.C3<AttachFace, Direction, Boolean> bigButtonDispatch =
            PropertyDispatch.properties(BigButtonBlock.FACE, BigButtonBlock.FACING, BigButtonBlock.POWERED);
        for (AttachFace face : AttachFace.values()) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                bigButtonDispatch.select(face, dir, Boolean.FALSE, Variant.variant().with(VariantProperties.MODEL, bigButtonModel));
                bigButtonDispatch.select(face, dir, Boolean.TRUE, Variant.variant().with(VariantProperties.MODEL, bigButtonModel));
            }
        }
        generators.blockStateOutput.accept(
            MultiVariantGenerator.multiVariant(ModBlocks.BIG_BUTTON).with(bigButtonDispatch)
        );
        generators.delegateItemModel(ModBlocks.BIG_BUTTON, bigButtonModel);

        ResourceLocation targetModel = ModelTemplates.CUBE_ORIENTABLE.create(
            ModBlocks.TARGET,
            new TextureMapping()
                .put(TextureSlot.FRONT, OpenBlocks.id("block/target_front"))
                .put(TextureSlot.SIDE, OpenBlocks.id("block/target_leg"))
                .put(TextureSlot.TOP, OpenBlocks.id("block/target_back")),
            generators.modelOutput
        );
        PropertyDispatch.C2<Direction, Integer> targetDispatch =
            PropertyDispatch.properties(TargetBlock.FACING, TargetBlock.POWER);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            VariantProperties.Rotation rot = rotationFor(dir);
            for (int power = 0; power <= 15; power++) {
                targetDispatch.select(
                    dir,
                    power,
                    Variant.variant()
                        .with(VariantProperties.MODEL, targetModel)
                        .with(VariantProperties.Y_ROT, rot)
                );
            }
        }
        generators.blockStateOutput.accept(
            MultiVariantGenerator.multiVariant(ModBlocks.TARGET).with(targetDispatch)
        );
        generators.delegateItemModel(ModBlocks.TARGET, targetModel);

        ResourceLocation pathModel = OpenBlocks.id("block/path");
        generators.modelOutput.accept(
            pathModel,
            () -> createSingleBoxBlockModel(0, 0, 0, 16, 1.5, 16, "openblocks:block/path")
        );
        generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(ModBlocks.PATH, pathModel));
        generators.delegateItemModel(ModBlocks.PATH, pathModel);

        ResourceLocation ropeLadderModel = OpenBlocks.id("block/rope_ladder");
        generators.modelOutput.accept(
            ropeLadderModel,
            () -> createSingleBoxBlockModel(0, 0, 13, 16, 16, 16, "openblocks:block/rope_ladder")
        );
        generators.blockStateOutput.accept(
            MultiVariantGenerator.multiVariant(
                ModBlocks.ROPE_LADDER,
                Variant.variant().with(VariantProperties.MODEL, ropeLadderModel)
            ).with(BlockModelGenerators.createHorizontalFacingDispatch())
        );
        generators.delegateItemModel(ModBlocks.ROPE_LADDER, ropeLadderModel);

        ResourceLocation slimalizerOff = ModelTemplates.CUBE_ALL.createWithSuffix(
            ModBlocks.SLIMALIZER,
            "_off",
            TextureMapping.cube(OpenBlocks.id("item/slimeoff")),
            generators.modelOutput
        );
        ResourceLocation slimalizerOn = ModelTemplates.CUBE_ALL.createWithSuffix(
            ModBlocks.SLIMALIZER,
            "_on",
            TextureMapping.cube(OpenBlocks.id("item/slimeon")),
            generators.modelOutput
        );
        generators.blockStateOutput.accept(
            MultiVariantGenerator.multiVariant(ModBlocks.SLIMALIZER).with(
                PropertyDispatch.property(SlimalizerBlock.POWERED)
                    .select(Boolean.FALSE, Variant.variant().with(VariantProperties.MODEL, slimalizerOff))
                    .select(Boolean.TRUE, Variant.variant().with(VariantProperties.MODEL, slimalizerOn))
            )
        );
        generators.delegateItemModel(ModBlocks.SLIMALIZER, slimalizerOff);

        ResourceLocation healModel = ModelTemplates.CUBE_ALL.create(
            ModBlocks.HEAL_BLOCK,
            TextureMapping.cube(OpenBlocks.id("block/heal")),
            generators.modelOutput
        );
        generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(ModBlocks.HEAL_BLOCK, healModel));
        generators.delegateItemModel(ModBlocks.HEAL_BLOCK, healModel);

        ResourceLocation projectorModel = OpenBlocks.id("block/projector");
        generators.modelOutput.accept(
            projectorModel,
            () -> createSingleBoxBlockModel(0, 0, 0, 16, 8, 16, "openblocks:block/projector")
        );
        generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(ModBlocks.PROJECTOR, projectorModel));
        generators.delegateItemModel(ModBlocks.PROJECTOR, projectorModel);
    }

    @Override
    public void generateItemModels(ItemModelGenerators generators) {
        generators.generateFlatItem(ModItems.SPONGE_ON_A_STICK, ModelTemplates.FLAT_HANDHELD_ITEM);
        ModelTemplates.FLAT_ITEM.create(
            ModelLocationUtils.getModelLocation(ModItems.LIQUID_XP_BUCKET),
            TextureMapping.layer0(OpenBlocks.id("item/xp_bucket")),
            generators.output
        );

        generators.generateFlatItem(ModItems.GLIDER_WING, ModelTemplates.FLAT_ITEM);
        generators.generateFlatItem(ModItems.HANG_GLIDER, ModelTemplates.FLAT_ITEM);
        generators.generateFlatItem(ModItems.LUGGAGE, ModelTemplates.FLAT_ITEM);
        generators.generateFlatItem(ModItems.SLEEPING_BAG, ModelTemplates.FLAT_ITEM);
        generators.generateFlatItem(ModItems.DEV_NULL, ModelTemplates.FLAT_ITEM);

        ModelTemplates.TWO_LAYERED_ITEM.create(
            ModelLocationUtils.getModelLocation(ModItems.PAINT_CAN),
            TextureMapping.layered(OpenBlocks.id("block/paint_can_front"), OpenBlocks.id("block/paint_can_side")),
            generators.output
        );
        ModelTemplates.TWO_LAYERED_ITEM.create(
            ModelLocationUtils.getModelLocation(ModItems.PAINT_BRUSH),
            TextureMapping.layered(OpenBlocks.id("item/paintbrush_handle"), OpenBlocks.id("item/paintbrush_paint")),
            generators.output
        );
        generators.generateFlatItem(ModItems.SQUEEGEE, ModelTemplates.FLAT_ITEM);

        generators.generateFlatItem(ModItems.POINTER, ModelTemplates.FLAT_ITEM);
        generators.generateFlatItem(ModItems.CURSOR, ModelTemplates.FLAT_ITEM);
        generators.generateFlatItem(ModItems.SONIC_GLASSES, ModelTemplates.FLAT_ITEM);
        ModelTemplates.FLAT_ITEM.create(
            ModelLocationUtils.getModelLocation(ModItems.GOLDEN_EGG),
            TextureMapping.layer0(OpenBlocks.id("block/egg")),
            generators.output
        );
        ModelTemplates.FLAT_ITEM.create(
            ModelLocationUtils.getModelLocation(ModItems.CARTOGRAPHER),
            TextureMapping.layer0(OpenBlocks.id("item/assistant_cartographer")),
            generators.output
        );
    }

    private static VariantProperties.Rotation rotationFor(Direction dir) {
        return switch (dir) {
            case NORTH -> VariantProperties.Rotation.R0;
            case EAST -> VariantProperties.Rotation.R90;
            case SOUTH -> VariantProperties.Rotation.R180;
            case WEST -> VariantProperties.Rotation.R270;
            default -> VariantProperties.Rotation.R0;
        };
    }

    private static Variant applyDirectionalRotation(Variant variant, Direction dir) {
        return switch (dir) {
            case UP -> variant;
            case DOWN -> variant.with(VariantProperties.X_ROT, VariantProperties.Rotation.R180);
            case NORTH -> variant.with(VariantProperties.X_ROT, VariantProperties.Rotation.R90);
            case EAST -> variant.with(VariantProperties.X_ROT, VariantProperties.Rotation.R90)
                .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90);
            case SOUTH -> variant.with(VariantProperties.X_ROT, VariantProperties.Rotation.R90)
                .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180);
            case WEST -> variant.with(VariantProperties.X_ROT, VariantProperties.Rotation.R90)
                .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270);
        };
    }

    private static JsonObject createAutoEnchantmentTableModel() {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:block/block");

        JsonObject textures = new JsonObject();
        textures.addProperty("bottom", "openblocks:block/auto_enchantment_table_bottom");
        textures.addProperty("side", "openblocks:block/auto_enchantment_table");
        textures.addProperty("top", "openblocks:block/auto_enchantment_table_top");
        textures.addProperty("particle", "#side");
        root.add("textures", textures);

        JsonObject element = new JsonObject();
        element.add("from", toVecArray(0, 0, 0));
        element.add("to", toVecArray(16, 12, 16));
        JsonObject faces = new JsonObject();
        for (Direction dir : Direction.values()) {
            JsonObject face = new JsonObject();
            String tex = switch (dir) {
                case DOWN -> "#bottom";
                case UP -> "#top";
                default -> "#side";
            };
            face.addProperty("texture", tex);
            faces.add(dir.getName(), face);
        }
        element.add("faces", faces);

        JsonArray elements = new JsonArray();
        elements.add(element);
        root.add("elements", elements);
        return root;
    }

    private static JsonObject createParentedModel(ResourceLocation parent) {
        JsonObject root = new JsonObject();
        root.addProperty("parent", parent.toString());
        return root;
    }

    private static JsonObject createSingleBoxBlockModel(
        double fromX, double fromY, double fromZ,
        double toX, double toY, double toZ,
        String texture
    ) {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:block/block");

        JsonObject textures = new JsonObject();
        textures.addProperty("all", texture);
        textures.addProperty("particle", "#all");
        root.add("textures", textures);

        JsonArray elements = new JsonArray();
        elements.add(createBoxElement(fromX, fromY, fromZ, toX, toY, toZ, "#all", false, -1));
        root.add("elements", elements);
        return root;
    }

    private static JsonObject createElevatorBaseModel() {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:block/block");

        JsonObject textures = new JsonObject();
        textures.addProperty("all", "openblocks:block/elevator");
        textures.addProperty("particle", "#all");
        root.add("textures", textures);

        JsonArray elements = new JsonArray();
        elements.add(createBoxElement(0, 0, 0, 16, 16, 16, "#all", true, 0));
        root.add("elements", elements);
        return root;
    }

    private static JsonObject createBearTrapOpenModel() {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:block/block");

        JsonObject textures = new JsonObject();
        textures.addProperty("trap", "openblocks:block/beartrap");
        textures.addProperty("particle", "#trap");
        root.add("textures", textures);

        JsonArray elements = new JsonArray();
        elements.add(createBoxElement(1.6, 0.0, 1.6, 14.4, 1.5, 14.4, "#trap", false, -1));
        elements.add(createBoxElement(1.6, 1.5, 1.6, 4.6, 3.0, 14.4, "#trap", false, -1));
        elements.add(createBoxElement(11.4, 1.5, 1.6, 14.4, 3.0, 14.4, "#trap", false, -1));
        root.add("elements", elements);
        return root;
    }

    private static JsonObject createBearTrapClosedModel() {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:block/block");

        JsonObject textures = new JsonObject();
        textures.addProperty("trap", "openblocks:block/beartrap");
        textures.addProperty("particle", "#trap");
        root.add("textures", textures);

        JsonArray elements = new JsonArray();
        elements.add(createBoxElement(1.6, 0.0, 1.6, 14.4, 1.5, 14.4, "#trap", false, -1));
        elements.add(createBoxElement(4.5, 1.5, 2.0, 7.5, 6.4, 14.0, "#trap", false, -1));
        elements.add(createBoxElement(8.5, 1.5, 2.0, 11.5, 6.4, 14.0, "#trap", false, -1));
        root.add("elements", elements);
        return root;
    }

    private static void registerSkyBlockState(
        BlockModelGenerators generators,
        SkyBlock block,
        ResourceLocation modelId
    ) {
        generators.blockStateOutput.accept(
            MultiVariantGenerator.multiVariant(
                block,
                Variant.variant().with(VariantProperties.MODEL, modelId)
            ).with(
                PropertyDispatch.property(SkyBlock.POWERED)
                    .select(Boolean.FALSE, Variant.variant().with(VariantProperties.MODEL, modelId))
                    .select(Boolean.TRUE, Variant.variant().with(VariantProperties.MODEL, modelId))
            )
        );
        generators.delegateItemModel(block, modelId);
    }

    private static JsonObject createTrophyModel() {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:block/block");

        JsonObject textures = new JsonObject();
        textures.addProperty("all", "openblocks:block/trophy");
        textures.addProperty("particle", "#all");
        root.add("textures", textures);

        JsonArray elements = new JsonArray();
        elements.add(createBoxElement(2, 0, 2, 14, 3, 14, "#all", false, -1));
        elements.add(createBoxElement(4, 3, 4, 12, 5, 12, "#all", false, -1));
        root.add("elements", elements);
        return root;
    }

    private static JsonObject createGraveModel() {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:block/block");

        JsonObject textures = new JsonObject();
        textures.addProperty("base", "openblocks:block/grave_base");
        textures.addProperty("front", "openblocks:block/grave_front");
        textures.addProperty("back", "openblocks:block/grave_back");
        textures.addProperty("particle", "#base");
        root.add("textures", textures);

        JsonArray elements = new JsonArray();
        elements.add(createBoxElement(1.0, 0.0, 1.0, 15.0, 3.0, 15.0, "#base", false, -1));

        JsonObject slab = new JsonObject();
        slab.add("from", toVecArray(3.0, 3.0, 10.0));
        slab.add("to", toVecArray(13.0, 15.0, 14.0));
        JsonObject faces = new JsonObject();
        for (Direction dir : Direction.values()) {
            JsonObject face = new JsonObject();
            String tex = switch (dir) {
                case NORTH -> "#front";
                case SOUTH -> "#back";
                default -> "#base";
            };
            face.addProperty("texture", tex);
            faces.add(dir.getName(), face);
        }
        slab.add("faces", faces);
        elements.add(slab);

        root.add("elements", elements);
        return root;
    }

    private static JsonObject createBoxElement(
        double fromX, double fromY, double fromZ,
        double toX, double toY, double toZ,
        String textureRef,
        boolean cullface,
        int tintIndex
    ) {
        JsonObject element = new JsonObject();
        element.add("from", toVecArray(fromX, fromY, fromZ));
        element.add("to", toVecArray(toX, toY, toZ));

        JsonObject faces = new JsonObject();
        for (Direction dir : Direction.values()) {
            JsonObject face = new JsonObject();
            face.addProperty("texture", textureRef);
            if (cullface) {
                face.addProperty("cullface", dir.getName());
            }
            if (tintIndex >= 0) {
                face.addProperty("tintindex", tintIndex);
            }
            faces.add(dir.getName(), face);
        }
        element.add("faces", faces);
        return element;
    }

    private static JsonArray toVecArray(double x, double y, double z) {
        JsonArray arr = new JsonArray();
        arr.add(x);
        arr.add(y);
        arr.add(z);
        return arr;
    }
}
