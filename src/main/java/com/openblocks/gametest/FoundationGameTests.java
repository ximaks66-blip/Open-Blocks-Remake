package com.openblocks.gametest;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.condition.FeatureEnabledResourceCondition;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Stage 0 Fabric GameTests validating core config and resource conditions inside a real server environment.
 */
public class FoundationGameTests implements FabricGameTest {

    @GameTest(template = EMPTY_STRUCTURE)
    public void configInitializesWithDefaults(GameTestHelper helper) {
        helper.assertTrue(OpenBlocksConfig.isLoaded(), "OpenBlocksConfig should be loaded during mod init");
        helper.assertTrue(OpenBlocksConfig.hasFeature("elevator"), "elevator flag must exist");
        helper.assertTrue(OpenBlocksConfig.isFeatureEnabled("elevator"), "elevator flag must default to true");
        helper.assertTrue(OpenBlocksConfig.isFeatureEnabled("liquid_xp"), "liquid_xp flag must default to true");
        helper.assertFalse(OpenBlocksConfig.isFeatureEnabled("nonexistent_feature"), "unknown flag must return false");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void featureEnabledConditionRespectsFlag(GameTestHelper helper) {
        FeatureEnabledResourceCondition elevatorCondition = new FeatureEnabledResourceCondition("elevator");
        FeatureEnabledResourceCondition unknownCondition = new FeatureEnabledResourceCondition("nonexistent_feature");

        try {
            OpenBlocksConfig.setFeatureOverride("elevator", true);
            helper.assertTrue(elevatorCondition.test(null), "Condition must pass when feature is enabled");

            OpenBlocksConfig.setFeatureOverride("elevator", false);
            helper.assertFalse(elevatorCondition.test(null), "Condition must fail when feature is disabled");

            helper.assertFalse(unknownCondition.test(null), "Unknown feature condition must fail");
        } finally {
            OpenBlocksConfig.clearFeatureOverrides();
        }

        helper.succeed();
    }
}
