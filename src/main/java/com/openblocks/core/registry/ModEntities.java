package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.gadgets.MiniMeEntity;
import com.openblocks.feature.luggage.LuggageEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = OpenBlocks.MOD_ID)
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(Registries.ENTITY_TYPE, OpenBlocks.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<LuggageEntity>> LUGGAGE =
        ENTITIES.register(
            "luggage",
            () -> EntityType.Builder.<LuggageEntity>of(LuggageEntity::new, MobCategory.MISC)
                .sized(0.6F, 0.6F)
                .clientTrackingRange(8)
                .build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, OpenBlocks.id("luggage")))
        );

    public static final DeferredHolder<EntityType<?>, EntityType<MiniMeEntity>> MINI_ME =
        ENTITIES.register(
            "mini_me",
            () -> EntityType.Builder.<MiniMeEntity>of(MiniMeEntity::new, MobCategory.CREATURE)
                .sized(0.4F, 0.9F)
                .clientTrackingRange(8)
                .build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, OpenBlocks.id("mini_me")))
        );

    private ModEntities() {}

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
    }

    @SubscribeEvent
    public static void onEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(LUGGAGE.get(), LuggageEntity.createAttributes().build());
    }
}
