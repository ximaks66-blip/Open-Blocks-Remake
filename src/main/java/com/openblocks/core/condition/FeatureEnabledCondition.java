package com.openblocks.core.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.openblocks.Config;
import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * Recipe/data condition that passes only when the corresponding feature flag in {@link Config} is enabled.
 */
public record FeatureEnabledCondition(String feature) implements ICondition {
    public static final MapCodec<FeatureEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
        Codec.STRING.fieldOf("feature").forGetter(FeatureEnabledCondition::feature)
    ).apply(inst, FeatureEnabledCondition::new));

    @Override
    public boolean test(IContext context) {
        return Config.isFeatureEnabled(this.feature);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
