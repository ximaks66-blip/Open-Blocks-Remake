package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.beartrap.BearTrapBlockEntity;
import com.openblocks.feature.fan.FanBlockEntity;
import com.openblocks.feature.gadgets.ProjectorBlockEntity;
import com.openblocks.feature.grave.GraveBlockEntity;
import com.openblocks.feature.guide.GuideBlockEntity;
import com.openblocks.feature.paint.CanvasBlockEntity;
import com.openblocks.feature.paint.PaintMixerBlockEntity;
import com.openblocks.feature.skyblock.SkyBlockEntity;
import com.openblocks.feature.tank.TankBlockEntity;
import com.openblocks.feature.trophy.TrophyBlockEntity;
import com.openblocks.feature.utility.BigButtonBlockEntity;
import com.openblocks.feature.utility.BlockPlacerBlockEntity;
import com.openblocks.feature.utility.ItemCannonBlockEntity;
import com.openblocks.feature.utility.SprinklerBlockEntity;
import com.openblocks.feature.vacuum.VacuumHopperBlockEntity;
import com.openblocks.feature.xp.AutoAnvilBlockEntity;
import com.openblocks.feature.xp.AutoEnchantmentTableBlockEntity;
import com.openblocks.feature.xp.XpBottlerBlockEntity;
import com.openblocks.feature.xp.XpShowerBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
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

    public static final BlockEntityType<XpBottlerBlockEntity> XP_BOTTLER =
        register("xp_bottler", XpBottlerBlockEntity::new, ModBlocks.XP_BOTTLER);

    public static final BlockEntityType<AutoAnvilBlockEntity> AUTO_ANVIL =
        register("auto_anvil", AutoAnvilBlockEntity::new, ModBlocks.AUTO_ANVIL);

    public static final BlockEntityType<AutoEnchantmentTableBlockEntity> AUTO_ENCHANTMENT_TABLE =
        register("auto_enchantment_table", AutoEnchantmentTableBlockEntity::new, ModBlocks.AUTO_ENCHANTMENT_TABLE);

    public static final BlockEntityType<SprinklerBlockEntity> SPRINKLER =
        register("sprinkler", SprinklerBlockEntity::new, ModBlocks.SPRINKLER);

    public static final BlockEntityType<BlockPlacerBlockEntity> BLOCK_PLACER =
        register("block_placer", BlockPlacerBlockEntity::new, ModBlocks.BLOCK_PLACER);

    public static final BlockEntityType<ItemCannonBlockEntity> ITEM_CANNON =
        register("item_cannon", ItemCannonBlockEntity::new, ModBlocks.ITEM_CANNON);

    public static final BlockEntityType<BigButtonBlockEntity> BIG_BUTTON =
        register("big_button", BigButtonBlockEntity::new, ModBlocks.BIG_BUTTON);

    public static final BlockEntityType<ProjectorBlockEntity> PROJECTOR =
        register("projector", ProjectorBlockEntity::new, ModBlocks.PROJECTOR);

    private ModBlockEntities() {}

    private static <T extends BlockEntity> BlockEntityType<T> register(
        String name,
        FabricBlockEntityTypeBuilder.Factory<T> factory,
        Block... blocks
    ) {
        BlockEntityType<T> type = FabricBlockEntityTypeBuilder.<T>create(factory, blocks).build();
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, OpenBlocks.id(name), type);
    }

    public static void init() {
        FluidStorage.SIDED.registerForBlockEntity((tank, side) -> tank.getFluidStorage(), TANK);
        ItemStorage.SIDED.registerForBlockEntity((hopper, side) -> hopper.getItemStorage(), VACUUM_HOPPER);
        FluidStorage.SIDED.registerForBlockEntity((hopper, side) -> hopper.getFluidStorage(), VACUUM_HOPPER);
        ItemStorage.SIDED.registerForBlockEntity(PaintMixerBlockEntity::getItemStorage, PAINT_MIXER);
        FluidStorage.SIDED.registerForBlockEntity(PaintMixerBlockEntity::getFluidStorage, PAINT_MIXER);
        ItemStorage.SIDED.registerForBlockEntity(XpBottlerBlockEntity::getItemStorage, XP_BOTTLER);
        FluidStorage.SIDED.registerForBlockEntity(XpBottlerBlockEntity::getFluidStorage, XP_BOTTLER);
        ItemStorage.SIDED.registerForBlockEntity(AutoAnvilBlockEntity::getItemStorage, AUTO_ANVIL);
        FluidStorage.SIDED.registerForBlockEntity(AutoAnvilBlockEntity::getFluidStorage, AUTO_ANVIL);
        ItemStorage.SIDED.registerForBlockEntity(AutoEnchantmentTableBlockEntity::getItemStorage, AUTO_ENCHANTMENT_TABLE);
        FluidStorage.SIDED.registerForBlockEntity(AutoEnchantmentTableBlockEntity::getFluidStorage, AUTO_ENCHANTMENT_TABLE);
        ItemStorage.SIDED.registerForBlockEntity(SprinklerBlockEntity::getItemStorage, SPRINKLER);
        FluidStorage.SIDED.registerForBlockEntity(SprinklerBlockEntity::getFluidStorage, SPRINKLER);
        ItemStorage.SIDED.registerForBlockEntity(BlockPlacerBlockEntity::getItemStorage, BLOCK_PLACER);
        ItemStorage.SIDED.registerForBlockEntity(ItemCannonBlockEntity::getItemStorage, ITEM_CANNON);
    }
}
