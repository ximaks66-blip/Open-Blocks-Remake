package com.openblocks.datagen;

import com.openblocks.OpenBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

/** Registers 26.3 registry-bootstrap and ordinary data providers. */
public final class DataGenerators {
    private DataGenerators() {}

    public static void gatherServerData(GatherDataEvent.Server event) {
        PackOutput output = event.getGenerator().getPackOutput();
        event.addProvider(new ModTagProvider(output));
    }

    public static void gatherRegistryEntries(GatherDataRegistryEntriesEvent event) {
        event.gatherFor(OpenBlocks.MOD_ID)
            .recipe(ModRecipeProvider::new)
            .lootTable(ModLootTableProvider.blockLootEntry());
    }
}
