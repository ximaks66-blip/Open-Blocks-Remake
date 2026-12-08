package com.openblocks.feature.gadgets;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;

public class SonicGlassesItem extends Item {
    public SonicGlassesItem(Properties properties) {
        super(properties.equippable(EquipmentSlot.HEAD));
    }
}
