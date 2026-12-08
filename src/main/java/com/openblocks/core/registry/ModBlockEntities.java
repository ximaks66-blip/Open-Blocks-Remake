package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.beartrap.BearTrapBlockEntity;
import com.openblocks.feature.fan.FanBlockEntity;
import com.openblocks.feature.grave.GraveBlockEntity;
import com.openblocks.feature.guide.GuideBlockEntity;
import com.openblocks.feature.paint.CanvasBlockEntity;
import com.openblocks.feature.paint.PaintMixerBlockEntity;
import com.openblocks.feature.skyblock.SkyBlockEntity;
import com.openblocks.feature.tank.TankBlockEntity;
import com.openblocks.feature.trophy.TrophyBlockEntity;
import com.openblocks.feature.vacuum.VacuumHopperBlockEntity;
import com.openblocks.feature.xp.XpShowerBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Central {@link BlockEntityType} and Fabric Transfer API storage registry for OpenBlocks Modern (Fabric 1.21.1).
 */
public final class ModBlockEntities {
    public static final BlockEntityType<FanBlockEntity> FAN =
        register("fan", FanBlockEntity::new, ModBlocks.FAN);

    public static final BlockEntityType<BearTrapBlockEntity> BEAR_TRAP =
        register("bear_trap", BearTrapBlockEntity::new, ModBlocks.BEAR_TRAP);

    public static final BlockEntityType<TankBlockEntity> TANK =
        register("tank", TankBlockEntity::new, ModBlocks.TANK);

    public static final BlockEntityType<VacuumHopperBlockEntity> VACUUM_HOPPER =
        register("vacuum_hopper", VacuumHopperBlockEntity::new, ModBlocks.VACUUM_HOPPER);

    public static final BlockEntityType<XpShowerBlockEntity> XP_SHOWER =
        register("xp_shower", XpShowerBlockEntity::new, ModBlocks.XP_SHOWER);

    public static final BlockEntityType<GraveBlockEntity> GRAVE =
        register("grave", GraveBlockEntity::new, ModBlocks.GRAVE);

    public static final BlockEntityType<GuideBlockEntity> GUIDE =
        register("guide", GuideBlockEntity::new, ModBlocks.BUILDING_GUIDE, ModBlocks.ENHANCED_BUILDING_GUIDE);

    public static final BlockEntityType<CanvasBlockEntity> CANVAS =
        register("canvas", CanvasBlockEntity::new, ModBlocks.CANVAS);

    public static final BlockEntityType<PaintMixerBlockEntity> PAINT_MIXER =
        register("paint_mixer", PaintMixerBlockEntity::new, ModBlocks.PAINT_MIXER);

    public static final BlockEntityType<SkyBlockEntity> SKY_BLOCK =
        register("sky_block", SkyBlockEntity::new, ModBlocks.SKY_BLOCK, ModBlocks.INVERTED_SKY_BLOCK);

    public static final BlockEntityType<TrophyBlockEntity> TROPHY =
        register("trophy", TrophyBlockEntity::new, ModBlocks.TROPHY);

    private ModBlockEntities() {}

    private static <T extends BlockEntity> BlockEntityType<T> register(
        String name,
        BlockEntityType.BlockEntitySupplier<T> factory,
        Block... blocks
    ) {
        return Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            OpenBlocks.id(name),
            BlockEntityType.Builder.of(factory, blocks).build(null)
        );
    }

    public static void init() {
        FluidStorage.SIDED.registerForBlockEntity((tank, side) -> tank.getFluidStorage(), TANK);
        ItemStorage.SIDED.registerForBlockEntity((hopper, side) -> hopper.getItemStorage(), VACUUM_HOPPER);
        FluidStorage.SIDED.registerForBlockEntity((hopper, side) -> hopper.getFluidStorage(), VACUUM_HOPPER);
        ItemStorage.SIDED.registerForBlockEntity(PaintMixerBlockEntity::getItemStorage, PAINT_MIXER);
        FluidStorage.SIDED.registerForBlockEntity(PaintMixerBlockEntity::getFluidStorage, PAINT_MIXER);
    }
}
