package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.beartrap.BearTrapBlock;
import com.openblocks.feature.elevator.ElevatorBlock;
import com.openblocks.feature.fan.FanBlock;
import com.openblocks.feature.gadgets.ProjectorBlock;
import com.openblocks.feature.grave.GraveBlock;
import com.openblocks.feature.guide.GuideBlock;
import com.openblocks.feature.paint.CanvasBlock;
import com.openblocks.feature.paint.PaintMixerBlock;
import com.openblocks.feature.skyblock.SkyBlock;
import com.openblocks.feature.sponge.SpongeBlock;
import com.openblocks.feature.tank.TankBlock;
import com.openblocks.feature.trophy.TrophyBlock;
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
import com.openblocks.feature.vacuum.VacuumHopperBlock;
import com.openblocks.feature.xp.AutoAnvilBlock;
import com.openblocks.feature.xp.AutoEnchantmentTableBlock;
import com.openblocks.feature.xp.XpBottlerBlock;
import com.openblocks.feature.xp.XpDrainBlock;
import com.openblocks.feature.xp.XpShowerBlock;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Central block registry for OpenBlocks Modern (Fabric 1.21.1).
 */
public final class ModBlocks {
    public static final Map<DyeColor, ElevatorBlock> ELEVATORS;
    public static final SpongeBlock SPONGE;
    public static final FanBlock FAN;
    public static final BearTrapBlock BEAR_TRAP;

    public static final LiquidBlock LIQUID_XP;
    public static final TankBlock TANK;
    public static final VacuumHopperBlock VACUUM_HOPPER;
    public static final XpDrainBlock XP_DRAIN;
    public static final XpShowerBlock XP_SHOWER;

    public static final GraveBlock GRAVE;

    public static final GuideBlock BUILDING_GUIDE;
    public static final GuideBlock ENHANCED_BUILDING_GUIDE;
    public static final CanvasBlock CANVAS;
    public static final PaintMixerBlock PAINT_MIXER;
    public static final SkyBlock SKY_BLOCK;
    public static final SkyBlock INVERTED_SKY_BLOCK;
    public static final TrophyBlock TROPHY;

    public static final XpBottlerBlock XP_BOTTLER;
    public static final AutoAnvilBlock AUTO_ANVIL;
    public static final AutoEnchantmentTableBlock AUTO_ENCHANTMENT_TABLE;
    public static final SprinklerBlock SPRINKLER;
    public static final BlockBreakerBlock BLOCK_BREAKER;
    public static final BlockPlacerBlock BLOCK_PLACER;
    public static final ItemCannonBlock ITEM_CANNON;
    public static final BigButtonBlock BIG_BUTTON;
    public static final TargetBlock TARGET;
    public static final PathBlock PATH;
    public static final RopeLadderBlock ROPE_LADDER;
    public static final SlimalizerBlock SLIMALIZER;
    public static final HealBlock HEAL_BLOCK;
    public static final ProjectorBlock PROJECTOR;

    static {
        EnumMap<DyeColor, ElevatorBlock> elevators = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            elevators.put(color, register(color.getName() + "_elevator", new ElevatorBlock(color)));
        }
        ELEVATORS = Collections.unmodifiableMap(elevators);

        SPONGE = register("sponge", new SpongeBlock());
        FAN = register("fan", new FanBlock());
        BEAR_TRAP = register("bear_trap", new BearTrapBlock());

        LIQUID_XP = register(
            "liquid_xp",
            new LiquidBlock(ModFluids.LIQUID_XP_STILL, blockProperties("liquid_xp", BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)).lightLevel(s -> 10))
        );
        TANK = register("tank", new TankBlock());
        VACUUM_HOPPER = register("vacuum_hopper", new VacuumHopperBlock());
        XP_DRAIN = register("xp_drain", new XpDrainBlock());
        XP_SHOWER = register("xp_shower", new XpShowerBlock());

        GRAVE = register("grave", new GraveBlock());

        BUILDING_GUIDE = register("building_guide", new GuideBlock(false));
        ENHANCED_BUILDING_GUIDE = register("enhanced_building_guide", new GuideBlock(true));
        CANVAS = register("canvas", new CanvasBlock());
        PAINT_MIXER = register("paint_mixer", new PaintMixerBlock());
        SKY_BLOCK = register("sky_block", new SkyBlock(false));
        INVERTED_SKY_BLOCK = register("inverted_sky_block", new SkyBlock(true));
        TROPHY = register("trophy", new TrophyBlock());

        XP_BOTTLER = register("xp_bottler", new XpBottlerBlock());
        AUTO_ANVIL = register("auto_anvil", new AutoAnvilBlock());
        AUTO_ENCHANTMENT_TABLE = register("auto_enchantment_table", new AutoEnchantmentTableBlock());
        SPRINKLER = register("sprinkler", new SprinklerBlock());
        BLOCK_BREAKER = register("block_breaker", new BlockBreakerBlock());
        BLOCK_PLACER = register("block_placer", new BlockPlacerBlock());
        ITEM_CANNON = register("item_cannon", new ItemCannonBlock());
        BIG_BUTTON = register("big_button", new BigButtonBlock());
        TARGET = register("target", new TargetBlock());
        PATH = register("path", new PathBlock());
        ROPE_LADDER = register("rope_ladder", new RopeLadderBlock());
        SLIMALIZER = register("slimalizer", new SlimalizerBlock());
        HEAL_BLOCK = register("heal_block", new HealBlock());
        PROJECTOR = register("projector", new ProjectorBlock());
    }

    private ModBlocks() {}

    private static <T extends Block> T register(String name, T block) {
        return Registry.register(BuiltInRegistries.BLOCK, OpenBlocks.id(name), block);
    }

    /** Assigns the registry key before Block construction; Minecraft 26.1 requires it for drops and description IDs. */
    public static BlockBehaviour.Properties blockProperties(String name) {
        return blockProperties(name, BlockBehaviour.Properties.of());
    }

    public static BlockBehaviour.Properties blockProperties(String name, BlockBehaviour.Properties properties) {
        return properties.setId(ResourceKey.create(Registries.BLOCK, OpenBlocks.id(name)));
    }

    public static void init() {}
}
