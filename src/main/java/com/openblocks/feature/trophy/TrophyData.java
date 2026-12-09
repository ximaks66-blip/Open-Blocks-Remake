package com.openblocks.feature.trophy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

/**
 * Immutable DataComponent payload storing the represented mob {@link Identifier} for {@link TrophyBlockItem}.
 */
public record TrophyData(Identifier entityTypeId) {
    public static final Identifier DEFAULT_ENTITY =
        Identifier.withDefaultNamespace("chicken");

    public static final TrophyData DEFAULT = new TrophyData(DEFAULT_ENTITY);

    public static final Codec<TrophyData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
        Identifier.CODEC.fieldOf("entity_type").forGetter(TrophyData::entityTypeId)
    ).apply(inst, TrophyData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TrophyData> STREAM_CODEC =
        StreamCodec.composite(
            Identifier.STREAM_CODEC, TrophyData::entityTypeId,
            TrophyData::new
        );
}
