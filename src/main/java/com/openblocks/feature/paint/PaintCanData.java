package com.openblocks.feature.paint;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Immutable DataComponent payload storing RGB color and remaining dip charges in a {@link PaintCanItem}.
 */
public record PaintCanData(int color, int amount) {
    public static final PaintCanData EMPTY = new PaintCanData(0xFFFFFF, 0);

    public static final Codec<PaintCanData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
        Codec.INT.fieldOf("color").forGetter(PaintCanData::color),
        Codec.INT.fieldOf("amount").forGetter(PaintCanData::amount)
    ).apply(inst, PaintCanData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, PaintCanData> STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.INT, PaintCanData::color,
            ByteBufCodecs.VAR_INT, PaintCanData::amount,
            PaintCanData::new
        );

    public PaintCanData {
        color &= 0xFFFFFF;
        amount = Math.max(0, amount);
    }
}
