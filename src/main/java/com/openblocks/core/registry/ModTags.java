package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

/**
 * Custom block, item, and fluid tags for OpenBlocks Modern (Fabric).
 */
public final class ModTags {
    private ModTags() {}

    public static final class Blocks {
        public static final TagKey<Block> ELEVATORS =
            TagKey.create(Registries.BLOCK, OpenBlocks.id("elevators"));

        private Blocks() {}
    }

    public static final class Items {
        public static final TagKey<Item> ELEVATORS =
            TagKey.create(Registries.ITEM, OpenBlocks.id("elevators"));

        private Items() {}
    }

    public static final class Fluids {
        public static final TagKey<Fluid> EXPERIENCE =
            TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "experience"));

        private Fluids() {}
    }
}
