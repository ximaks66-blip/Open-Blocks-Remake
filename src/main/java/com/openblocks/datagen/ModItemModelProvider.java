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
        getBuilder("paint_brush")
            .parent(getExistingFile(mcLoc("item/generated")))
            .texture("layer0", modLoc("item/paintbrush_handle"))
            .texture("layer1", modLoc("item/paintbrush_paint"));
        basicItem(ModItems.SQUEEGEE.get());
        getBuilder("paint_can")
            .parent(getExistingFile(mcLoc("item/generated")))
            .texture("layer0", modLoc("block/paint_can_front"))
            .texture("layer1", modLoc("block/paint_can_side"));
        getBuilder("trophy")
            .parent(getExistingFile(mcLoc("item/generated")))
            .texture("layer0", modLoc("block/trophy"));
        basicItem(ModItems.POINTER.get());
        getBuilder("golden_egg")
            .parent(getExistingFile(mcLoc("item/generated")))
            .texture("layer0", modLoc("block/egg"));
        basicItem(ModItems.CURSOR.get());
        basicItem(ModItems.SONIC_GLASSES.get());
        getBuilder("cartographer")
            .parent(getExistingFile(mcLoc("item/generated")))
            .texture("layer0", modLoc("item/assistant_cartographer"));
    }
}
