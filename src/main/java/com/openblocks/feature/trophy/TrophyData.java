package com.openblocks.feature.trophy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

/**
 * Immutable DataComponent payload storing the represented mob {@link ResourceLocation} for {@link TrophyBlockItem}.
 */
public record TrophyData(ResourceLocation entityTypeId) {
    public static final ResourceLocation DEFAULT_ENTITY =
        ResourceLocation.withDefaultNamespace("chicken");

    public static final TrophyData DEFAULT = new TrophyData(DEFAULT_ENTITY);

    public static final Codec<TrophyData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
        ResourceLocation.CODEC.fieldOf("entity_type").forGetter(TrophyData::entityTypeId)
    ).apply(inst, TrophyData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TrophyData> STREAM_CODEC =
        StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, TrophyData::entityTypeId,
            TrophyData::new
        );
}
