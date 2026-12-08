package com.openblocks.datagen.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModItems;
import com.openblocks.feature.beartrap.BearTrapBlock;
import com.openblocks.feature.utility.BlockBreakerBlock;
import com.openblocks.feature.utility.BlockPlacerBlock;
import com.openblocks.feature.utility.SlimalizerBlock;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Generates 26.1 blockstates and item definitions and ports the audited baseline model geometry. */
public final class ModBlockStateProvider extends ModelProvider {
    private static final Path MODEL_SPEC_ROOT = Path.of("src/main/model_specs/assets/openblocks/models");

    public ModBlockStateProvider(PackOutput output) {
        super(output, OpenBlocks.MOD_ID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blocks, ItemModelGenerators items) {
        Map<Identifier, JsonElement> modelSpecs = loadModelSpecs();
        modelSpecs.forEach((id, json) -> blocks.modelOutput.accept(id, () -> json.deepCopy()));

        for (var entry : ModBlocks.BLOCKS.getEntries()) {
            Block block = entry.get();
            String path = entry.getId().getPath();
            registerBlockState(blocks, block, path, modelSpecs);
        }

        for (var entry : ModItems.ITEMS.getEntries()) {
            Identifier itemModel = ModelLocationUtils.getModelLocation(entry.get());
            if (!modelSpecs.containsKey(itemModel)) {
                throw new IllegalStateException("Missing generated item model source for " + entry.getId());
            }
            items.itemModelOutput.accept(entry.get(), ItemModelUtils.plainModel(itemModel));
        }
    }

    private static Map<Identifier, JsonElement> loadModelSpecs() {
        Map<Identifier, JsonElement> modelSpecs = new HashMap<>();
        Path modelSpecRoot = locateModelSpecRoot();
        try (Stream<Path> files = Files.walk(modelSpecRoot)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".json")).toList()) {
                String relativePath = modelSpecRoot.relativize(file).toString().replace('\\', '/');
                Identifier modelId = OpenBlocks.id(relativePath.substring(0, relativePath.length() - ".json".length()));
                try (Reader reader = Files.newBufferedReader(file)) {
                    modelSpecs.put(modelId, JsonParser.parseReader(reader));
                }
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Failed to load OpenBlocks generated model sources from " + modelSpecRoot, exception);
        }

        if (modelSpecs.isEmpty()) {
            throw new IllegalStateException("No OpenBlocks model sources found under " + MODEL_SPEC_ROOT);
        }
        return Map.copyOf(modelSpecs);
    }

    private static Path locateModelSpecRoot() {
        if (Files.isDirectory(MODEL_SPEC_ROOT)) {
            return MODEL_SPEC_ROOT;
        }
        Path fromRunDirectory = Path.of("..").resolve(MODEL_SPEC_ROOT).normalize();
        if (Files.isDirectory(fromRunDirectory)) {
            return fromRunDirectory;
        }
        throw new IllegalStateException("Cannot locate OpenBlocks model sources: " + MODEL_SPEC_ROOT);
    }

    private static void registerBlockState(
        BlockModelGenerators blocks,
        Block block,
        String blockPath,
        Map<Identifier, JsonElement> modelSpecs
    ) {
        if (block == ModBlocks.BEAR_TRAP.get()) {
            MultiVariant open = modelVariant(modelSpecs, "block/bear_trap_open");
            MultiVariant closed = modelVariant(modelSpecs, "block/bear_trap_closed");
            MultiVariantGenerator generator = MultiVariantGenerator.dispatch(block).with(
                PropertyDispatch.initial(BearTrapBlock.OPEN).select(false, closed).select(true, open)
            );
            blocks.blockStateOutput.accept(generator.with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
            return;
        }

        if (block == ModBlocks.BLOCK_BREAKER.get()) {
            MultiVariant active = modelVariant(modelSpecs, "block/block_breaker_active");
            MultiVariant inactive = modelVariant(modelSpecs, "block/block_breaker_inactive");
            MultiVariantGenerator generator = MultiVariantGenerator.dispatch(block).with(
                BlockModelGenerators.createBooleanModelDispatch(BlockBreakerBlock.POWERED, active, inactive)
            );
            blocks.blockStateOutput.accept(generator.with(BlockModelGenerators.ROTATION_FACING));
            return;
        }

        if (block == ModBlocks.BLOCK_PLACER.get()) {
            MultiVariant model = modelVariant(modelSpecs, "block/block_placer");
            MultiVariantGenerator generator = MultiVariantGenerator.dispatch(block).with(
                BlockModelGenerators.createBooleanModelDispatch(BlockPlacerBlock.POWERED, model, model)
            );
            blocks.blockStateOutput.accept(generator.with(BlockModelGenerators.ROTATION_FACING));
            return;
        }

        if (block == ModBlocks.SLIMALIZER.get()) {
            MultiVariant on = modelVariant(modelSpecs, "block/slimalizer_on");
            MultiVariant off = modelVariant(modelSpecs, "block/slimalizer_off");
            blocks.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(block).with(
                    BlockModelGenerators.createBooleanModelDispatch(SlimalizerBlock.POWERED, on, off)
                )
            );
            return;
        }

        String modelPath = switch (blockPath) {
            case "sky_block", "inverted_sky_block" -> "block/sky_inactive";
            default -> "block/" + blockPath;
        };
        MultiVariant model = modelVariant(modelSpecs, modelPath);
        var defaultState = block.defaultBlockState();
        MultiVariantGenerator generator;

        if (defaultState.hasProperty(BlockStateProperties.POWERED)) {
            generator = MultiVariantGenerator.dispatch(block).with(
                BlockModelGenerators.createBooleanModelDispatch(BlockStateProperties.POWERED, model, model)
            );
        } else {
            generator = MultiVariantGenerator.dispatch(block, model);
        }

        if (defaultState.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            generator = generator.with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING);
        } else if (defaultState.hasProperty(BlockStateProperties.FACING)) {
            generator = generator.with(BlockModelGenerators.ROTATION_FACING);
        }
        blocks.blockStateOutput.accept(generator);
    }

    private static MultiVariant modelVariant(Map<Identifier, JsonElement> modelSpecs, String path) {
        Identifier id = OpenBlocks.id(path);
        if (!modelSpecs.containsKey(id)) {
            throw new IllegalStateException("Missing generated block model source " + id);
        }
        return BlockModelGenerators.plainVariant(id);
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream();
    }

    @Override
    protected Stream<? extends Holder<net.minecraft.world.item.Item>> getKnownItems() {
        return ModItems.ITEMS.getEntries().stream();
    }
}
