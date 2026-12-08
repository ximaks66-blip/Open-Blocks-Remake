package com.openblocks.datagen;

import com.openblocks.OpenBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, OpenBlocks.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // Feature item models are generated here in Stages 1–4.
    }
}
