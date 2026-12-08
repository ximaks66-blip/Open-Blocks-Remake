package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.core.util.OpenBlocksBlockProperties;
import com.openblocks.feature.beartrap.BearTrapBlock;
import com.openblocks.feature.elevator.ElevatorBlock;
import com.openblocks.feature.fan.FanBlock;
import com.openblocks.feature.grave.GraveBlock;
import com.openblocks.feature.guide.GuideBlock;
import com.openblocks.feature.paint.CanvasBlock;
import com.openblocks.feature.paint.PaintMixerBlock;
import com.openblocks.feature.skyblock.SkyBlock;
import com.openblocks.feature.trophy.TrophyBlock;
import com.openblocks.feature.sponge.SpongeBlock;
import com.openblocks.feature.tank.TankBlock;
import com.openblocks.feature.vacuum.VacuumHopperBlock;
import com.openblocks.feature.xp.XpDrainBlock;
import com.openblocks.feature.xp.XpShowerBlock;
import com.openblocks.feature.xp.AutoAnvilBlock;
import com.openblocks.feature.xp.AutoEnchantmentTableBlock;
import com.openblocks.feature.xp.XpBottlerBlock;
import com.openblocks.feature.utility.BigButtonBlock;
import com.openblocks.feature.utility.BlockBreakerBlock;
import com.openblocks.feature.utility.BlockPlacerBlock;
import com.openblocks.feature.utility.HealBlock;
import com.openblocks.feature.utility.ItemCannonBlock;
import com.openblocks.feature.utility.PathBlock;
import com.openblocks.feature.utility.RopeLadderBlock;
import com.openblocks.feature.utility.SlimalizerBlock;
import com.openblocks.feature.utility.SprinklerBlock;
import com.openblocks.feature.utility.TargetBlock;
import com.openblocks.feature.gadgets.ProjectorBlock;
import java.util.Collections;
import java.util.function.Supplier;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(OpenBlocks.MOD_ID);

    public static final Map<DyeColor, DeferredBlock<ElevatorBlock>> ELEVATORS;

    static {
        Map<DyeColor, DeferredBlock<ElevatorBlock>> elevators = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            elevators.put(
                color,
                registerBlock(color.getName() + "_elevator", () -> new ElevatorBlock(color))
            );
        }
        ELEVATORS = Collections.unmodifiableMap(elevators);
    }

    public static final DeferredBlock<SpongeBlock> SPONGE = registerBlock("sponge", SpongeBlock::new);
    public static final DeferredBlock<FanBlock> FAN = registerBlock("fan", FanBlock::new);
    public static final DeferredBlock<BearTrapBlock> BEAR_TRAP = registerBlock("bear_trap", BearTrapBlock::new);

    public static final DeferredBlock<LiquidBlock> LIQUID_XP = registerBlock(
        "liquid_xp",
        () -> new LiquidBlock(
            ModFluids.LIQUID_XP_SOURCE.get(),
            OpenBlocksBlockProperties.ofFullCopy(Blocks.WATER).lightLevel(state -> 10).noLootTable()
        )
    );
    public static final DeferredBlock<TankBlock> TANK = registerBlock("tank", TankBlock::new);
    public static final DeferredBlock<VacuumHopperBlock> VACUUM_HOPPER =
        registerBlock("vacuum_hopper", VacuumHopperBlock::new);
    public static final DeferredBlock<XpDrainBlock> XP_DRAIN = registerBlock("xp_drain", XpDrainBlock::new);
    public static final DeferredBlock<XpShowerBlock> XP_SHOWER = registerBlock("xp_shower", XpShowerBlock::new);

    public static final DeferredBlock<GraveBlock> GRAVE = registerBlock("grave", GraveBlock::new);

    public static final DeferredBlock<GuideBlock> GUIDE = registerBlock("guide", () -> new GuideBlock(false));
    public static final DeferredBlock<GuideBlock> ENHANCED_GUIDE = registerBlock("enhanced_guide", () -> new GuideBlock(true));
    public static final DeferredBlock<CanvasBlock> CANVAS = registerBlock("canvas", CanvasBlock::new);
    public static final DeferredBlock<PaintMixerBlock> PAINT_MIXER = registerBlock("paint_mixer", PaintMixerBlock::new);
    public static final DeferredBlock<SkyBlock> SKY_BLOCK = registerBlock("sky_block", () -> new SkyBlock(false));
    public static final DeferredBlock<SkyBlock> INVERTED_SKY_BLOCK = registerBlock("inverted_sky_block", () -> new SkyBlock(true));
    public static final DeferredBlock<TrophyBlock> TROPHY = registerBlock("trophy", TrophyBlock::new);

    public static final DeferredBlock<XpBottlerBlock> XP_BOTTLER = registerBlock("xp_bottler", XpBottlerBlock::new);
    public static final DeferredBlock<AutoAnvilBlock> AUTO_ANVIL = registerBlock("auto_anvil", AutoAnvilBlock::new);
    public static final DeferredBlock<AutoEnchantmentTableBlock> AUTO_ENCHANTMENT_TABLE =
            registerBlock("auto_enchantment_table", AutoEnchantmentTableBlock::new);
    public static final DeferredBlock<SprinklerBlock> SPRINKLER = registerBlock("sprinkler", SprinklerBlock::new);
    public static final DeferredBlock<BlockBreakerBlock> BLOCK_BREAKER = registerBlock("block_breaker", BlockBreakerBlock::new);
    public static final DeferredBlock<BlockPlacerBlock> BLOCK_PLACER = registerBlock("block_placer", BlockPlacerBlock::new);
    public static final DeferredBlock<ItemCannonBlock> ITEM_CANNON = registerBlock("item_cannon", ItemCannonBlock::new);
    public static final DeferredBlock<BigButtonBlock> BIG_BUTTON = registerBlock("big_button", BigButtonBlock::new);
    public static final DeferredBlock<TargetBlock> TARGET = registerBlock("target", TargetBlock::new);
    public static final DeferredBlock<PathBlock> PATH = registerBlock("path", PathBlock::new);
    public static final DeferredBlock<RopeLadderBlock> ROPE_LADDER = registerBlock("rope_ladder", RopeLadderBlock::new);
    public static final DeferredBlock<SlimalizerBlock> SLIMALIZER = registerBlock("slimalizer", SlimalizerBlock::new);
    public static final DeferredBlock<HealBlock> HEAL_BLOCK = registerBlock("heal_block", HealBlock::new);
    public static final DeferredBlock<ProjectorBlock> PROJECTOR = registerBlock("projector", ProjectorBlock::new);

    private static <T extends net.minecraft.world.level.block.Block> DeferredBlock<T> registerBlock(String name, Supplier<T> factory) {
        return BLOCKS.register(name, id -> OpenBlocksBlockProperties.create(id, factory));
    }
    private ModBlocks() {}

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
