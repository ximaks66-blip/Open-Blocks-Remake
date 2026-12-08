package com.openblocks.gametest;

import com.openblocks.Config;
import com.openblocks.OpenBlocks;
import com.openblocks.core.condition.FeatureEnabledCondition;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@GameTestHolder(OpenBlocks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FoundationGameTests {
    private FoundationGameTests() {}

    @GameTest(template = "empty")
    public static void configAndRegistriesLoaded(GameTestHelper helper) {
        helper.assertTrue(Config.COMMON_SPEC.isLoaded(), "Config.COMMON_SPEC should be loaded");
        helper.assertTrue(
            NeoForgeRegistries.CONDITION_SERIALIZERS.containsKey(OpenBlocks.id("feature_enabled")),
            "FeatureEnabledCondition should be registered"
        );
        helper.assertTrue(
            BuiltInRegistries.CREATIVE_MODE_TAB.containsKey(OpenBlocks.id("main")),
            "Main CreativeModeTab should be registered"
        );
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void featureEnabledConditionRespectsFlag(GameTestHelper helper) {
        FeatureEnabledCondition elevatorCondition = new FeatureEnabledCondition("elevator");
        helper.assertTrue(
            elevatorCondition.test(ICondition.IContext.EMPTY),
            "Elevator feature flag should default to true"
        );

        boolean original = Config.ENABLE_ELEVATOR.get();
        try {
            Config.ENABLE_ELEVATOR.set(false);
            helper.assertFalse(
                elevatorCondition.test(ICondition.IContext.EMPTY),
                "FeatureEnabledCondition should return false when flag is disabled"
            );
            Config.ENABLE_ELEVATOR.set(true);
            helper.assertTrue(
                elevatorCondition.test(ICondition.IContext.EMPTY),
                "FeatureEnabledCondition should return true when flag is re-enabled"
            );
        } finally {
            Config.ENABLE_ELEVATOR.set(original);
        }

        FeatureEnabledCondition unknownCondition = new FeatureEnabledCondition("non_existent_feature");
        helper.assertFalse(
            unknownCondition.test(ICondition.IContext.EMPTY),
            "Unknown feature keys must evaluate to false"
        );
        helper.succeed();
    }
}
