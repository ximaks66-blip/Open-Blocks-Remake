package com.openblocks.feature.utility;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * Immutable DataComponent payload storing the linked {@link BlockPos} and dimension for {@link PointerItem}.
 */
public record CannonTargetData(BlockPos targetPos, ResourceKey<Level> dimension) {
    public static final Codec<CannonTargetData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        BlockPos.CODEC.fieldOf("target_pos").forGetter(CannonTargetData::targetPos),
        ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(CannonTargetData::dimension)
    ).apply(instance, CannonTargetData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CannonTargetData> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, CannonTargetData::targetPos,
        ResourceKey.streamCodec(Registries.DIMENSION), CannonTargetData::dimension,
        CannonTargetData::new
    );
}
