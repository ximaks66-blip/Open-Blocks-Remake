package com.openblocks.datagen;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(
        PackOutput output,
        CompletableFuture<HolderLookup.Provider> lookupProvider,
        @Nullable ExistingFileHelper existingFileHelper
    ) {
        super(output, lookupProvider, OpenBlocks.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        var elevatorTag = tag(ModTags.Blocks.ELEVATORS);
        var pickaxeTag = tag(BlockTags.MINEABLE_WITH_PICKAXE);
        for (DyeColor color : DyeColor.values()) {
            var block = ModBlocks.ELEVATORS.get(color).get();
            elevatorTag.add(block);
            pickaxeTag.add(block);
        }

        pickaxeTag.add(
            ModBlocks.FAN.get(),
            ModBlocks.BEAR_TRAP.get(),
            ModBlocks.TANK.get(),
            ModBlocks.VACUUM_HOPPER.get(),
            ModBlocks.XP_DRAIN.get(),
            ModBlocks.XP_SHOWER.get(),
            ModBlocks.GRAVE.get(),
            ModBlocks.GUIDE.get(),
            ModBlocks.ENHANCED_GUIDE.get(),
            ModBlocks.PAINT_MIXER.get(),
            ModBlocks.SKY_BLOCK.get(),
            ModBlocks.INVERTED_SKY_BLOCK.get(),
            ModBlocks.TROPHY.get(),
            ModBlocks.XP_BOTTLER.get(),
            ModBlocks.AUTO_ANVIL.get(),
            ModBlocks.AUTO_ENCHANTMENT_TABLE.get(),
            ModBlocks.SPRINKLER.get(),
            ModBlocks.BLOCK_BREAKER.get(),
            ModBlocks.BLOCK_PLACER.get(),
            ModBlocks.ITEM_CANNON.get(),
            ModBlocks.TARGET.get(),
            ModBlocks.PATH.get(),
            ModBlocks.SLIMALIZER.get(),
            ModBlocks.PROJECTOR.get()
        );
    }
}
