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
            () -> new BlockEntityType<>(FanBlockEntity::new, ModBlocks.FAN.get())
        );

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BearTrapBlockEntity>> BEAR_TRAP =
        BLOCK_ENTITIES.register(
            "bear_trap",
            () -> new BlockEntityType<>(BearTrapBlockEntity::new, ModBlocks.BEAR_TRAP.get())
        );

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TankBlockEntity>> TANK =
        BLOCK_ENTITIES.register(
            "tank",
            () -> new BlockEntityType<>(TankBlockEntity::new, ModBlocks.TANK.get())
        );

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VacuumHopperBlockEntity>> VACUUM_HOPPER =
        BLOCK_ENTITIES.register(
            "vacuum_hopper",
            () -> new BlockEntityType<>(VacuumHopperBlockEntity::new, ModBlocks.VACUUM_HOPPER.get())
        );

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<XpShowerBlockEntity>> XP_SHOWER =
        BLOCK_ENTITIES.register(
            "xp_shower",
            () -> new BlockEntityType<>(XpShowerBlockEntity::new, ModBlocks.XP_SHOWER.get())
        );

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GraveBlockEntity>> GRAVE =
        BLOCK_ENTITIES.register(
            "grave",
            () -> new BlockEntityType<>(GraveBlockEntity::new, ModBlocks.GRAVE.get())
        );

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GuideBlockEntity>> GUIDE =
        BLOCK_ENTITIES.register("guide", () -> new BlockEntityType<>(
            GuideBlockEntity::new, ModBlocks.GUIDE.get(), ModBlocks.ENHANCED_GUIDE.get()));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CanvasBlockEntity>> CANVAS =
        BLOCK_ENTITIES.register("canvas", () -> new BlockEntityType<>(CanvasBlockEntity::new, ModBlocks.CANVAS.get()));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PaintMixerBlockEntity>> PAINT_MIXER =
        BLOCK_ENTITIES.register("paint_mixer", () -> new BlockEntityType<>(PaintMixerBlockEntity::new, ModBlocks.PAINT_MIXER.get()));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SkyBlockEntity>> SKY_BLOCK =
        BLOCK_ENTITIES.register("sky_block", () -> new BlockEntityType<>(
            SkyBlockEntity::new, ModBlocks.SKY_BLOCK.get(), ModBlocks.INVERTED_SKY_BLOCK.get()));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrophyBlockEntity>> TROPHY =
        BLOCK_ENTITIES.register("trophy", () -> new BlockEntityType<>(TrophyBlockEntity::new, ModBlocks.TROPHY.get()));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<XpBottlerBlockEntity>> XP_BOTTLER =
        BLOCK_ENTITIES.register("xp_bottler", () -> new BlockEntityType<>(XpBottlerBlockEntity::new, ModBlocks.XP_BOTTLER.get()));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AutoAnvilBlockEntity>> AUTO_ANVIL =
        BLOCK_ENTITIES.register("auto_anvil", () -> new BlockEntityType<>(AutoAnvilBlockEntity::new, ModBlocks.AUTO_ANVIL.get()));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AutoEnchantmentTableBlockEntity>> AUTO_ENCHANTMENT_TABLE =
        BLOCK_ENTITIES.register("auto_enchantment_table", () -> new BlockEntityType<>(AutoEnchantmentTableBlockEntity::new, ModBlocks.AUTO_ENCHANTMENT_TABLE.get()));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SprinklerBlockEntity>> SPRINKLER =
        BLOCK_ENTITIES.register("sprinkler", () -> new BlockEntityType<>(SprinklerBlockEntity::new, ModBlocks.SPRINKLER.get()));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlockPlacerBlockEntity>> BLOCK_PLACER =
        BLOCK_ENTITIES.register("block_placer", () -> new BlockEntityType<>(BlockPlacerBlockEntity::new, ModBlocks.BLOCK_PLACER.get()));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ItemCannonBlockEntity>> ITEM_CANNON =
        BLOCK_ENTITIES.register("item_cannon", () -> new BlockEntityType<>(ItemCannonBlockEntity::new, ModBlocks.ITEM_CANNON.get()));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BigButtonBlockEntity>> BIG_BUTTON =
        BLOCK_ENTITIES.register("big_button", () -> new BlockEntityType<>(BigButtonBlockEntity::new, ModBlocks.BIG_BUTTON.get()));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ProjectorBlockEntity>> PROJECTOR =
        BLOCK_ENTITIES.register("projector", () -> new BlockEntityType<>(ProjectorBlockEntity::new, ModBlocks.PROJECTOR.get()));

    private ModBlockEntities() {}

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
