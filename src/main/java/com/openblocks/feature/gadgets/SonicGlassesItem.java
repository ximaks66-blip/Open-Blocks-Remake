package com.openblocks.feature.gadgets;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;

/**
 * Wearable Sonic Glasses visualizing nearby sound origins on the client when equipped in helmet or Trinkets head slot.
 */
public class SonicGlassesItem extends Item {
    public SonicGlassesItem(Properties properties) {
        super(properties.equippable(EquipmentSlot.HEAD));
    }
}
