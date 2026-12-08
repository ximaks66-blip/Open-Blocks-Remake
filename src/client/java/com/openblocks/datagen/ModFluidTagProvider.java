package com.openblocks.datagen;

import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;

/**
 * Generates fluid tags (Common Tag {@code c:experience}).
 */
public class ModFluidTagProvider extends FabricTagProvider.FluidTagProvider {
    public ModFluidTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
        super(output, completableFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        getOrCreateTagBuilder(ModTags.Fluids.EXPERIENCE)
            .add(ModFluids.LIQUID_XP_STILL)
            .add(ModFluids.LIQUID_XP_FLOWING);
    }
}
