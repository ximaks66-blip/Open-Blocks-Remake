package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.beartrap.BearTrapBlockEntity;
import com.openblocks.feature.fan.FanBlockEntity;
import com.openblocks.feature.grave.GraveBlockEntity;
import com.openblocks.feature.guide.GuideBlockEntity;
import com.openblocks.feature.paint.CanvasBlockEntity;
import com.openblocks.feature.paint.PaintMixerBlockEntity;
import com.openblocks.feature.skyblock.SkyBlockEntity;
import com.openblocks.feature.trophy.TrophyBlockEntity;
import com.openblocks.feature.tank.TankBlockEntity;
import com.openblocks.feature.vacuum.VacuumHopperBlockEntity;
import com.openblocks.feature.xp.XpShowerBlockEntity;
import com.openblocks.feature.xp.AutoAnvilBlockEntity;
import com.openblocks.feature.xp.AutoEnchantmentTableBlockEntity;
import com.openblocks.feature.xp.XpBottlerBlockEntity;
import com.openblocks.feature.utility.BigButtonBlockEntity;
import com.openblocks.feature.utility.BlockPlacerBlockEntity;
import com.openblocks.feature.utility.ItemCannonBlockEntity;
import com.openblocks.feature.utility.SprinklerBlockEntity;
import com.openblocks.feature.gadgets.ProjectorBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, OpenBlocks.MOD_ID);

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FanBlockEntity>> FAN =
        BLOCK_ENTITIES.register(
            "fan",
            () -> BlockEntityType.Builder.of(FanBlockEntity::new, ModBlocks.FAN.get()).build(null)
        );

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BearTrapBlockEntity>> BEAR_TRAP =
        BLOCK_ENTITIES.register(
            "bear_trap",
            () -> BlockEntityType.Builder.of(BearTrapBlockEntity::new, ModBlocks.BEAR_TRAP.get()).build(null)
        );

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TankBlockEntity>> TANK =
        BLOCK_ENTITIES.register(
            "tank",
            () -> BlockEntityType.Builder.of(TankBlockEntity::new, ModBlocks.TANK.get()).build(null)
        );

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VacuumHopperBlockEntity>> VACUUM_HOPPER =
        BLOCK_ENTITIES.register(
            "vacuum_hopper",
            () -> BlockEntityType.Builder.of(VacuumHopperBlockEntity::new, ModBlocks.VACUUM_HOPPER.get()).build(null)
        );

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<XpShowerBlockEntity>> XP_SHOWER =
        BLOCK_ENTITIES.register(
            "xp_shower",
            () -> BlockEntityType.Builder.of(XpShowerBlockEntity::new, ModBlocks.XP_SHOWER.get()).build(null)
        );

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GraveBlockEntity>> GRAVE =
        BLOCK_ENTITIES.register(
            "grave",
            () -> BlockEntityType.Builder.of(GraveBlockEntity::new, ModBlocks.GRAVE.get()).build(null)
        );

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GuideBlockEntity>> GUIDE =
        BLOCK_ENTITIES.register("guide", () -> BlockEntityType.Builder.of(
            GuideBlockEntity::new, ModBlocks.GUIDE.get(), ModBlocks.ENHANCED_GUIDE.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CanvasBlockEntity>> CANVAS =
        BLOCK_ENTITIES.register("canvas", () -> BlockEntityType.Builder.of(CanvasBlockEntity::new, ModBlocks.CANVAS.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PaintMixerBlockEntity>> PAINT_MIXER =
        BLOCK_ENTITIES.register("paint_mixer", () -> BlockEntityType.Builder.of(PaintMixerBlockEntity::new, ModBlocks.PAINT_MIXER.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SkyBlockEntity>> SKY_BLOCK =
        BLOCK_ENTITIES.register("sky_block", () -> BlockEntityType.Builder.of(
            SkyBlockEntity::new, ModBlocks.SKY_BLOCK.get(), ModBlocks.INVERTED_SKY_BLOCK.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrophyBlockEntity>> TROPHY =
        BLOCK_ENTITIES.register("trophy", () -> BlockEntityType.Builder.of(TrophyBlockEntity::new, ModBlocks.TROPHY.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<XpBottlerBlockEntity>> XP_BOTTLER =
        BLOCK_ENTITIES.register("xp_bottler", () -> BlockEntityType.Builder.of(XpBottlerBlockEntity::new, ModBlocks.XP_BOTTLER.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AutoAnvilBlockEntity>> AUTO_ANVIL =
        BLOCK_ENTITIES.register("auto_anvil", () -> BlockEntityType.Builder.of(AutoAnvilBlockEntity::new, ModBlocks.AUTO_ANVIL.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AutoEnchantmentTableBlockEntity>> AUTO_ENCHANTMENT_TABLE =
        BLOCK_ENTITIES.register("auto_enchantment_table", () -> BlockEntityType.Builder.of(AutoEnchantmentTableBlockEntity::new, ModBlocks.AUTO_ENCHANTMENT_TABLE.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SprinklerBlockEntity>> SPRINKLER =
        BLOCK_ENTITIES.register("sprinkler", () -> BlockEntityType.Builder.of(SprinklerBlockEntity::new, ModBlocks.SPRINKLER.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlockPlacerBlockEntity>> BLOCK_PLACER =
        BLOCK_ENTITIES.register("block_placer", () -> BlockEntityType.Builder.of(BlockPlacerBlockEntity::new, ModBlocks.BLOCK_PLACER.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ItemCannonBlockEntity>> ITEM_CANNON =
        BLOCK_ENTITIES.register("item_cannon", () -> BlockEntityType.Builder.of(ItemCannonBlockEntity::new, ModBlocks.ITEM_CANNON.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BigButtonBlockEntity>> BIG_BUTTON =
        BLOCK_ENTITIES.register("big_button", () -> BlockEntityType.Builder.of(BigButtonBlockEntity::new, ModBlocks.BIG_BUTTON.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ProjectorBlockEntity>> PROJECTOR =
        BLOCK_ENTITIES.register("projector", () -> BlockEntityType.Builder.of(ProjectorBlockEntity::new, ModBlocks.PROJECTOR.get()).build(null));

    private ModBlockEntities() {}

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
