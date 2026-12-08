package com.openblocks.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.registry.ModItems;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;

/** Generates OpenBlocks tags using the registry-aware paths for the current game version. */
public final class ModTagProvider implements DataProvider {
    private final PackOutput.PathProvider blockPaths;
    private final PackOutput.PathProvider itemPaths;
    private final PackOutput.PathProvider fluidPaths;

    public ModTagProvider(PackOutput output) {
        this.blockPaths = output.createRegistryTagsPathProvider(Registries.BLOCK);
        this.itemPaths = output.createRegistryTagsPathProvider(Registries.ITEM);
        this.fluidPaths = output.createRegistryTagsPathProvider(Registries.FLUID);
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> futures = new ArrayList<>();
        JsonObject elevators = tagJson();
        JsonArray elevatorValues = elevators.getAsJsonArray("values");
        for (DyeColor color : DyeColor.values()) {
            elevatorValues.add(BuiltInRegistries.BLOCK.getKey(ModBlocks.ELEVATORS.get(color).get()).toString());
        }
        futures.add(save(cache, this.blockPaths, OpenBlocks.id("elevators"), elevators));

        JsonObject pickaxe = tagJson();
        JsonArray pickaxeValues = pickaxe.getAsJsonArray("values");
        for (var entry : ModBlocks.BLOCKS.getEntries()) {
            Block block = entry.get();
            if (block != ModBlocks.SPONGE.get() && block != ModBlocks.HEAL_BLOCK.get()) {
                pickaxeValues.add(entry.getId().toString());
            }
        }
        futures.add(save(cache, this.blockPaths, Identifier.fromNamespaceAndPath("minecraft", "mineable/pickaxe"), pickaxe));

        JsonObject elevatorItems = tagJson();
        JsonArray elevatorItemValues = elevatorItems.getAsJsonArray("values");
        for (DyeColor color : DyeColor.values()) {
            elevatorItemValues.add(ModItems.ELEVATOR_ITEMS.get(color).getId().toString());
        }
        futures.add(save(cache, this.itemPaths, OpenBlocks.id("elevators"), elevatorItems));

        futures.add(save(cache, this.itemPaths, Identifier.fromNamespaceAndPath("curios", "back"), optionalTag(ModItems.HANG_GLIDER.getId())));
        futures.add(save(cache, this.itemPaths, Identifier.fromNamespaceAndPath("curios", "head"), optionalTag(ModItems.SONIC_GLASSES.getId())));

        JsonObject experience = tagJson();
        JsonArray fluidValues = experience.getAsJsonArray("values");
        fluidValues.add(BuiltInRegistries.FLUID.getKey(ModFluids.LIQUID_XP_SOURCE.get()).toString());
        fluidValues.add(BuiltInRegistries.FLUID.getKey(ModFluids.LIQUID_XP_FLOWING.get()).toString());
        futures.add(save(cache, this.fluidPaths, Identifier.fromNamespaceAndPath("c", "experience"), experience));
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private static JsonObject tagJson() {
        JsonObject json = new JsonObject();
        json.addProperty("replace", false);
        json.add("values", new JsonArray());
        return json;
    }

    private static JsonObject optionalTag(Identifier id) {
        JsonObject json = tagJson();
        JsonObject value = new JsonObject();
        value.addProperty("id", id.toString());
        value.addProperty("required", false);
        json.getAsJsonArray("values").add(value);
        return json;
    }

    private static CompletableFuture<?> save(
        CachedOutput cache,
        PackOutput.PathProvider paths,
        Identifier id,
        JsonElement json
    ) {
        Path path = paths.json(id);
        return DataProvider.saveStable(cache, json, path);
    }

    @Override
    public String getName() {
        return "OpenBlocks tags";
    }
}
