package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.luggage.LuggageEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/**
 * Central {@link EntityType} registry for OpenBlocks Modern (Fabric 1.21.1).
 */
public final class ModEntities {
    public static final EntityType<LuggageEntity> LUGGAGE = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        OpenBlocks.id("luggage"),
        EntityType.Builder.of(LuggageEntity::new, MobCategory.MISC)
            .sized(0.7F, 0.7F)
            .clientTrackingRange(8)
            .build("luggage")
    );

    private ModEntities() {}

    public static void init() {
        FabricDefaultAttributeRegistry.register(LUGGAGE, LuggageEntity.createAttributes());
    }
}
