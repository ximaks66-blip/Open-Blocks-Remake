package com.openblocks.feature.gadgets;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * Immutable DataComponent payload storing the bound remote interaction block for {@link CursorItem}.
 */
public record CursorTargetData(BlockPos pos, ResourceKey<Level> dimension, Direction face) {
    public static final Codec<CursorTargetData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        BlockPos.CODEC.fieldOf("pos").forGetter(CursorTargetData::pos),
        ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(CursorTargetData::dimension),
        Direction.CODEC.fieldOf("face").forGetter(CursorTargetData::face)
    ).apply(instance, CursorTargetData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CursorTargetData> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, CursorTargetData::pos,
        ResourceKey.streamCodec(Registries.DIMENSION), CursorTargetData::dimension,
        Direction.STREAM_CODEC, CursorTargetData::face,
        CursorTargetData::new
    );
}
