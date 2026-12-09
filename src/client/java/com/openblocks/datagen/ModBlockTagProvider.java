package com.openblocks.datagen;

import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;

/**
 * Generates block tags (vanilla mineable/boss-immune tags + {@code openblocks:elevators}).
 */
public class ModBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
    public ModBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        TagAppender<Block, Block> elevatorTag = blockTag(ModTags.Blocks.ELEVATORS);
        for (DyeColor color : DyeColor.values()) {
            elevatorTag.add(ModBlocks.ELEVATORS.get(color));
        }

        blockTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .add(ModBlocks.FAN)
            .add(ModBlocks.BEAR_TRAP)
            .add(ModBlocks.VACUUM_HOPPER)
            .add(ModBlocks.XP_DRAIN)
            .add(ModBlocks.XP_SHOWER)
            .add(ModBlocks.GRAVE)
            .add(ModBlocks.BUILDING_GUIDE)
            .add(ModBlocks.ENHANCED_BUILDING_GUIDE)
            .add(ModBlocks.PAINT_MIXER)
            .add(ModBlocks.SKY_BLOCK)
            .add(ModBlocks.INVERTED_SKY_BLOCK)
            .add(ModBlocks.TROPHY)
            .add(ModBlocks.XP_BOTTLER)
            .add(ModBlocks.AUTO_ANVIL)
            .add(ModBlocks.AUTO_ENCHANTMENT_TABLE)
            .add(ModBlocks.SPRINKLER)
            .add(ModBlocks.BLOCK_BREAKER)
            .add(ModBlocks.BLOCK_PLACER)
            .add(ModBlocks.ITEM_CANNON)
            .add(ModBlocks.TARGET)
            .add(ModBlocks.PATH)
            .add(ModBlocks.SLIMALIZER)
            .add(ModBlocks.HEAL_BLOCK)
            .add(ModBlocks.PROJECTOR);

        blockTag(BlockTags.CLIMBABLE).add(ModBlocks.ROPE_LADDER);

        blockTag(BlockTags.WITHER_IMMUNE).add(ModBlocks.GRAVE);
        blockTag(BlockTags.DRAGON_IMMUNE).add(ModBlocks.GRAVE);
    }

    private TagAppender<Block, Block> blockTag(TagKey<Block> tag) {
        return builder(tag).map(block -> BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow());
    }
}
