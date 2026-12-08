package com.openblocks.feature.utility;

import com.openblocks.core.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BigButtonBlockEntity extends BlockEntity {
    private static final int[] PULSE_PRESETS = {20, 40, 60, 100, 200};
    private static final String TAG_PULSE_TICKS = "PulseTicks";

    private int pulseTicks = 20;

    public BigButtonBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BIG_BUTTON.get(), pos, state);
    }

    public int getPulseTicks() {
        return pulseTicks;
    }

    public int cyclePulseTicks() {
        for (int i = 0; i < PULSE_PRESETS.length; i++) {
            if (PULSE_PRESETS[i] == pulseTicks) {
                pulseTicks = PULSE_PRESETS[(i + 1) % PULSE_PRESETS.length];
                setChanged();
                return pulseTicks;
            }
        }
        pulseTicks = PULSE_PRESETS[0];
        setChanged();
        return pulseTicks;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(TAG_PULSE_TICKS, pulseTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TAG_PULSE_TICKS)) {
            pulseTicks = Math.clamp(tag.getInt(TAG_PULSE_TICKS), 10, 400);
        }
    }
}
