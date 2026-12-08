package com.openblocks.feature.skyblock;

import com.openblocks.core.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Marker {@link BlockEntity} for {@link SkyBlock} (no {@code BlockEntityTicker}).
 */
public class SkyBlockEntity extends BlockEntity {
    public SkyBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SKY_BLOCK, pos, state);
    }
}
