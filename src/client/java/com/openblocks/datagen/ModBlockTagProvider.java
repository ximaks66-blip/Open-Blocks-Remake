package com.openblocks.datagen;

import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.DyeColor;

/**
 * Generates block tags (vanilla mineable/boss-immune tags + {@code openblocks:elevators}).
 */
public class ModBlockTagProvider extends FabricTagProvider.BlockTagProvider {
    public ModBlockTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        FabricTagBuilder elevatorTag = getOrCreateTagBuilder(ModTags.Blocks.ELEVATORS);
        for (DyeColor color : DyeColor.values()) {
            elevatorTag.add(ModBlocks.ELEVATORS.get(color));
        }

        getOrCreateTagBuilder(BlockTags.MINEABLE_WITH_PICKAXE)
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

        getOrCreateTagBuilder(BlockTags.CLIMBABLE).add(ModBlocks.ROPE_LADDER);

        getOrCreateTagBuilder(BlockTags.WITHER_IMMUNE).add(ModBlocks.GRAVE);
        getOrCreateTagBuilder(BlockTags.DRAGON_IMMUNE).add(ModBlocks.GRAVE);
    }
}
