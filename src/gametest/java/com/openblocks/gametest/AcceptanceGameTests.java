package com.openblocks.gametest;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModAttachments;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModEntities;
import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.util.XpUtils;
import com.openblocks.feature.gadgets.HeightMapData;
import com.openblocks.feature.gadgets.MiniMeEntity;
import com.openblocks.feature.gadgets.ProjectorBlockEntity;
import com.openblocks.feature.glider.GliderHandler;
import com.openblocks.feature.guide.GuideBlockEntity;
import com.openblocks.feature.guide.GuideShape;
import com.openblocks.feature.paint.CanvasBlockEntity;
import com.openblocks.feature.paint.PaintBrushItem;
import com.openblocks.feature.paint.PaintCanItem;
import com.openblocks.feature.paint.SqueegeeItem;
import com.openblocks.feature.skyblock.SkyBlock;
import com.openblocks.feature.sleepingbag.SleepingBagEvents;
import com.openblocks.feature.utility.BigButtonBlock;
import com.openblocks.feature.utility.ItemCannonBlockEntity;
import com.openblocks.feature.utility.PointerItem;
import com.openblocks.feature.utility.SprinklerBlockEntity;
import com.openblocks.feature.utility.TargetBlock;
import com.openblocks.feature.xp.AutoAnvilBlockEntity;
import com.openblocks.feature.xp.AutoEnchantmentTableBlockEntity;
import com.openblocks.feature.xp.XpBottlerBlockEntity;
import java.util.List;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Deep Acceptance integration suite covering Stages 3–5 blind spots and negative/security checks.
 */
@SuppressWarnings("UnstableApiUsage")
public class AcceptanceGameTests extends GameTestBase {
    private static final String ARENA = "openblocks:empty_arena";

    @GameTest(structure = ARENA)
    @SuppressWarnings("deprecation")
    public void hangGliderAndSleepingBagLifecycle(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        long origTime = level.getOverworldClockTime();
        try {
            // Hang Glider deploy + landing auto-retract
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.HANG_GLIDER));
            player.setOnGround(false);
            GliderHandler.toggleGlider(player);
            helper.assertTrue(GliderHandler.isDeployed(player), "GLIDER_DEPLOYED must be true");

            player.setOnGround(true);
            GliderHandler.tickPlayer(player);
            helper.assertFalse(GliderHandler.isDeployed(player), "Landing on ground must retract glider");

            // Sleeping Bag preserves spawn point
            BlockPos homeBed = new BlockPos(12, 64, 12);
            player.setRespawnPosition(new ServerPlayer.RespawnConfig(LevelData.RespawnData.of(Level.OVERWORLD, homeBed, 0.0F, 0.0F), true), false);
            helper.setBlock(new BlockPos(4, 1, 4), Blocks.STONE);
            BlockPos bagPos = helper.absolutePos(new BlockPos(4, 2, 4));
            player.teleportTo(bagPos.getX() + 0.5, bagPos.getY(), bagPos.getZ() + 0.5);

            level.clockManager().setTotalTicks(level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD), 18000L);
            level.updateSkyBrightness();
            player.setAttached(ModAttachments.SLEEPING_IN_BAG, Boolean.TRUE);
            helper.assertFalse(
                EntitySleepEvents.ALLOW_SETTING_SPAWN.invoker().allowSettingSpawn(player, bagPos),
                "ALLOW_SETTING_SPAWN must be false while in sleeping bag"
            );
            boolean sleepStarted = startSleepingInVirtualBed(player, level, bagPos);
            helper.assertTrue(sleepStarted && player.isSleeping(), "Player should sleep in sleeping bag");
            helper.assertTrue(homeBed.equals(player.getRespawnConfig().respawnData().pos()), "Respawn point must not be overwritten");
            player.stopSleepInBed(true, true);
            helper.assertFalse(SleepingBagEvents.isSleepingInBag(player), "Waking up must clear SLEEPING_IN_BAG");
        } finally {
            level.clockManager().setTotalTicks(level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD), origTime);
            level.updateSkyBrightness();
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    @SuppressWarnings("deprecation")
    public void invertedSkyBlockAndCanvasPaintCleanup(GameTestHelper helper) {
        // Inverted Sky Block redstone toggle
        BlockPos skyRel = new BlockPos(2, 2, 2);
        helper.setBlock(skyRel, ModBlocks.INVERTED_SKY_BLOCK);
        helper.assertTrue(
            ModBlocks.INVERTED_SKY_BLOCK.isActive(helper.getBlockState(skyRel)),
            "Inverted Sky Block starts active"
        );
        helper.setBlock(new BlockPos(2, 2, 3), Blocks.REDSTONE_BLOCK);
        helper.assertTrue(
            helper.getBlockState(skyRel).getValue(SkyBlock.POWERED)
                && !ModBlocks.INVERTED_SKY_BLOCK.isActive(helper.getBlockState(skyRel)),
            "Inverted Sky Block becomes inactive when powered"
        );

        // Canvas paint + Squeegee sneak clearAll
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        try {
            BlockPos canvasRel = new BlockPos(5, 2, 5);
            BlockPos absCanvas = helper.absolutePos(canvasRel);
            helper.setBlock(canvasRel, ModBlocks.CANVAS);
            CanvasBlockEntity canvas = helper.getBlockEntity(canvasRel, CanvasBlockEntity.class);
            helper.assertTrue(canvas != null, "CanvasBlockEntity should exist");

            ItemStack can = PaintCanItem.createFilled(0x11AAEE, 4);
            ItemStack brush = new ItemStack(ModItems.PAINT_BRUSH);
            helper.assertTrue(PaintBrushItem.dipIntoCan(brush, can, false), "Brush dip must succeed");

            player.setItemInHand(InteractionHand.MAIN_HAND, brush);
            brush.useOn(new UseOnContext(
                level, player, InteractionHand.MAIN_HAND, brush,
                new BlockHitResult(Vec3.atCenterOf(absCanvas), Direction.UP, absCanvas, false)
            ));
            brush.useOn(new UseOnContext(
                level, player, InteractionHand.MAIN_HAND, brush,
                new BlockHitResult(Vec3.atCenterOf(absCanvas), Direction.EAST, absCanvas, false)
            ));
            helper.assertTrue(canvas.getFaceColor(Direction.UP) == 0x11AAEE, "UP face painted");
            helper.assertTrue(canvas.getFaceColor(Direction.EAST) == 0x11AAEE, "EAST face painted");

            // Shift+Use Squeegee clears all faces
            player.setShiftKeyDown(true);
            ItemStack squeegee = new ItemStack(ModItems.SQUEEGEE);
            player.setItemInHand(InteractionHand.MAIN_HAND, squeegee);
            squeegee.useOn(new UseOnContext(
                level, player, InteractionHand.MAIN_HAND, squeegee,
                new BlockHitResult(Vec3.atCenterOf(absCanvas), Direction.UP, absCanvas, false)
            ));
            helper.assertTrue(
                canvas.getFaceColor(Direction.UP) == CanvasBlockEntity.DEFAULT_COLOR
                    && canvas.getFaceColor(Direction.EAST) == CanvasBlockEntity.DEFAULT_COLOR,
                "Sneaking with Squeegee must clear all faces"
            );
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    public void autoAnvilRepairsDamagedToolWithLiquidXpDroplets(GameTestHelper helper) {
        BlockPos relPos = new BlockPos(4, 2, 4);
        helper.setBlock(relPos, ModBlocks.AUTO_ANVIL);
        AutoAnvilBlockEntity anvil = helper.getBlockEntity(relPos, AutoAnvilBlockEntity.class);
        helper.assertTrue(anvil != null, "AutoAnvilBlockEntity should exist");

        try (Transaction tx = Transaction.openOuter()) {
            long inserted = anvil.getTank().insert(FluidVariant.of(ModFluids.LIQUID_XP_STILL), FluidConstants.BUCKET * 4L, tx);
            helper.assertTrue(inserted == FluidConstants.BUCKET * 4L, "Anvil tank should accept 4 buckets of Liquid XP");
            tx.commit();
        }
        long beforeDroplets = anvil.getTank().getAmount();

        ItemStack damagedPick = new ItemStack(Items.IRON_PICKAXE);
        damagedPick.setDamageValue(120);
        anvil.getInventory().setItem(AutoAnvilBlockEntity.SLOT_LEFT, damagedPick);
        anvil.getInventory().setItem(AutoAnvilBlockEntity.SLOT_RIGHT, new ItemStack(Items.IRON_INGOT, 2));

        helper.assertTrue(anvil.tryProcessNow(), "AutoAnvil should repair damaged iron pickaxe");
        ItemStack out = anvil.getInventory().getItem(AutoAnvilBlockEntity.SLOT_OUTPUT);
        helper.assertTrue(out.is(Items.IRON_PICKAXE) && out.getDamageValue() < 120, "Output pickaxe must be repaired");
        helper.assertTrue(anvil.getTank().getAmount() < beforeDroplets, "Liquid XP droplets must be consumed");
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    public void autoEnchantmentTableCountsBookshelvesAndEnchants(GameTestHelper helper) {
        BlockPos tableRel = new BlockPos(4, 2, 4);
        helper.setBlock(tableRel, ModBlocks.AUTO_ENCHANTMENT_TABLE);
        // Place 15 bookshelves in a valid ring (radius 2)
        int placed = 0;
        for (int dx = -2; dx <= 2 && placed < 15; dx++) {
            for (int dz = -2; dz <= 2 && placed < 15; dz++) {
                if (Math.abs(dx) == 2 || Math.abs(dz) == 2) {
                    helper.setBlock(tableRel.offset(dx, 0, dz), Blocks.BOOKSHELF);
                    placed++;
                }
            }
        }

        AutoEnchantmentTableBlockEntity table = helper.getBlockEntity(tableRel, AutoEnchantmentTableBlockEntity.class);
        helper.assertTrue(table != null, "AutoEnchantmentTableBlockEntity should exist");
        helper.assertTrue(table.countBookshelves() == 15, "Must detect 15 surrounding bookshelves");

        try (Transaction tx = Transaction.openOuter()) {
            table.getTank().insert(FluidVariant.of(ModFluids.LIQUID_XP_STILL), FluidConstants.BUCKET * 6L, tx);
            tx.commit();
        }
        long beforeDroplets = table.getTank().getAmount();

        table.getInventory().setItem(AutoEnchantmentTableBlockEntity.SLOT_INPUT, new ItemStack(Items.IRON_SWORD));
        table.getInventory().setItem(AutoEnchantmentTableBlockEntity.SLOT_LAPIS, new ItemStack(Items.LAPIS_LAZULI, 3));
        table.recomputeCosts();

        helper.assertTrue(table.enchantSlot(0), "Enchanting slot 0 must succeed");
        ItemStack enchanted = table.getInventory().getItem(AutoEnchantmentTableBlockEntity.SLOT_OUTPUT);
        helper.assertTrue(
            enchanted.is(Items.IRON_SWORD) && !enchanted.getEnchantments().isEmpty(),
            "Output sword must receive enchantments"
        );
        helper.assertTrue(table.getTank().getAmount() < beforeDroplets, "Liquid XP droplets must be drained");
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    @SuppressWarnings("deprecation")
    public void sprinklerCannonPointerButtonTargetHealFlow(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        // 1. Sprinkler consumes water droplets
        BlockPos sprinklerRel = new BlockPos(2, 2, 2);
        helper.setBlock(sprinklerRel, ModBlocks.SPRINKLER);
        SprinklerBlockEntity sprinkler = helper.getBlockEntity(sprinklerRel, SprinklerBlockEntity.class);
        helper.assertTrue(sprinkler != null, "SprinklerBlockEntity should exist");
        try (Transaction tx = Transaction.openOuter()) {
            sprinkler.getFluidStorage(Direction.UP).insert(FluidVariant.of(Fluids.WATER), FluidConstants.BUCKET, tx);
            tx.commit();
        }
        long waterBefore = sprinkler.getFluidStorage(Direction.UP).iterator().next().getAmount();
        int interval = OpenBlocksConfig.getData().sprinklerIntervalTicks;
        for (int i = 0; i < interval; i++) {
            sprinkler.tickServer();
        }
        long waterAfter = sprinkler.getFluidStorage(Direction.UP).iterator().next().getAmount();
        helper.assertTrue(waterAfter < waterBefore, "Sprinkler must consume water droplets on interval tick");

        // 2. Item Cannon + Pointer launches ItemEntity
        BlockPos cannonRel = new BlockPos(6, 2, 2);
        BlockPos absCannon = helper.absolutePos(cannonRel);
        BlockPos targetPos = absCannon.north(4);
        helper.setBlock(cannonRel, ModBlocks.ITEM_CANNON);
        ItemCannonBlockEntity cannon = helper.getBlockEntity(cannonRel, ItemCannonBlockEntity.class);
        helper.assertTrue(cannon != null, "ItemCannonBlockEntity should exist");

        ItemStack pointer = new ItemStack(ModItems.POINTER);
        PointerItem.class.cast(ModItems.POINTER);
        pointer.set(
            ModDataComponents.CANNON_TARGET_DATA,
            new com.openblocks.feature.utility.CannonTargetData(targetPos, level.dimension())
        );
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, pointer);
            pointer.useOn(new UseOnContext(
                level, player, InteractionHand.MAIN_HAND, pointer,
                new BlockHitResult(Vec3.atCenterOf(absCannon), Direction.UP, absCannon, false)
            ));
            helper.assertTrue(targetPos.equals(cannon.getTargetPos()), "Pointer must link targetPos onto ItemCannon");

            cannon.getInventory().setItem(0, new ItemStack(Items.APPLE));
            helper.assertTrue(cannon.fireOneItem(), "ItemCannon must fire stored item");
            List<ItemEntity> launched = level.getEntitiesOfClass(ItemEntity.class, new AABB(absCannon).inflate(3.0));
            helper.assertFalse(launched.isEmpty(), "Fired ItemEntity must spawn in level");

            // 3. BigButton, Target accuracy math, HealBlock
            BlockPos buttonRel = new BlockPos(4, 2, 6);
            helper.setBlock(buttonRel, ModBlocks.BIG_BUTTON);
            helper.assertFalse(helper.getBlockState(buttonRel).getValue(BigButtonBlock.POWERED), "BigButton starts unpowered");

            BlockHitResult centerHit = new BlockHitResult(new Vec3(0.5, 0.5, 0.0), Direction.NORTH, BlockPos.ZERO, false);
            helper.assertTrue(TargetBlock.computeAccuracyPower(centerHit) == 15, "Bullseye Target hit must output 15");

            BlockPos healRel = new BlockPos(6, 2, 6);
            BlockPos absHeal = helper.absolutePos(healRel);
            helper.setBlock(healRel, ModBlocks.HEAL_BLOCK);
            long savedTick = level.getGameTime();
            player.setHealth(10.0F);
            // Advance level time until tick % 20 == 0 via server tick or stepOn check
            long aligned = ((savedTick / 20L) + 1L) * 20L;
            level.getServer().getWorldData().overworldData().setGameTime(aligned);
            ModBlocks.HEAL_BLOCK.stepOn(level, absHeal, helper.getBlockState(healRel), player);
            helper.assertTrue(player.getHealth() > 10.0F, "HealBlock must heal damaged player when standing on top");
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    @SuppressWarnings("deprecation")
    public void goldenEggMiniMeAndCartographerProjectorFlow(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        try {
            BlockPos absCenter = helper.absolutePos(new BlockPos(4, 2, 4));
            player.teleportTo(absCenter.getX() + 0.5, absCenter.getY(), absCenter.getZ() + 0.5);

            // Golden Egg -> spawns MiniMeEntity
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.GOLDEN_EGG));
            ModItems.GOLDEN_EGG.use(level, player, InteractionHand.MAIN_HAND);
            List<MiniMeEntity> minis = level.getEntitiesOfClass(MiniMeEntity.class, new AABB(absCenter).inflate(4.0));
            helper.assertFalse(minis.isEmpty(), "GoldenEgg must spawn MiniMeEntity");
            helper.assertTrue(
                minis.get(0).getOwnerUuid().isPresent() && minis.get(0).getOwnerUuid().get().equals(player.getUUID()),
                "MiniMeEntity must bind owner UUID"
            );
            minis.forEach(Entity::discard);

            // Cartographer -> HeightMapData -> Projector
            ItemStack carto = new ItemStack(ModItems.CARTOGRAPHER);
            player.setItemInHand(InteractionHand.MAIN_HAND, carto);
            ModItems.CARTOGRAPHER.use(level, player, InteractionHand.MAIN_HAND);
            HeightMapData mapData = carto.get(ModDataComponents.HEIGHT_MAP_DATA);
            helper.assertTrue(
                mapData != null && mapData.heights().size() == 256 && mapData.colors().size() == 256,
                "Cartographer must record 16x16 HeightMapData"
            );

            BlockPos projRel = new BlockPos(4, 2, 4);
            helper.setBlock(projRel, ModBlocks.PROJECTOR);
            ProjectorBlockEntity projector = helper.getBlockEntity(projRel, ProjectorBlockEntity.class);
            helper.assertTrue(projector != null, "ProjectorBlockEntity should exist");
            projector.setMapData(mapData);
            helper.assertTrue(projector.getMapData() != null && projector.getMapData().gridSize() == 16, "Projector must store HeightMapData");
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(structure = ARENA)
    public void negativeSecurityValidationRejectsInvalidInputsAndDisabledFlags(GameTestHelper helper) {
        // 1. Guide radius clamped on server
        BlockPos guideRel = new BlockPos(2, 2, 2);
        helper.setBlock(guideRel, ModBlocks.BUILDING_GUIDE);
        GuideBlockEntity guide = helper.getBlockEntity(guideRel, GuideBlockEntity.class);
        helper.assertTrue(guide != null, "GuideBlockEntity should exist");
        guide.applyValidatedConfig(GuideShape.SPHERE, 9999, -5, 500, 0xFFFFFF, true);
        int maxRadius = OpenBlocksConfig.getData().guideMaxRadius;
        helper.assertTrue(
            guide.getSizeX() == maxRadius && guide.getSizeY() == 1 && guide.getSizeZ() == maxRadius,
            "Oversized/negative Guide radii must be clamped strictly"
        );

        // 2. AutoEnchantmentTable rejects out-of-range slot indices
        BlockPos enchRel = new BlockPos(4, 2, 2);
        helper.setBlock(enchRel, ModBlocks.AUTO_ENCHANTMENT_TABLE);
        AutoEnchantmentTableBlockEntity table = helper.getBlockEntity(enchRel, AutoEnchantmentTableBlockEntity.class);
        helper.assertTrue(table != null, "AutoEnchantmentTableBlockEntity should exist");
        helper.assertFalse(table.enchantSlot(-1), "Negative enchantment slot must be rejected");
        helper.assertFalse(table.enchantSlot(99), "Out-of-bounds enchantment slot must be rejected");

        // 3. Disabled feature flag blocks XpBottler processing
        BlockPos bottlerRel = new BlockPos(6, 2, 2);
        helper.setBlock(bottlerRel, ModBlocks.XP_BOTTLER);
        XpBottlerBlockEntity bottler = helper.getBlockEntity(bottlerRel, XpBottlerBlockEntity.class);
        helper.assertTrue(bottler != null, "XpBottlerBlockEntity should exist");
        try (Transaction tx = Transaction.openOuter()) {
            bottler.getTank().insert(FluidVariant.of(ModFluids.LIQUID_XP_STILL), FluidConstants.BUCKET, tx);
            tx.commit();
        }
        bottler.getInventory().setItem(XpBottlerBlockEntity.SLOT_INPUT, new ItemStack(Items.GLASS_BOTTLE));
        try {
            OpenBlocksConfig.setFeatureOverride("xp_bottler", Boolean.FALSE);
            for (int i = 0; i < XpBottlerBlockEntity.PROGRESS_TICKS + 2; i++) {
                bottler.tickServer();
            }
            helper.assertTrue(
                bottler.getInventory().getItem(XpBottlerBlockEntity.SLOT_OUTPUT).isEmpty()
                    && bottler.getProgress() == 0,
                "Disabled xp_bottler feature flag must prevent processing"
            );
        } finally {
            OpenBlocksConfig.clearFeatureOverrides();
        }
        helper.succeed();
    }
}
