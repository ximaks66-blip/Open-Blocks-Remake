package com.openblocks.feature.devnull;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * Immutable DataComponent payload storing the single filtered item stack inside {@link DevNullItem}.
 */
public record DevNullData(ItemContainerContents item) {
    public static final DevNullData EMPTY = new DevNullData(ItemContainerContents.EMPTY);

    public static final Codec<DevNullData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
        ItemContainerContents.CODEC.optionalFieldOf("item", ItemContainerContents.EMPTY).forGetter(DevNullData::item)
    ).apply(inst, DevNullData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, DevNullData> STREAM_CODEC =
        StreamCodec.composite(
            ItemContainerContents.STREAM_CODEC, DevNullData::item,
            DevNullData::new
        );

    public ItemStack getStoredStack() {
        return this.item.getSlots() > 0 ? this.item.getStackInSlot(0).copy() : ItemStack.EMPTY;
    }

    public static DevNullData of(ItemStack stack) {
        if (stack.isEmpty()) {
            return EMPTY;
        }
        return new DevNullData(ItemContainerContents.fromItems(List.of(stack.copy())));
    }
}
