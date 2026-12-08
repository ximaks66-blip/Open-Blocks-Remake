package com.openblocks.feature.luggage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * Immutable DataComponent payload stored on {@link LuggageItem} when picked up.
 */
public record LuggageData(ItemContainerContents items, boolean special) {
    public static final LuggageData EMPTY = new LuggageData(ItemContainerContents.EMPTY, false);

    public static final Codec<LuggageData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
        ItemContainerContents.CODEC.optionalFieldOf("items", ItemContainerContents.EMPTY).forGetter(LuggageData::items),
        Codec.BOOL.optionalFieldOf("special", false).forGetter(LuggageData::special)
    ).apply(inst, LuggageData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, LuggageData> STREAM_CODEC =
        StreamCodec.composite(
            ItemContainerContents.STREAM_CODEC, LuggageData::items,
            ByteBufCodecs.BOOL, LuggageData::special,
            LuggageData::new
        );
}
