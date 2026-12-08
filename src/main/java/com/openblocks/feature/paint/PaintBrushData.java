package com.openblocks.feature.paint;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Immutable DataComponent payload storing RGB color and remaining charges on a {@link PaintBrushItem}.
 */
public record PaintBrushData(int color, int charges) {
    public static final PaintBrushData EMPTY = new PaintBrushData(0xFFFFFF, 0);

    public static final Codec<PaintBrushData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
        Codec.INT.fieldOf("color").forGetter(PaintBrushData::color),
        Codec.INT.fieldOf("charges").forGetter(PaintBrushData::charges)
    ).apply(inst, PaintBrushData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, PaintBrushData> STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.INT, PaintBrushData::color,
            ByteBufCodecs.VAR_INT, PaintBrushData::charges,
            PaintBrushData::new
        );

    public PaintBrushData {
        color &= 0xFFFFFF;
        charges = Math.max(0, charges);
    }
}
