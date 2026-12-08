package com.openblocks.datagen;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

public class ModFluidTagsProvider extends FluidTagsProvider {
    public ModFluidTagsProvider(
        PackOutput output,
        CompletableFuture<HolderLookup.Provider> provider,
        @Nullable ExistingFileHelper existingFileHelper
    ) {
        super(output, provider, OpenBlocks.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ModTags.Fluids.EXPERIENCE)
            .add(ModFluids.LIQUID_XP_SOURCE.get(), ModFluids.LIQUID_XP_FLOWING.get());
    }
}
