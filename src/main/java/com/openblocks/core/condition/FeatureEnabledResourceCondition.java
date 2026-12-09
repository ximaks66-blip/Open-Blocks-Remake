package com.openblocks.core.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.openblocks.OpenBlocks;
import com.openblocks.OpenBlocksConfig;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import org.jetbrains.annotations.Nullable;

/**
 * Fabric {@link ResourceCondition} gating recipes and data entries on {@link OpenBlocksConfig} feature flags.
 */
public record FeatureEnabledResourceCondition(String feature) implements ResourceCondition {
    public static final Identifier ID = OpenBlocks.id("feature_enabled");
    public static final MapCodec<FeatureEnabledResourceCondition> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
            Codec.STRING.fieldOf("feature").forGetter(FeatureEnabledResourceCondition::feature)
        ).apply(instance, FeatureEnabledResourceCondition::new)
    );
    public static final ResourceConditionType<FeatureEnabledResourceCondition> TYPE =
        ResourceConditionType.create(ID, CODEC);

    private static volatile boolean registered = false;

    public static void register() {
        if (!registered) {
            ResourceConditions.register(TYPE);
            registered = true;
        }
    }

    @Override
    public ResourceConditionType<?> getType() {
        return TYPE;
    }

    @Override
    public boolean test(@Nullable RegistryOps.RegistryInfoLookup registryLookup) {
        return OpenBlocksConfig.isFeatureEnabled(feature);
    }
}
