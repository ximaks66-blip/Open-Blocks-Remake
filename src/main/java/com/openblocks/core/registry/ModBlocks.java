package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.beartrap.BearTrapBlock;
import com.openblocks.feature.elevator.ElevatorBlock;
import com.openblocks.feature.fan.FanBlock;
import com.openblocks.feature.grave.GraveBlock;
import com.openblocks.feature.sponge.SpongeBlock;
import com.openblocks.feature.tank.TankBlock;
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
    }

    private ModBlocks() {}

    private static <T extends Block> T register(String name, T block) {
        return Registry.register(BuiltInRegistries.BLOCK, OpenBlocks.id(name), block);
    }

    public static void init() {}
}
