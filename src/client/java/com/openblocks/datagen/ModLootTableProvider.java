package com.openblocks.datagen;

import com.openblocks.core.registry.ModBlocks;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.DyeColor;

/**
 * Generates block loot tables for Stage 1 blocks.
 */
public class ModLootTableProvider extends FabricBlockLootTableProvider {
    public ModLootTableProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {
        for (DyeColor color : DyeColor.values()) {
            dropSelf(ModBlocks.ELEVATORS.get(color));
        }
        dropSelf(ModBlocks.SPONGE);
        dropSelf(ModBlocks.FAN);
        dropSelf(ModBlocks.BEAR_TRAP);
    }
}
