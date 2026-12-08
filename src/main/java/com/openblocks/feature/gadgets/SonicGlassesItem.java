package com.openblocks.feature.gadgets;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;

/**
 * Wearable Sonic Glasses visualizing nearby sound origins on the client when equipped in helmet or Trinkets head slot.
 */
public class SonicGlassesItem extends ArmorItem {
    public SonicGlassesItem(Properties properties) {
        super(ArmorMaterials.IRON, Type.HELMET, properties);
    }
}
