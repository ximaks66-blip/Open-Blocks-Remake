package com.openblocks.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModItems;
import com.openblocks.feature.beartrap.BearTrapBlock;
import com.openblocks.feature.elevator.ElevatorBlock;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.core.Direction;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.PropertyDispatch;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;

/**
 * Generates blockstate, block model, and item model JSON files for Stage 1.
 */
public class ModModelProvider extends FabricModelProvider {
    public ModModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generators) {
        // 1. Elevator base + 16 tinted variants
        ResourceLocation elevatorBase = OpenBlocks.id("block/elevator_base");
        generators.modelOutput.accept(elevatorBase, ModModelProvider::createElevatorBaseModel);

        for (DyeColor color : DyeColor.values()) {
            ElevatorBlock block = ModBlocks.ELEVATORS.get(color);
            ResourceLocation modelId = OpenBlocks.id("block/" + color.getName() + "_elevator");
            generators.modelOutput.accept(modelId, () -> createParentedModel(elevatorBase));
            generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, modelId));
            generators.delegateItemModel(block, modelId);
        }

        // 2. Sponge
        generators.createTrivialCube(ModBlocks.SPONGE);

        // 3. Fan (horizontal orientable)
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

        // 4. Bear Trap (open / closed + horizontal facing)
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
    }

    @Override
    public void generateItemModels(ItemModelGenerators generators) {
        generators.generateFlatItem(ModItems.SPONGE_ON_A_STICK, ModelTemplates.FLAT_HANDHELD_ITEM);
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

    private static JsonObject createParentedModel(ResourceLocation parent) {
        JsonObject root = new JsonObject();
        root.addProperty("parent", parent.toString());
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
