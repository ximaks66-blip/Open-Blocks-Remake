package com.openblocks.datagen;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, OpenBlocks.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(ModItems.SPONGE_ON_A_STICK.get());
        basicItem(ModItems.XP_BUCKET.get());
        basicItem(ModItems.GLIDER_WING.get());
        basicItem(ModItems.HANG_GLIDER.get());
        basicItem(ModItems.LUGGAGE.get());
        basicItem(ModItems.SLEEPING_BAG.get());
        basicItem(ModItems.DEV_NULL.get());
    }
}
