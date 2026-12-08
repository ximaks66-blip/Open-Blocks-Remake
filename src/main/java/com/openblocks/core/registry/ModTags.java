package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Custom block and item tags for OpenBlocks Modern.
 */
public final class ModTags {
    private ModTags() {}

    public static final class Blocks {
        public static final TagKey<Block> ELEVATORS = BlockTags.create(OpenBlocks.id("elevators"));

        private Blocks() {}
    }

    public static final class Items {
        public static final TagKey<Item> ELEVATORS = ItemTags.create(OpenBlocks.id("elevators"));

        private Items() {}
    }
}
