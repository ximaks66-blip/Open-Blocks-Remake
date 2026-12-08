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
import com.openblocks.feature.trophy.TrophyBlock;
import com.openblocks.feature.sponge.SpongeBlock;
import com.openblocks.feature.tank.TankBlock;
import com.openblocks.feature.vacuum.VacuumHopperBlock;
import com.openblocks.feature.xp.XpDrainBlock;
import com.openblocks.feature.xp.XpShowerBlock;
import java.util.Collections;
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
                BLOCKS.register(color.getName() + "_elevator", () -> new ElevatorBlock(color))
            );
        }
        ELEVATORS = Collections.unmodifiableMap(elevators);
    }

    public static final DeferredBlock<SpongeBlock> SPONGE = BLOCKS.register("sponge", SpongeBlock::new);
    public static final DeferredBlock<FanBlock> FAN = BLOCKS.register("fan", FanBlock::new);
    public static final DeferredBlock<BearTrapBlock> BEAR_TRAP = BLOCKS.register("bear_trap", BearTrapBlock::new);

    public static final DeferredBlock<LiquidBlock> LIQUID_XP = BLOCKS.register(
        "liquid_xp",
        () -> new LiquidBlock(
            ModFluids.LIQUID_XP_SOURCE.get(),
            BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).lightLevel(state -> 10).noLootTable()
        )
    );
    public static final DeferredBlock<TankBlock> TANK = BLOCKS.register("tank", TankBlock::new);
    public static final DeferredBlock<VacuumHopperBlock> VACUUM_HOPPER =
        BLOCKS.register("vacuum_hopper", VacuumHopperBlock::new);
    public static final DeferredBlock<XpDrainBlock> XP_DRAIN = BLOCKS.register("xp_drain", XpDrainBlock::new);
    public static final DeferredBlock<XpShowerBlock> XP_SHOWER = BLOCKS.register("xp_shower", XpShowerBlock::new);

    public static final DeferredBlock<GraveBlock> GRAVE = BLOCKS.register("grave", GraveBlock::new);

    public static final DeferredBlock<GuideBlock> GUIDE = BLOCKS.register("guide", () -> new GuideBlock(false));
    public static final DeferredBlock<GuideBlock> ENHANCED_GUIDE = BLOCKS.register("enhanced_guide", () -> new GuideBlock(true));
    public static final DeferredBlock<CanvasBlock> CANVAS = BLOCKS.register("canvas", CanvasBlock::new);
    public static final DeferredBlock<PaintMixerBlock> PAINT_MIXER = BLOCKS.register("paint_mixer", PaintMixerBlock::new);
    public static final DeferredBlock<SkyBlock> SKY_BLOCK = BLOCKS.register("sky_block", () -> new SkyBlock(false));
    public static final DeferredBlock<SkyBlock> INVERTED_SKY_BLOCK = BLOCKS.register("inverted_sky_block", () -> new SkyBlock(true));
    public static final DeferredBlock<TrophyBlock> TROPHY = BLOCKS.register("trophy", TrophyBlock::new);

    private ModBlocks() {}

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
