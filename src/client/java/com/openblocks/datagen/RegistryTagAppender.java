package com.openblocks.datagen;

import net.minecraft.core.Registry;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.tags.TagKey;

/** Bridges registry values to the registry-key based tag API used by Minecraft 26.3. */
final class RegistryTagAppender<T> {
    private final TagAppender<T> appender;
    private final Registry<T> registry;

    RegistryTagAppender(TagAppender<T> appender, Registry<T> registry) {
        this.appender = appender;
        this.registry = registry;
    }

    RegistryTagAppender<T> add(T value) {
        this.appender.add(this.registry.getResourceKey(value).orElseThrow());
        return this;
    }

    RegistryTagAppender<T> addTag(TagKey<T> tag) {
        this.appender.addTag(tag);
        return this;
    }
}
