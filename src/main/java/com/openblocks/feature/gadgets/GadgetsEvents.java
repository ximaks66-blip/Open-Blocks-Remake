package com.openblocks.feature.gadgets;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModEntities;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@EventBusSubscriber(modid = OpenBlocks.MOD_ID)
public final class GadgetsEvents {
    private GadgetsEvents() {}

    @SubscribeEvent
    public static void onEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.MINI_ME.get(), MiniMeEntity.createAttributes().build());
    }
}
