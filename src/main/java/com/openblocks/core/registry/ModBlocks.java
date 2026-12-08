package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.beartrap.BearTrapBlock;
import com.openblocks.feature.elevator.ElevatorBlock;
import com.openblocks.feature.fan.FanBlock;
import com.openblocks.feature.grave.GraveBlock;
import com.openblocks.feature.guide.GuideBlock;
import com.openblocks.feature.paint.CanvasBlock;
import com.openblocks.feature.paint.PaintMixerBlock;
import com.openblocks.feature.skyblock.SkyBlock;
import com.openblocks.feature.sponge.SpongeBlock;
import com.openblocks.feature.tank.TankBlock;
import com.openblocks.feature.trophy.TrophyBlock;
import com.openblocks.feature.vacuum.VacuumHopperBlock;
import com.openblocks.feature.xp.XpDrainBlock;
import com.openblocks.feature.xp.XpShowerBlock;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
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
            new LiquidBlock(ModFluids.LIQUID_XP_STILL, BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).lightLevel(s -> 10))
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
    }

    private ModBlocks() {}

    private static <T extends Block> T register(String name, T block) {
        return Registry.register(BuiltInRegistries.BLOCK, OpenBlocks.id(name), block);
    }

    public static void init() {}
}
