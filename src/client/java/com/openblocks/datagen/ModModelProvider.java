package com.openblocks.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;

/**
 * Generates blockstate, block model, and item model JSON files.
 */
public class ModModelProvider extends FabricModelProvider {
    public ModModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockStateModelGenerator) {
        // Feature block models added incrementally in Stages 1-5.
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerator) {
        // Feature item models added incrementally in Stages 1-5.
    }
}
