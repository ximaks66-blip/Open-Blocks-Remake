package com.openblocks.gametest;

import java.lang.reflect.Method;
import net.fabricmc.fabric.api.gametest.v1.CustomTestMethodInvoker;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Instantiates each non-static Fabric 26.1 GameTest method on its test class. */
public abstract class GameTestBase implements CustomTestMethodInvoker {
    protected static boolean startSleepingInVirtualBed(ServerPlayer player, ServerLevel level, BlockPos pos) {
        BlockState bedState = Blocks.BED.pick(DyeColor.WHITE).defaultBlockState();
        AbstractBedBlock bed = (AbstractBedBlock) bedState.getBlock();
        return player.startSleepInBed(bed, bedState, bed.getBedRule(level, pos), pos).left().isEmpty();
    }

    @Override
    public final void invokeTestMethod(GameTestHelper helper, Method method) throws ReflectiveOperationException {
        method.invoke(this, helper);
    }
}
