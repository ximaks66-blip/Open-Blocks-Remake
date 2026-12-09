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
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.minecraft.core.Direction;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.properties.AttachFace;

/**
 * Generates blockstate, block model, and item model JSON files for Stages 1–3.
 */
public class ModModelProvider extends FabricModelProvider {
    public ModModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generators) {
        // === Stage 1 ===
        Identifier elevatorBase = OpenBlocks.id("block/elevator_base");
        generators.modelOutput.accept(elevatorBase, ModModelProvider::createElevatorBaseModel);

        for (DyeColor color : DyeColor.values()) {
            ElevatorBlock block = ModBlocks.ELEVATORS.get(color);
            Identifier modelId = OpenBlocks.id("block/" + color.getName() + "_elevator");
            generators.modelOutput.accept(modelId, () -> createParentedModel(elevatorBase));
            generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(modelId)));
            generators.registerSimpleItemModel(block, modelId);
        }

        generators.createTrivialCube(ModBlocks.SPONGE);

        TextureMapping fanTextures = new TextureMapping()
            .put(TextureSlot.FRONT, new Material(OpenBlocks.id("block/fan_blades")))
            .put(TextureSlot.SIDE, new Material(OpenBlocks.id("block/fan_frame")))
            .put(TextureSlot.TOP, new Material(OpenBlocks.id("block/fan_frame")));
        Identifier fanModel = ModelTemplates.CUBE_ORIENTABLE.create(ModBlocks.FAN, fanTextures, generators.modelOutput);
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(
                ModBlocks.FAN,
                BlockModelGenerators.plainVariant(fanModel)
            ).with(PropertyDispatch.modify(BlockStateProperties.HORIZONTAL_FACING).generate(ModModelProvider::rotationFor))
        );
        generators.registerSimpleItemModel(ModBlocks.FAN, fanModel);

        Identifier bearTrapOpen = OpenBlocks.id("block/bear_trap_open");
        Identifier bearTrapClosed = OpenBlocks.id("block/bear_trap_closed");
        generators.modelOutput.accept(bearTrapOpen, ModModelProvider::createBearTrapOpenModel);
        generators.modelOutput.accept(bearTrapClosed, ModModelProvider::createBearTrapClosedModel);

        PropertyDispatch.C2<net.minecraft.client.data.models.MultiVariant, Direction, Boolean> bearTrapDispatch =
            PropertyDispatch.initial(BearTrapBlock.FACING, BearTrapBlock.OPEN);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            VariantMutator rot = rotationFor(dir);
            bearTrapDispatch.select(
                dir,
                Boolean.TRUE,
                BlockModelGenerators.plainVariant(bearTrapOpen)
                    .with(rot)
            );
            bearTrapDispatch.select(
                dir,
                Boolean.FALSE,
                BlockModelGenerators.plainVariant(bearTrapClosed)
                    .with(rot)
            );
        }
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(ModBlocks.BEAR_TRAP).with(bearTrapDispatch)
        );
        generators.registerSimpleItemModel(ModBlocks.BEAR_TRAP, bearTrapOpen);

        // === Stage 2 ===
        Identifier liquidXpModel = ModelTemplates.PARTICLE_ONLY.create(
            ModBlocks.LIQUID_XP,
            TextureMapping.particle(new Material(OpenBlocks.id("block/xp_juice_still"))),
            generators.modelOutput
        );
        generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.LIQUID_XP, BlockModelGenerators.plainVariant(liquidXpModel)));

        generators.createTrivialCube(ModBlocks.TANK);

        Identifier vacuumModel = OpenBlocks.id("block/vacuum_hopper");
        generators.modelOutput.accept(
            vacuumModel,
            () -> createSingleBoxBlockModel(2, 2, 2, 14, 14, 14, "openblocks:block/vacuum_hopper")
        );
        generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.VACUUM_HOPPER, BlockModelGenerators.plainVariant(vacuumModel)));
        generators.registerSimpleItemModel(ModBlocks.VACUUM_HOPPER, vacuumModel);

        Identifier xpDrainModel = OpenBlocks.id("block/xp_drain");
        generators.modelOutput.accept(
            xpDrainModel,
            () -> createSingleBoxBlockModel(0, 0, 0, 16, 1, 16, "openblocks:block/xp_drain")
        );
        generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.XP_DRAIN, BlockModelGenerators.plainVariant(xpDrainModel)));
        generators.registerSimpleItemModel(ModBlocks.XP_DRAIN, xpDrainModel);

        Identifier xpShowerModel = OpenBlocks.id("block/xp_shower");
        generators.modelOutput.accept(
            xpShowerModel,
            () -> createSingleBoxBlockModel(6, 6, 8, 10, 10, 16, "openblocks:block/xp_shower")
        );
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(
                ModBlocks.XP_SHOWER,
                BlockModelGenerators.plainVariant(xpShowerModel)
            ).with(PropertyDispatch.modify(BlockStateProperties.HORIZONTAL_FACING).generate(ModModelProvider::rotationFor))
        );
        generators.registerSimpleItemModel(ModBlocks.XP_SHOWER, xpShowerModel);

        // === Stage 3 ===
        Identifier graveModel = OpenBlocks.id("block/grave");
        generators.modelOutput.accept(graveModel, ModModelProvider::createGraveModel);
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(
                ModBlocks.GRAVE,
                BlockModelGenerators.plainVariant(graveModel)
            ).with(PropertyDispatch.modify(BlockStateProperties.HORIZONTAL_FACING).generate(ModModelProvider::rotationFor))
        );
        generators.registerSimpleItemModel(ModBlocks.GRAVE, graveModel);

        // === Stage 4 ===
        Identifier guideModel = ModelTemplates.CUBE_ALL.create(
            ModBlocks.BUILDING_GUIDE,
            TextureMapping.cube(new Material(OpenBlocks.id("block/guide"))),
            generators.modelOutput
        );
        generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.BUILDING_GUIDE, BlockModelGenerators.plainVariant(guideModel)));
        generators.registerSimpleItemModel(ModBlocks.BUILDING_GUIDE, guideModel);

        Identifier enhancedGuideModel = ModelTemplates.CUBE_ALL.create(
            ModBlocks.ENHANCED_BUILDING_GUIDE,
            TextureMapping.cube(new Material(OpenBlocks.id("block/guide_new"))),
            generators.modelOutput
        );
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(ModBlocks.ENHANCED_BUILDING_GUIDE, BlockModelGenerators.plainVariant(enhancedGuideModel))
        );
        generators.registerSimpleItemModel(ModBlocks.ENHANCED_BUILDING_GUIDE, enhancedGuideModel);

        generators.createTrivialCube(ModBlocks.CANVAS);

        TextureMapping paintMixerTextures = new TextureMapping()
            .put(TextureSlot.BOTTOM, new Material(OpenBlocks.id("block/paint_can_bottom")))
            .put(TextureSlot.SIDE, new Material(OpenBlocks.id("block/paint_mixer")))
            .put(TextureSlot.TOP, new Material(OpenBlocks.id("block/paint_can_top")));
        Identifier paintMixerModel = ModelTemplates.CUBE_BOTTOM_TOP.create(
            ModBlocks.PAINT_MIXER,
            paintMixerTextures,
            generators.modelOutput
        );
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(
                ModBlocks.PAINT_MIXER,
                BlockModelGenerators.plainVariant(paintMixerModel)
            ).with(PropertyDispatch.modify(BlockStateProperties.HORIZONTAL_FACING).generate(ModModelProvider::rotationFor))
        );
        generators.registerSimpleItemModel(ModBlocks.PAINT_MIXER, paintMixerModel);

        Identifier skyInactiveModel = OpenBlocks.id("block/sky_inactive");
        ModelTemplates.CUBE_ALL.create(
            skyInactiveModel,
            TextureMapping.cube(new Material(skyInactiveModel)),
            generators.modelOutput
        );
        registerSkyBlockState(generators, ModBlocks.SKY_BLOCK, skyInactiveModel);
        registerSkyBlockState(generators, ModBlocks.INVERTED_SKY_BLOCK, skyInactiveModel);

        Identifier trophyModel = OpenBlocks.id("block/trophy");
        generators.modelOutput.accept(trophyModel, ModModelProvider::createTrophyModel);
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(
                ModBlocks.TROPHY,
                BlockModelGenerators.plainVariant(trophyModel)
            ).with(PropertyDispatch.modify(BlockStateProperties.HORIZONTAL_FACING).generate(ModModelProvider::rotationFor))
        );
        generators.registerSimpleItemModel(ModBlocks.TROPHY, trophyModel);

        // === Stage 5 ===
        Identifier xpBottlerModel = ModelTemplates.CUBE_ORIENTABLE_TOP_BOTTOM.create(
            ModBlocks.XP_BOTTLER,
            new TextureMapping()
                .put(TextureSlot.FRONT, new Material(OpenBlocks.id("block/xp_bottler_front")))
                .put(TextureSlot.SIDE, new Material(OpenBlocks.id("block/xp_bottler_sides")))
                .put(TextureSlot.TOP, new Material(OpenBlocks.id("block/xp_bottler_top")))
                .put(TextureSlot.BOTTOM, new Material(OpenBlocks.id("block/xp_bottler_bottom"))),
            generators.modelOutput
        );
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(
                ModBlocks.XP_BOTTLER,
                BlockModelGenerators.plainVariant(xpBottlerModel)
            ).with(PropertyDispatch.modify(BlockStateProperties.HORIZONTAL_FACING).generate(ModModelProvider::rotationFor))
        );
        generators.registerSimpleItemModel(ModBlocks.XP_BOTTLER, xpBottlerModel);

        Identifier autoAnvilModel = ModelTemplates.CUBE_ALL.create(
            ModBlocks.AUTO_ANVIL,
            TextureMapping.cube(new Material(OpenBlocks.id("block/auto_anvil"))),
            generators.modelOutput
        );
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(
                ModBlocks.AUTO_ANVIL,
                BlockModelGenerators.plainVariant(autoAnvilModel)
            ).with(PropertyDispatch.modify(BlockStateProperties.HORIZONTAL_FACING).generate(ModModelProvider::rotationFor))
        );
        generators.registerSimpleItemModel(ModBlocks.AUTO_ANVIL, autoAnvilModel);

        Identifier autoEnchantModel = OpenBlocks.id("block/auto_enchantment_table");
        generators.modelOutput.accept(autoEnchantModel, ModModelProvider::createAutoEnchantmentTableModel);
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(ModBlocks.AUTO_ENCHANTMENT_TABLE, BlockModelGenerators.plainVariant(autoEnchantModel))
        );
        generators.registerSimpleItemModel(ModBlocks.AUTO_ENCHANTMENT_TABLE, autoEnchantModel);

        Identifier sprinklerModel = OpenBlocks.id("block/sprinkler");
        generators.modelOutput.accept(
            sprinklerModel,
            () -> createSingleBoxBlockModel(2, 0, 2, 14, 6, 14, "openblocks:block/sprinkler")
        );
        generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.SPRINKLER, BlockModelGenerators.plainVariant(sprinklerModel)));
        generators.registerSimpleItemModel(ModBlocks.SPRINKLER, sprinklerModel);

        Identifier breakerInactive = ModelTemplates.CUBE_ORIENTABLE.createWithSuffix(
            ModBlocks.BLOCK_BREAKER,
            "_inactive",
            new TextureMapping()
                .put(TextureSlot.FRONT, new Material(OpenBlocks.id("block/block_breaker_inactive")))
                .put(TextureSlot.SIDE, new Material(OpenBlocks.id("block/block_breaker_side")))
                .put(TextureSlot.TOP, new Material(OpenBlocks.id("block/block_breaker_back"))),
            generators.modelOutput
        );
        Identifier breakerActive = ModelTemplates.CUBE_ORIENTABLE.createWithSuffix(
            ModBlocks.BLOCK_BREAKER,
            "_active",
            new TextureMapping()
                .put(TextureSlot.FRONT, new Material(OpenBlocks.id("block/block_breaker_active")))
                .put(TextureSlot.SIDE, new Material(OpenBlocks.id("block/block_breaker_side")))
                .put(TextureSlot.TOP, new Material(OpenBlocks.id("block/block_breaker_back"))),
            generators.modelOutput
        );
        PropertyDispatch.C2<net.minecraft.client.data.models.MultiVariant, Direction, Boolean> breakerDispatch =
            PropertyDispatch.initial(BlockBreakerBlock.FACING, BlockBreakerBlock.POWERED);
        for (Direction dir : Direction.values()) {
            breakerDispatch.select(dir, Boolean.FALSE, applyDirectionalRotation(BlockModelGenerators.plainVariant(breakerInactive), dir));
            breakerDispatch.select(dir, Boolean.TRUE, applyDirectionalRotation(BlockModelGenerators.plainVariant(breakerActive), dir));
        }
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(ModBlocks.BLOCK_BREAKER).with(breakerDispatch)
        );
        generators.registerSimpleItemModel(ModBlocks.BLOCK_BREAKER, breakerInactive);

        Identifier placerModel = ModelTemplates.CUBE_ORIENTABLE.create(
            ModBlocks.BLOCK_PLACER,
            new TextureMapping()
                .put(TextureSlot.FRONT, new Material(OpenBlocks.id("block/block_placer_front")))
                .put(TextureSlot.SIDE, new Material(OpenBlocks.id("block/block_placer_side")))
                .put(TextureSlot.TOP, new Material(OpenBlocks.id("block/block_placer_back"))),
            generators.modelOutput
        );
        PropertyDispatch.C2<net.minecraft.client.data.models.MultiVariant, Direction, Boolean> placerDispatch =
            PropertyDispatch.initial(BlockPlacerBlock.FACING, BlockPlacerBlock.POWERED);
        for (Direction dir : Direction.values()) {
            placerDispatch.select(dir, Boolean.FALSE, applyDirectionalRotation(BlockModelGenerators.plainVariant(placerModel), dir));
            placerDispatch.select(dir, Boolean.TRUE, applyDirectionalRotation(BlockModelGenerators.plainVariant(placerModel), dir));
        }
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(ModBlocks.BLOCK_PLACER).with(placerDispatch)
        );
        generators.registerSimpleItemModel(ModBlocks.BLOCK_PLACER, placerModel);

        Identifier cannonModel = ModelTemplates.CUBE_ALL.create(
            ModBlocks.ITEM_CANNON,
            TextureMapping.cube(new Material(OpenBlocks.id("block/cannon"))),
            generators.modelOutput
        );
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(ModBlocks.ITEM_CANNON).with(
                PropertyDispatch.initial(com.openblocks.feature.utility.ItemCannonBlock.POWERED)
                    .select(Boolean.FALSE, BlockModelGenerators.plainVariant(cannonModel))
                    .select(Boolean.TRUE, BlockModelGenerators.plainVariant(cannonModel))
            )
        );
        generators.registerSimpleItemModel(ModBlocks.ITEM_CANNON, cannonModel);

        Identifier bigButtonModel = OpenBlocks.id("block/big_button");
        generators.modelOutput.accept(
            bigButtonModel,
            () -> createSingleBoxBlockModel(2, 0, 2, 14, 3, 14, "openblocks:block/path")
        );
        PropertyDispatch.C3<net.minecraft.client.data.models.MultiVariant, AttachFace, Direction, Boolean> bigButtonDispatch =
            PropertyDispatch.initial(BigButtonBlock.FACE, BigButtonBlock.FACING, BigButtonBlock.POWERED);
        for (AttachFace face : AttachFace.values()) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                bigButtonDispatch.select(face, dir, Boolean.FALSE, BlockModelGenerators.plainVariant(bigButtonModel));
                bigButtonDispatch.select(face, dir, Boolean.TRUE, BlockModelGenerators.plainVariant(bigButtonModel));
            }
        }
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(ModBlocks.BIG_BUTTON).with(bigButtonDispatch)
        );
        generators.registerSimpleItemModel(ModBlocks.BIG_BUTTON, bigButtonModel);

        Identifier targetModel = ModelTemplates.CUBE_ORIENTABLE.create(
            ModBlocks.TARGET,
            new TextureMapping()
                .put(TextureSlot.FRONT, new Material(OpenBlocks.id("block/target_front")))
                .put(TextureSlot.SIDE, new Material(OpenBlocks.id("block/target_leg")))
                .put(TextureSlot.TOP, new Material(OpenBlocks.id("block/target_back"))),
            generators.modelOutput
        );
        PropertyDispatch.C2<net.minecraft.client.data.models.MultiVariant, Direction, Integer> targetDispatch =
            PropertyDispatch.initial(TargetBlock.FACING, TargetBlock.POWER);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            VariantMutator rot = rotationFor(dir);
            for (int power = 0; power <= 15; power++) {
                targetDispatch.select(
                    dir,
                    power,
                    BlockModelGenerators.plainVariant(targetModel)
                        .with(rot)
                );
            }
        }
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(ModBlocks.TARGET).with(targetDispatch)
        );
        generators.registerSimpleItemModel(ModBlocks.TARGET, targetModel);

        Identifier pathModel = OpenBlocks.id("block/path");
        generators.modelOutput.accept(
            pathModel,
            () -> createSingleBoxBlockModel(0, 0, 0, 16, 1.5, 16, "openblocks:block/path")
        );
        generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.PATH, BlockModelGenerators.plainVariant(pathModel)));
        generators.registerSimpleItemModel(ModBlocks.PATH, pathModel);

        Identifier ropeLadderModel = OpenBlocks.id("block/rope_ladder");
        generators.modelOutput.accept(
            ropeLadderModel,
            () -> createSingleBoxBlockModel(0, 0, 13, 16, 16, 16, "openblocks:block/rope_ladder")
        );
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(
                ModBlocks.ROPE_LADDER,
                BlockModelGenerators.plainVariant(ropeLadderModel)
            ).with(PropertyDispatch.modify(BlockStateProperties.HORIZONTAL_FACING).generate(ModModelProvider::rotationFor))
        );
        generators.registerSimpleItemModel(ModBlocks.ROPE_LADDER, ropeLadderModel);

        Identifier slimalizerOff = ModelTemplates.CUBE_ALL.createWithSuffix(
            ModBlocks.SLIMALIZER,
            "_off",
            TextureMapping.cube(new Material(OpenBlocks.id("item/slimeoff"))),
            generators.modelOutput
        );
        Identifier slimalizerOn = ModelTemplates.CUBE_ALL.createWithSuffix(
            ModBlocks.SLIMALIZER,
            "_on",
            TextureMapping.cube(new Material(OpenBlocks.id("item/slimeon"))),
            generators.modelOutput
        );
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(ModBlocks.SLIMALIZER).with(
                PropertyDispatch.initial(SlimalizerBlock.POWERED)
                    .select(Boolean.FALSE, BlockModelGenerators.plainVariant(slimalizerOff))
                    .select(Boolean.TRUE, BlockModelGenerators.plainVariant(slimalizerOn))
            )
        );
        generators.registerSimpleItemModel(ModBlocks.SLIMALIZER, slimalizerOff);

        Identifier healModel = ModelTemplates.CUBE_ALL.create(
            ModBlocks.HEAL_BLOCK,
            TextureMapping.cube(new Material(OpenBlocks.id("block/heal"))),
            generators.modelOutput
        );
        generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.HEAL_BLOCK, BlockModelGenerators.plainVariant(healModel)));
        generators.registerSimpleItemModel(ModBlocks.HEAL_BLOCK, healModel);

        Identifier projectorModel = OpenBlocks.id("block/projector");
        generators.modelOutput.accept(
            projectorModel,
            () -> createSingleBoxBlockModel(0, 0, 0, 16, 8, 16, "openblocks:block/projector")
        );
        generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.PROJECTOR, BlockModelGenerators.plainVariant(projectorModel)));
        generators.registerSimpleItemModel(ModBlocks.PROJECTOR, projectorModel);
    }

    @Override
    public void generateItemModels(ItemModelGenerators generators) {
        generators.generateFlatItem(ModItems.SPONGE_ON_A_STICK, ModelTemplates.FLAT_HANDHELD_ITEM);
        registerItemModel(
            generators,
            ModItems.LIQUID_XP_BUCKET,
            ModelTemplates.FLAT_ITEM,
            TextureMapping.layer0(new Material(OpenBlocks.id("item/xp_bucket")))
        );

        generators.generateFlatItem(ModItems.GLIDER_WING, ModelTemplates.FLAT_ITEM);
        generators.generateFlatItem(ModItems.HANG_GLIDER, ModelTemplates.FLAT_ITEM);
        generators.generateFlatItem(ModItems.LUGGAGE, ModelTemplates.FLAT_ITEM);
        generators.generateFlatItem(ModItems.SLEEPING_BAG, ModelTemplates.FLAT_ITEM);
        generators.generateFlatItem(ModItems.DEV_NULL, ModelTemplates.FLAT_ITEM);

        registerItemModel(generators, ModItems.PAINT_CAN, ModelTemplates.TWO_LAYERED_ITEM,
            TextureMapping.layered(new Material(OpenBlocks.id("block/paint_can_front")), new Material(OpenBlocks.id("block/paint_can_side"))));
        registerItemModel(generators, ModItems.PAINT_BRUSH, ModelTemplates.TWO_LAYERED_ITEM,
            TextureMapping.layered(new Material(OpenBlocks.id("item/paintbrush_handle")), new Material(OpenBlocks.id("item/paintbrush_paint"))));
        generators.generateFlatItem(ModItems.SQUEEGEE, ModelTemplates.FLAT_ITEM);

        generators.generateFlatItem(ModItems.POINTER, ModelTemplates.FLAT_ITEM);
        generators.generateFlatItem(ModItems.CURSOR, ModelTemplates.FLAT_ITEM);
        generators.generateFlatItem(ModItems.SONIC_GLASSES, ModelTemplates.FLAT_ITEM);
        registerItemModel(
            generators,
            ModItems.GOLDEN_EGG,
            ModelTemplates.FLAT_ITEM,
            TextureMapping.layer0(new Material(OpenBlocks.id("block/egg")))
        );
        registerItemModel(
            generators,
            ModItems.CARTOGRAPHER,
            ModelTemplates.FLAT_ITEM,
            TextureMapping.layer0(new Material(OpenBlocks.id("item/assistant_cartographer")))
        );
    }

    private static void registerItemModel(ItemModelGenerators generators, Item item, ModelTemplate template, TextureMapping textures) {
        Identifier model = template.create(ModelLocationUtils.getModelLocation(item), textures, generators.modelOutput);
        generators.itemModelOutput.accept(item, ItemModelUtils.plainModel(model));
    }

    private static VariantMutator rotationFor(Direction dir) {
        return switch (dir) {
            case NORTH -> BlockModelGenerators.NOP;
            case EAST -> BlockModelGenerators.Y_ROT_90;
            case SOUTH -> BlockModelGenerators.Y_ROT_180;
            case WEST -> BlockModelGenerators.Y_ROT_270;
            default -> BlockModelGenerators.NOP;
        };
    }

    private static net.minecraft.client.data.models.MultiVariant applyDirectionalRotation(net.minecraft.client.data.models.MultiVariant variant, Direction dir) {
        return switch (dir) {
            case UP -> variant;
            case DOWN -> variant.with(BlockModelGenerators.X_ROT_180);
            case NORTH -> variant.with(BlockModelGenerators.X_ROT_90);
            case EAST -> variant.with(BlockModelGenerators.X_ROT_90)
                .with(BlockModelGenerators.Y_ROT_90);
            case SOUTH -> variant.with(BlockModelGenerators.X_ROT_90)
                .with(BlockModelGenerators.Y_ROT_180);
            case WEST -> variant.with(BlockModelGenerators.X_ROT_90)
                .with(BlockModelGenerators.Y_ROT_270);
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

    private static JsonObject createParentedModel(Identifier parent) {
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
        Identifier modelId
    ) {
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(modelId))
        );
        generators.registerSimpleItemModel(block, modelId);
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
