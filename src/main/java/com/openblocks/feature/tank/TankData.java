package com.openblocks.feature.tank;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Immutable DataComponent payload persisting a {@link TankBlockEntity}'s fluid variant and droplet amount on items.
 */
public record TankData(FluidVariant variant, long amount) {
    public static final TankData EMPTY = new TankData(FluidVariant.blank(), 0L);

    public static final Codec<TankData> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            FluidVariant.CODEC.fieldOf("variant").forGetter(TankData::variant),
            Codec.LONG.fieldOf("amount").forGetter(TankData::amount)
        ).apply(instance, TankData::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, TankData> STREAM_CODEC =
        StreamCodec.composite(
            FluidVariant.PACKET_CODEC, TankData::variant,
            ByteBufCodecs.VAR_LONG, TankData::amount,
            TankData::new
        );

    public boolean isEmpty() {
        return this.variant.isBlank() || this.amount <= 0L;
    }
}
