package com.openblocks.feature.gadgets;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Immutable DataComponent payload storing sampled terrain heights and map colors for {@link CartographerItem}
 * and {@link ProjectorBlockEntity}.
 */
public record HeightMapData(
    int centerX,
    int centerZ,
    int gridSize,
    List<Integer> heights,
    List<Integer> colors
) {
    public HeightMapData {
        gridSize = Math.clamp(gridSize, 1, 32);
        heights = List.copyOf(heights);
        colors = List.copyOf(colors);
    }

    public static final Codec<HeightMapData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.INT.fieldOf("center_x").forGetter(HeightMapData::centerX),
        Codec.INT.fieldOf("center_z").forGetter(HeightMapData::centerZ),
        Codec.INT.fieldOf("grid_size").forGetter(HeightMapData::gridSize),
        Codec.INT.listOf().fieldOf("heights").forGetter(HeightMapData::heights),
        Codec.INT.listOf().fieldOf("colors").forGetter(HeightMapData::colors)
    ).apply(instance, HeightMapData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, HeightMapData> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, HeightMapData::centerX,
        ByteBufCodecs.VAR_INT, HeightMapData::centerZ,
        ByteBufCodecs.VAR_INT, HeightMapData::gridSize,
        ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), HeightMapData::heights,
        ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), HeightMapData::colors,
        HeightMapData::new
    );
}
