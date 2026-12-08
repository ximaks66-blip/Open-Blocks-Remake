package com.openblocks.feature.elevator;
import com.openblocks.core.util.OpenBlocksBlockProperties;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;

/**
 * Colored Elevator block. All 16 variants share the {@code openblocks:elevators} tag.
 */
public class ElevatorBlock extends Block {
    private final DyeColor color;

    public ElevatorBlock(DyeColor color) {
        super(OpenBlocksBlockProperties.of()
            .mapColor(color)
            .strength(0.8F)
            .sound(SoundType.WOOL));
        this.color = color;
    }

    public DyeColor getColor() {
        return this.color;
    }
}
