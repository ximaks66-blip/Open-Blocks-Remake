package com.openblocks.datagen;

import com.openblocks.core.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import org.jetbrains.annotations.Nullable;

/**
 * Generates item tags (copying {@code openblocks:elevators} from block tags).
 */
public class ModItemTagProvider extends FabricTagProvider.ItemTagProvider {
    public ModItemTagProvider(
        FabricDataOutput output,
        CompletableFuture<HolderLookup.Provider> completableFuture,
        @Nullable FabricTagProvider.BlockTagProvider blockTagProvider
    ) {
        super(output, completableFuture, blockTagProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        copy(ModTags.Blocks.ELEVATORS, ModTags.Items.ELEVATORS);
    }
}
