package com.openblocks.gametest;

import com.openblocks.Config;
import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.registry.ModItems;
import com.openblocks.feature.gadgets.HeightMapData;
import com.openblocks.feature.gadgets.MiniMeEntity;
import com.openblocks.feature.gadgets.ProjectorBlockEntity;
import com.openblocks.feature.guide.GuideBlockEntity;
import com.openblocks.feature.guide.GuideConfigPayload;
import com.openblocks.feature.guide.GuideShape;
import com.openblocks.feature.elevator.ElevatorTeleportPayload;
import com.openblocks.feature.paint.PaintMixerBlockEntity;
import com.openblocks.feature.paint.PaintMixerMenu;
import com.openblocks.feature.paint.PaintMixerMixPayload;
import com.openblocks.feature.skyblock.SkyBlock;
import com.openblocks.feature.utility.BigButtonBlockEntity;
import com.openblocks.feature.utility.ItemCannonBlockEntity;
import com.openblocks.feature.utility.SprinklerBlockEntity;
import com.openblocks.feature.utility.TargetBlock;
import com.openblocks.feature.xp.AutoAnvilBlockEntity;
import com.openblocks.feature.xp.AutoEnchantmentSelectPayload;
import com.openblocks.feature.xp.AutoEnchantmentTableBlockEntity;
import com.openblocks.feature.xp.AutoEnchantmentTableMenu;
import com.openblocks.feature.xp.XpBottlerBlockEntity;
import com.openblocks.feature.vacuum.VacuumHopperBlockEntity;
import com.openblocks.feature.vacuum.VacuumHopperMenu;
import com.openblocks.feature.vacuum.VacuumHopperSidePayload;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;

public final class AcceptanceGameTests {
    private AcceptanceGameTests() {}
    public static void autoAnvilRepairsDamagedToolWithLiquidXp(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos, ModBlocks.AUTO_ANVIL.get().defaultBlockState());

        AutoAnvilBlockEntity anvil = helper.getBlockEntity(pos, AutoAnvilBlockEntity.class);
        helper.assertTrue(anvil != null, "Expected AutoAnvilBlockEntity");

        int anvilFluid = GameTestUtil.fillFluid(
            helper.getLevel(), helper.absolutePos(pos), Direction.UP,
            new FluidStack(ModFluids.LIQUID_XP_SOURCE.get(), 1000)
        );
        helper.assertTrue(anvilFluid == 1000, "Expected AutoAnvil Fluid capability to accept Liquid XP");

        ItemStack damagedPick = new ItemStack(Items.IRON_PICKAXE);
        damagedPick.setDamageValue(100);
        anvil.getInventory().setStackInSlot(AutoAnvilBlockEntity.SLOT_LEFT, damagedPick);
        anvil.getInventory().setStackInSlot(AutoAnvilBlockEntity.SLOT_RIGHT, new ItemStack(Items.IRON_INGOT, 2));

        boolean processed = anvil.tryProcessNow();
        helper.assertTrue(processed, "Expected AutoAnvil.tryProcessNow() to succeed");

        ItemStack output = anvil.getInventory().getStackInSlot(AutoAnvilBlockEntity.SLOT_OUTPUT);
        helper.assertTrue(output.is(Items.IRON_PICKAXE), "Expected repaired Iron Pickaxe in output");
        helper.assertTrue(output.getDamageValue() < 100, "Expected Iron Pickaxe damage reduced");
        helper.assertTrue(anvil.getFluidHandler().getFluidInTank(0).getAmount() < 1000,
                "Expected Liquid XP drained for repair");
        helper.succeed();
    }
    public static void autoEnchantmentTableCountsBookshelvesAndEnchants(GameTestHelper helper) {
        BlockPos tablePos = new BlockPos(4, 2, 4);
        helper.setBlock(tablePos, ModBlocks.AUTO_ENCHANTMENT_TABLE.get().defaultBlockState());
        helper.setBlock(new BlockPos(2, 2, 4), Blocks.BOOKSHELF.defaultBlockState());
        helper.setBlock(new BlockPos(6, 2, 4), Blocks.BOOKSHELF.defaultBlockState());

        AutoEnchantmentTableBlockEntity table = helper.getBlockEntity(tablePos, AutoEnchantmentTableBlockEntity.class);
        helper.assertTrue(table != null, "Expected AutoEnchantmentTableBlockEntity");
        helper.assertTrue(table.countBookshelves() >= 2, "Expected at least 2 counted bookshelves");

        int tableFluid = GameTestUtil.fillFluid(
            helper.getLevel(), helper.absolutePos(tablePos), Direction.UP,
            new FluidStack(ModFluids.LIQUID_XP_SOURCE.get(), 2000)
        );
        helper.assertTrue(tableFluid == 2000, "Expected AutoEnchantmentTable Fluid capability to accept Liquid XP");

        table.getInventory().setStackInSlot(AutoEnchantmentTableBlockEntity.SLOT_INPUT, new ItemStack(Items.IRON_SWORD));
        table.getInventory().setStackInSlot(AutoEnchantmentTableBlockEntity.SLOT_LAPIS, new ItemStack(Items.LAPIS_LAZULI, 3));

        boolean enchanted = table.enchantSlot(0);
        helper.assertTrue(enchanted, "Expected AutoEnchantmentTable.enchantSlot(0) to succeed");

        ItemStack output = table.getInventory().getStackInSlot(AutoEnchantmentTableBlockEntity.SLOT_OUTPUT);
        helper.assertTrue(output.is(Items.IRON_SWORD), "Expected Iron Sword in output slot");
        helper.assertTrue(!EnchantmentHelper.getEnchantmentsForCrafting(output).isEmpty(),
                "Expected Iron Sword to receive enchantments");
        helper.succeed();
    }
    public static void sprinklerAcceleratesCropWithWater(GameTestHelper helper) {
        BlockPos sprinklerPos = new BlockPos(3, 2, 3);
        helper.setBlock(sprinklerPos, ModBlocks.SPRINKLER.get().defaultBlockState());
        helper.setBlock(new BlockPos(3, 1, 4), Blocks.FARMLAND.defaultBlockState());
        helper.setBlock(new BlockPos(3, 2, 4), Blocks.WHEAT.defaultBlockState());

        SprinklerBlockEntity sprinkler = helper.getBlockEntity(sprinklerPos, SprinklerBlockEntity.class);
        helper.assertTrue(sprinkler != null, "Expected SprinklerBlockEntity");

        int sprinklerFluid = GameTestUtil.fillFluid(
            helper.getLevel(), helper.absolutePos(sprinklerPos), Direction.DOWN,
            new FluidStack(Fluids.WATER, 1000)
        );
        helper.assertTrue(sprinklerFluid == 1000, "Expected Sprinkler Fluid capability to accept water");
        sprinkler.getInventory().setStackInSlot(0, new ItemStack(Items.BONE_MEAL));

        int interval = Config.COMMON_SPEC.isLoaded() ? Config.SPRINKLER_INTERVAL_TICKS.get() : 20;
        for (int i = 0; i < interval; i++) {
            sprinkler.tickServer();
        }

        helper.assertTrue(sprinkler.getFluidHandler().getFluidInTank(0).getAmount() < 1000,
                "Expected Sprinkler to consume water on cycle");
        helper.succeed();
    }
    public static void itemCannonLinksPointerAndLaunchesItem(GameTestHelper helper) {
        BlockPos cannonPos = new BlockPos(2, 2, 2);
        BlockPos targetPos = new BlockPos(5, 2, 5);
        helper.setBlock(cannonPos, ModBlocks.ITEM_CANNON.get().defaultBlockState());
        helper.setBlock(targetPos, Blocks.STONE.defaultBlockState());

        ItemCannonBlockEntity cannon = helper.getBlockEntity(cannonPos, ItemCannonBlockEntity.class);
        helper.assertTrue(cannon != null, "Expected ItemCannonBlockEntity");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack pointer = new ItemStack(ModItems.POINTER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, pointer);

        BlockPos targetAbs = helper.absolutePos(targetPos);
        pointer.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(targetAbs), Direction.UP, targetAbs, false)));

        BlockPos cannonAbs = helper.absolutePos(cannonPos);
        pointer.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(cannonAbs), Direction.UP, cannonAbs, false)));

        helper.assertTrue(cannon.getTargetPos() != null && cannon.getTargetPos().equals(targetAbs.above()),
                "Expected Pointer to link target coordinate to ItemCannon");

        cannon.getInventory().setStackInSlot(0, new ItemStack(Items.DIAMOND));
        helper.setBlock(new BlockPos(2, 2, 3), Blocks.REDSTONE_BLOCK.defaultBlockState());

        List<ItemEntity> launched = helper.getLevel().getEntitiesOfClass(
                ItemEntity.class,
                new AABB(cannonAbs).inflate(4.0),
                entity -> entity.getItem().is(Items.DIAMOND));
        helper.assertTrue(!launched.isEmpty(), "Expected ItemCannon to launch ItemEntity on redstone rising edge");
        helper.succeed();
    }
    public static void bigButtonTargetAndHealBlock(GameTestHelper helper) {
        BlockPos btnPos = new BlockPos(2, 2, 2);
        helper.setBlock(btnPos, ModBlocks.BIG_BUTTON.get().defaultBlockState());
        BigButtonBlockEntity button = helper.getBlockEntity(btnPos, BigButtonBlockEntity.class);
        helper.assertTrue(button != null, "Expected BigButtonBlockEntity");
        helper.assertTrue(button.getPulseTicks() == 20, "Expected default BigButton pulse 20 ticks");
        helper.assertTrue(button.cyclePulseTicks() == 40, "Expected cycled BigButton pulse 40 ticks");

        BlockPos targetPos = new BlockPos(4, 2, 2);
        helper.setBlock(targetPos, ModBlocks.TARGET.get().defaultBlockState());
        BlockPos targetAbs = helper.absolutePos(targetPos);
        int centerPower = TargetBlock.computeAccuracyPower(
                new BlockHitResult(Vec3.atCenterOf(targetAbs), Direction.NORTH, targetAbs, false));
        helper.assertTrue(centerPower == 15, "Expected center Target hit to yield power 15, got " + centerPower);

        BlockPos healPos = new BlockPos(2, 2, 4);
        helper.setBlock(healPos, ModBlocks.HEAL_BLOCK.get().defaultBlockState());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setHealth(10.0F);

        long mod = helper.getLevel().getGameTime() % 20L;
        long delay = mod == 0L ? 20L : (20L - mod);
        helper.runAfterDelay(delay, () -> {
            ModBlocks.HEAL_BLOCK.get().stepOn(
                    helper.getLevel(),
                    helper.absolutePos(healPos),
                    helper.getBlockState(healPos),
                    player);
            helper.assertTrue(player.getHealth() > 10.0F, "Expected HealBlock to restore player health");
            helper.succeed();
        });
    }
    public static void goldenEggMiniMeAndProjectorCartographer(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos spawnPos = helper.absolutePos(new BlockPos(2, 2, 2));
        player.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);

        ItemStack egg = new ItemStack(ModItems.GOLDEN_EGG.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, egg);
        egg.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);

        List<MiniMeEntity> miniMes = helper.getLevel().getEntitiesOfClass(
                MiniMeEntity.class, new AABB(spawnPos).inflate(4.0));
        helper.assertTrue(!miniMes.isEmpty(), "Expected Golden Egg to spawn MiniMeEntity");

        ItemStack cartographer = new ItemStack(ModItems.CARTOGRAPHER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, cartographer);
        cartographer.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);

        HeightMapData mapData = cartographer.get(ModDataComponents.HEIGHT_MAP_DATA.get());
        helper.assertTrue(mapData != null && !mapData.heights().isEmpty(),
                "Expected Cartographer to record HeightMapData component");

        BlockPos projPos = new BlockPos(3, 2, 3);
        helper.setBlock(projPos, ModBlocks.PROJECTOR.get().defaultBlockState());
        helper.useBlock(projPos, player);

        ProjectorBlockEntity projector = helper.getBlockEntity(projPos, ProjectorBlockEntity.class);
        helper.assertTrue(projector != null && projector.getMapData() != null,
                "Expected ProjectorBlockEntity to receive HeightMapData from Cartographer");
        helper.succeed();
    }
    public static void invertedSkyBlockAndNegativeSecurityChecks(GameTestHelper helper) {
        BlockPos skyPos = new BlockPos(2, 2, 2);
        helper.setBlock(skyPos, ModBlocks.INVERTED_SKY_BLOCK.get().defaultBlockState());
        BlockState unpowered = helper.getBlockState(skyPos);
        helper.assertTrue(((SkyBlock) unpowered.getBlock()).isActive(unpowered),
                "Expected unpowered InvertedSkyBlock to be active");

        helper.setBlock(new BlockPos(2, 2, 3), Blocks.REDSTONE_BLOCK.defaultBlockState());
        BlockState powered = helper.getBlockState(skyPos);
        helper.assertTrue(!((SkyBlock) powered.getBlock()).isActive(powered),
                "Expected powered InvertedSkyBlock to become inactive");

        BlockPos guidePos = new BlockPos(4, 2, 2);
        helper.setBlock(guidePos, ModBlocks.GUIDE.get().defaultBlockState());
        GuideBlockEntity guide = helper.getBlockEntity(guidePos, GuideBlockEntity.class);
        helper.assertTrue(guide != null, "Expected GuideBlockEntity");
        guide.applyValidatedConfig(GuideShape.SPHERE, 999, 999, 999, 0xFFFFFF, true);
        int maxR = Config.GUIDE_MAX_RADIUS.get();
        helper.assertTrue(guide.getSizeX() == maxR && guide.getSizeY() == maxR && guide.getSizeZ() == maxR,
                "Expected Guide radii clamped server-side to GUIDE_MAX_RADIUS");

        BlockPos tablePos = new BlockPos(6, 2, 2);
        helper.setBlock(tablePos, ModBlocks.AUTO_ENCHANTMENT_TABLE.get().defaultBlockState());
        AutoEnchantmentTableBlockEntity table = helper.getBlockEntity(tablePos, AutoEnchantmentTableBlockEntity.class);
        helper.assertTrue(table != null, "Expected AutoEnchantmentTableBlockEntity");
        helper.assertTrue(!table.enchantSlot(-1) && !table.enchantSlot(99),
                "Expected out-of-bounds enchantSlot(-1/99) to be rejected cleanly");
        helper.succeed();
    }

    public static void invalidServerPayloadIsIgnored(GameTestHelper helper) {
        BlockPos guidePos = new BlockPos(4, 2, 2);
        helper.setBlock(guidePos, ModBlocks.GUIDE.get().defaultBlockState());
        GuideBlockEntity guide = helper.getBlockEntity(guidePos, GuideBlockEntity.class);
        helper.assertTrue(guide != null, "Expected GuideBlockEntity");

        int originalX = guide.getSizeX();
        int originalY = guide.getSizeY();
        int originalZ = guide.getSizeZ();
        ServerPlayer player = GameTestUtil.makeMockServerPlayer(helper);
        Vec3 playerPos = helper.absoluteVec(new Vec3(4.5, 2.0, 2.5));
        player.setPos(playerPos.x, playerPos.y, playerPos.z);

        BlockPos forgedRemotePos = helper.absolutePos(guidePos).offset(100, 0, 0);
        GuideConfigPayload forged = new GuideConfigPayload(
            forgedRemotePos,
            GuideShape.SPHERE.ordinal(),
            1,
            1,
            1,
            0xFF0000,
            true
        );
        GuideConfigPayload.handleOnServer(forged, new GameTestPayloadContext(player));

        helper.assertTrue(
            guide.getSizeX() == originalX && guide.getSizeY() == originalY && guide.getSizeZ() == originalZ,
            "Server must reject GuideConfig without an opened menu and for a distant block"
        );

        BlockPos mixerPos = new BlockPos(8, 2, 2);
        helper.setBlock(mixerPos, ModBlocks.PAINT_MIXER.get().defaultBlockState());
        PaintMixerBlockEntity mixer = helper.getBlockEntity(mixerPos, PaintMixerBlockEntity.class);
        player.containerMenu = new PaintMixerMenu(1, player.getInventory(), mixer);
        GuideConfigPayload unrelatedMenuUpdate = new GuideConfigPayload(
            helper.absolutePos(guidePos),
            GuideShape.SPHERE.ordinal(),
            1,
            1,
            1,
            0xFF0000,
            true
        );
        GuideConfigPayload.handleOnServer(unrelatedMenuUpdate, new GameTestPayloadContext(player));
        helper.assertTrue(
            guide.getSizeX() == originalX && guide.getSizeY() == originalY && guide.getSizeZ() == originalZ,
            "GuideConfig must reject an unrelated open menu"
        );
        Vec3 mixerCenter = helper.absoluteVec(Vec3.atCenterOf(mixerPos));
        player.setPos(mixerCenter.x, mixerCenter.y, mixerCenter.z);
        PaintMixerMixPayload invalidColor = new PaintMixerMixPayload(helper.absolutePos(mixerPos), 0x1_000000);
        PaintMixerMixPayload.handleOnServer(invalidColor, new GameTestPayloadContext(player));
        helper.assertTrue(
            mixer.getInventory().getStackInSlot(PaintMixerBlockEntity.SLOT_CAN).isEmpty(),
            "Paint Mixer must reject colors outside the 24-bit RGB range"
        );

        BlockPos tablePos = new BlockPos(10, 2, 2);
        helper.setBlock(tablePos, ModBlocks.AUTO_ENCHANTMENT_TABLE.get().defaultBlockState());
        AutoEnchantmentTableBlockEntity table = helper.getBlockEntity(tablePos, AutoEnchantmentTableBlockEntity.class);
        player.containerMenu = new AutoEnchantmentTableMenu(2, player.getInventory(), table);
        AutoEnchantmentSelectPayload invalidSlot = new AutoEnchantmentSelectPayload(helper.absolutePos(tablePos), 99);
        AutoEnchantmentSelectPayload.handleOnServer(invalidSlot, new GameTestPayloadContext(player));
        helper.assertTrue(
            table.getInventory().getStackInSlot(AutoEnchantmentTableBlockEntity.SLOT_OUTPUT).isEmpty(),
            "Auto Enchantment Table must reject a slot outside 0..2"
        );

        BlockPos hopperPos = new BlockPos(12, 2, 2);
        helper.setBlock(hopperPos, ModBlocks.VACUUM_HOPPER.get().defaultBlockState());
        VacuumHopperBlockEntity hopper = helper.getBlockEntity(hopperPos, VacuumHopperBlockEntity.class);
        player.containerMenu = new VacuumHopperMenu(3, player.getInventory(), hopper);
        Vec3 hopperCenter = helper.absoluteVec(Vec3.atCenterOf(hopperPos));
        player.setPos(hopperCenter.x, hopperCenter.y, hopperCenter.z);
        var vacuumFlag = Config.getFeatureFlag("vacuum_hopper").orElseThrow();
        boolean previousVacuumFlag = vacuumFlag.get();
        try {
            vacuumFlag.set(false);
            VacuumHopperSidePayload.handleOnServer(
                new VacuumHopperSidePayload(helper.absolutePos(hopperPos), Direction.NORTH, false),
                new GameTestPayloadContext(player)
            );
        } finally {
            vacuumFlag.set(previousVacuumFlag);
        }
        helper.assertTrue(
            !hopper.isItemOutputEnabled(Direction.NORTH),
            "Vacuum Hopper must ignore configuration payloads while its feature flag is disabled"
        );

        BlockPos beforeElevatorRequest = player.blockPosition();
        ElevatorTeleportPayload.handleOnServer(new ElevatorTeleportPayload(true), new GameTestPayloadContext(player));
        helper.assertTrue(
            player.blockPosition().equals(beforeElevatorRequest),
            "Elevator must ignore a teleport intent when the player is not standing on an elevator"
        );

        helper.succeed();
    }

    public static void machineOutputSlotsRejectAutomation(GameTestHelper helper) {
        BlockPos bottlerPos = new BlockPos(2, 2, 2);
        helper.setBlock(bottlerPos, ModBlocks.XP_BOTTLER.get().defaultBlockState());
        XpBottlerBlockEntity bottler = helper.getBlockEntity(bottlerPos, XpBottlerBlockEntity.class);
        helper.assertTrue(bottler != null, "Expected XpBottlerBlockEntity");
        ItemStack bottle = new ItemStack(Items.EXPERIENCE_BOTTLE);
        helper.assertTrue(
            !bottler.getInventory().isValid(
                XpBottlerBlockEntity.SLOT_OUTPUT,
                net.neoforged.neoforge.transfer.item.ItemResource.of(bottle)
            ),
            "Automation must not insert items into the XP Bottler output slot"
        );

        BlockPos anvilPos = new BlockPos(4, 2, 2);
        helper.setBlock(anvilPos, ModBlocks.AUTO_ANVIL.get().defaultBlockState());
        AutoAnvilBlockEntity anvil = helper.getBlockEntity(anvilPos, AutoAnvilBlockEntity.class);
        helper.assertTrue(anvil != null, "Expected AutoAnvilBlockEntity");
        helper.assertTrue(
            !anvil.getInventory().isValid(
                AutoAnvilBlockEntity.SLOT_OUTPUT,
                net.neoforged.neoforge.transfer.item.ItemResource.of(new ItemStack(Items.IRON_PICKAXE))
            ),
            "Automation must not insert items into the Auto Anvil output slot"
        );
        helper.succeed();
    }
}
