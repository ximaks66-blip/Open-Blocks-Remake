package com.openblocks.datagen;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(
        PackOutput output,
        CompletableFuture<HolderLookup.Provider> lookupProvider,
        CompletableFuture<TagLookup<Block>> blockTags,
        @Nullable ExistingFileHelper existingFileHelper
    ) {
        super(output, lookupProvider, blockTags, OpenBlocks.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        copy(ModTags.Blocks.ELEVATORS, ModTags.Items.ELEVATORS);
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", "back")))
                .addOptional(ModItems.HANG_GLIDER.getId());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", "head")))
                .addOptional(ModItems.SONIC_GLASSES.getId());
    }
}
