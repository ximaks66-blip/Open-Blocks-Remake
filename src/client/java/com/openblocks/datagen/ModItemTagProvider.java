package com.openblocks.datagen;

import com.openblocks.core.registry.ModItems;
import com.openblocks.core.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

/**
 * Generates item tags (including {@code openblocks:elevators} and {@code c:buckets}).
 */
public class ModItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
    public ModItemTagProvider(
        FabricPackOutput output,
        CompletableFuture<HolderLookup.Provider> completableFuture,
        @Nullable FabricTagsProvider.BlockTagsProvider blockTagProvider
    ) {
        super(output, completableFuture, blockTagProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        TagAppender<Item, Item> elevatorItems = itemTag(ModTags.Items.ELEVATORS);
        for (var elevator : com.openblocks.core.registry.ModBlocks.ELEVATORS.values()) elevatorItems.add(elevator.asItem());
        itemTag(ConventionalItemTags.BUCKETS).add(ModItems.LIQUID_XP_BUCKET);

        TagKey<Item> trinketsBack = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("trinkets", "chest/back"));
        TagKey<Item> trinketsHat = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("trinkets", "head/hat"));
        itemTag(trinketsBack).add(ModItems.HANG_GLIDER);
        itemTag(trinketsHat).add(ModItems.SONIC_GLASSES);
    }

    private TagAppender<Item, Item> itemTag(TagKey<Item> tag) {
        return builder(tag).map(item -> BuiltInRegistries.ITEM.getResourceKey(item).orElseThrow());
    }
}
