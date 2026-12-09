package com.openblocks.feature.utility;

import net.minecraft.world.level.storage.ValueInput;

import net.minecraft.world.level.storage.ValueOutput;

import com.openblocks.core.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Stores configurable redstone pulse duration for {@link BigButtonBlock}.
 */
public class BigButtonBlockEntity extends BlockEntity {
    private static final int[] PULSE_PRESETS = {20, 40, 60, 100, 200};
    private static final String TAG_PULSE_TICKS = "PulseTicks";

    private int pulseTicks = 20;

    public BigButtonBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BIG_BUTTON, pos, state);
    }

    public int getPulseTicks() {
        return this.pulseTicks;
    }

    public int cyclePulseTicks() {
        for (int i = 0; i < PULSE_PRESETS.length; i++) {
            if (PULSE_PRESETS[i] == this.pulseTicks) {
                this.pulseTicks = PULSE_PRESETS[(i + 1) % PULSE_PRESETS.length];
                setChanged();
                return this.pulseTicks;
            }
        }
        this.pulseTicks = PULSE_PRESETS[0];
        setChanged();
        return this.pulseTicks;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt(TAG_PULSE_TICKS, this.pulseTicks);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.pulseTicks = Math.clamp(input.getIntOr(TAG_PULSE_TICKS, PULSE_PRESETS[0]), 10, 400);
    }
}
