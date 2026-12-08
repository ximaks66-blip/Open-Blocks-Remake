package com.openblocks.core.util;

import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Supplies 26.1 block properties with the registry key required by vanilla drop defaults. */
public final class OpenBlocksBlockProperties {
    private static final ThreadLocal<ResourceKey<Block>> CURRENT_ID = new ThreadLocal<>();

    private OpenBlocksBlockProperties() {}

    public static <T extends Block> T create(Identifier id, Supplier<T> factory) {
        ResourceKey<Block> previous = CURRENT_ID.get();
        CURRENT_ID.set(ResourceKey.create(Registries.BLOCK, id));
        try {
            return factory.get();
        } finally {
            if (previous == null) CURRENT_ID.remove();
            else CURRENT_ID.set(previous);
        }
    }

    public static BlockBehaviour.Properties of() {
        return withId(BlockBehaviour.Properties.of());
    }

    public static BlockBehaviour.Properties ofFullCopy(BlockBehaviour source) {
        return withId(BlockBehaviour.Properties.ofFullCopy(source));
    }

    private static BlockBehaviour.Properties withId(BlockBehaviour.Properties properties) {
        return properties.setId(Objects.requireNonNull(CURRENT_ID.get(), "Block registry key is not in scope"));
    }
}
