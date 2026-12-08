package com.openblocks.datagen.client;

import com.openblocks.OpenBlocks;
import com.openblocks.datagen.DataGenerators;
import com.openblocks.datagen.ModLangProvider;
import com.openblocks.datagen.ModTagProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/** Registers model and language generation only on the client distribution. */
@EventBusSubscriber(modid = OpenBlocks.MOD_ID, value = Dist.CLIENT)
public final class ClientDataGenerators {
    private ClientDataGenerators() {}

    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        PackOutput output = event.getGenerator().getPackOutput();
        event.addProvider(new ModBlockStateProvider(output));
        event.addProvider(new ModLangProvider(output, "en_us"));
        event.addProvider(new ModLangProvider(output, "ru_ru"));
        event.addProvider(new ModTagProvider(output));
    }
}
