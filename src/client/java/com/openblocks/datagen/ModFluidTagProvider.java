package com.openblocks.datagen;

import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

/**
 * Generates fluid tags (Common Tag {@code c:experience}).
 */
public class ModFluidTagProvider extends FabricTagsProvider.FluidTagsProvider {
    public ModFluidTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
        super(output, completableFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        fluidTag(ModTags.Fluids.EXPERIENCE)
            .add(ModFluids.LIQUID_XP_STILL)
            .add(ModFluids.LIQUID_XP_FLOWING);
    }

    private TagAppender<Fluid, Fluid> fluidTag(TagKey<Fluid> tag) {
        return builder(tag).map(fluid -> BuiltInRegistries.FLUID.getResourceKey(fluid).orElseThrow());
    }
}
