package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.beartrap.BearTrapBlockEntity;
import com.openblocks.feature.fan.FanBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Central {@link BlockEntityType} registry for OpenBlocks Modern (Fabric 1.21.1).
 */
public final class ModBlockEntities {
    public static final BlockEntityType<FanBlockEntity> FAN =
        register("fan", FanBlockEntity::new, ModBlocks.FAN);

    public static final BlockEntityType<BearTrapBlockEntity> BEAR_TRAP =
        register("bear_trap", BearTrapBlockEntity::new, ModBlocks.BEAR_TRAP);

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

    public static void init() {}
}
