package com.openblocks.gametest;

import com.openblocks.OpenBlocks;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** Registers Java GameTest functions through the 26.3 registry-based test API. */
public final class GameTestRegistration {
    private record Test(String id, String structure, int maxTicks, Consumer<GameTestHelper> function) {
        ResourceKey<Consumer<GameTestHelper>> functionKey() {
            return ResourceKey.create(Registries.TEST_FUNCTION, this.testId());
        }

        Identifier testId() {
            return OpenBlocks.id("test/" + this.id);
        }
    }

    private static final class InlineTestInstance extends FunctionGameTestInstance {
        private final Test test;

        private InlineTestInstance(Test test, TestData<Holder<TestEnvironmentDefinition<?>>> data) {
            super(test.functionKey(), data);
            this.test = test;
        }

        @Override
        public void run(GameTestHelper helper) {
            this.test.function().accept(helper);
        }

        @Override
        protected net.minecraft.network.chat.MutableComponent typeDescription() {
            return Component.literal("OpenBlocks test " + this.test.id());
        }
    }

    private static final List<Test> TESTS = List.of(
        test("foundation/config_and_registries", "minecraft:empty", 100, FoundationGameTests::configAndRegistriesLoaded),
        test("foundation/feature_condition", "minecraft:empty", 100, FoundationGameTests::featureEnabledConditionRespectsFlag),
        test("stage1/elevator_teleport", "openblocks:empty_arena", 100, Stage1GameTests::elevatorTeleportUpAndDown),
        test("stage1/elevator_headroom", "openblocks:empty_arena", 100, Stage1GameTests::elevatorBlockedWithoutHeadroom),
        test("stage1/elevator_color", "openblocks:empty_arena", 100, Stage1GameTests::elevatorColorMatching),
        test("stage1/sponge", "openblocks:empty_arena", 100, Stage1GameTests::spongeDrainsWaterAndUnwaterlogs),
        test("stage1/fan", "openblocks:empty_arena", 100, Stage1GameTests::fanPushesWhenPoweredAndIdleWhenUnpowered),
        test("stage1/bear_trap", "openblocks:empty_arena", 100, Stage1GameTests::bearTrapCapturesHoldsAndReleasesOnRedstone),
        test("stage2/tank", "openblocks:empty_arena", 100, Stage2GameTests::tankEqualizationAndItemPersistence),
        test("stage2/vacuum_hopper", "openblocks:empty_arena", 100, Stage2GameTests::vacuumHopperAbsorbsItemsXpAndExports),
        test("stage2/xp_drain", "openblocks:empty_arena", 100, Stage2GameTests::xpDrainTransfersPlayerXpToTank),
        test("stage2/xp_shower", "openblocks:empty_arena", 100, Stage2GameTests::xpShowerSpawnsOrbsAndStopsOnRedstone),
        test("stage3/grave_and_backup", "openblocks:empty_arena", 100, Stage3GameTests::graveSpawnsProtectsChestKeepInventoryBackupAndRestore),
        test("stage3/luggage", "openblocks:empty_arena", 100, Stage3GameTests::luggageCollectsItemsExpandsOnSpecialAndPersists),
        test("stage3/dev_null", "openblocks:empty_arena", 100, Stage3GameTests::devNullVoidsOverflowAndPlacesBlock),
        test("stage3/glider_and_sleeping_bag", "openblocks:empty_arena", 100, Stage3GameTests::hangGliderToggleAndSleepingBagPreservesSpawn),
        test("stage4/canvas_paint", "openblocks:empty_arena", 100, Stage4GameTests::canvasPaintBrushAndSqueegee),
        test("stage4/paint_mixer", "openblocks:empty_arena", 100, Stage4GameTests::paintMixerProducesColoredPaintCan),
        test("stage4/trophy", "openblocks:empty_arena", 100, Stage4GameTests::trophyPersistenceAndRightClickAction),
        test("stage4/guide_and_sky", "openblocks:empty_arena", 100, Stage4GameTests::buildingGuideAndSkyBlockMechanics),
        test("stage5/xp_bottler", "openblocks:empty_arena", 80, Stage5GameTests::xpBottlerConvertsLiquidXpAndGlassBottle),
        test("stage5/block_automation", "openblocks:empty_arena", 100, Stage5GameTests::blockPlacerAndBlockBreakerCycle),
        test("stage5/rope_ladder", "openblocks:empty_arena", 100, Stage5GameTests::ropeLadderAutoExtendsAndCascades),
        test("stage5/slimalizer", "openblocks:empty_arena", 100, Stage5GameTests::slimalizerDetectsSlimeChunkAndRedstone),
        test("stage5/cursor", "openblocks:empty_arena", 100, Stage5GameTests::cursorRemoteInteractionAndDistanceLimit),
        test("acceptance/auto_anvil", "openblocks:empty_arena", 100, AcceptanceGameTests::autoAnvilRepairsDamagedToolWithLiquidXp),
        test("acceptance/auto_enchant", "openblocks:empty_arena", 100, AcceptanceGameTests::autoEnchantmentTableCountsBookshelvesAndEnchants),
        test("acceptance/sprinkler", "openblocks:empty_arena", 100, AcceptanceGameTests::sprinklerAcceleratesCropWithWater),
        test("acceptance/item_cannon", "openblocks:empty_arena", 100, AcceptanceGameTests::itemCannonLinksPointerAndLaunchesItem),
        test("acceptance/big_button", "openblocks:empty_arena", 60, AcceptanceGameTests::bigButtonTargetAndHealBlock),
        test("acceptance/gadgets", "openblocks:empty_arena", 100, AcceptanceGameTests::goldenEggMiniMeAndProjectorCartographer),
        test("acceptance/inverted_sky_and_security", "openblocks:empty_arena", 100, AcceptanceGameTests::invertedSkyBlockAndNegativeSecurityChecks),
        test("acceptance/invalid_server_payload", "openblocks:empty_arena", 60, AcceptanceGameTests::invalidServerPayloadIsIgnored),
        test("acceptance/machine_output_slots", "openblocks:empty_arena", 60, AcceptanceGameTests::machineOutputSlotsRejectAutomation)
    );

    private GameTestRegistration() {}

    private static Test test(String id, String structure, int ticks, Consumer<GameTestHelper> function) {
        return new Test(id, structure, ticks, function);
    }

    public static void register(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(
            OpenBlocks.id("test_environment"),
            new TestEnvironmentDefinition.AllOf()
        );
        for (Test test : TESTS) {
            TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(
                environment,
                Identifier.parse(test.structure()),
                test.maxTicks(),
                0,
                true
            );
            event.registerTest(
                test.testId(),
                testData -> new InlineTestInstance(test, testData),
                data
            );
        }
    }
}
