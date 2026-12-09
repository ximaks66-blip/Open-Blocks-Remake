package com.openblocks.feature.paint;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.Nullable;

/**
 * Paintable Canvas block storing per-face RGB colors in {@link CanvasBlockEntity}.
 */
public class CanvasBlock extends Block implements EntityBlock {
    public CanvasBlock() {
        super(com.openblocks.core.registry.ModBlocks.blockProperties("canvas")
            .mapColor(MapColor.WOOL)
            .strength(0.5F)
            .sound(SoundType.WOOL));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CanvasBlockEntity(pos, state);
    }
}
