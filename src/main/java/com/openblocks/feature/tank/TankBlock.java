package com.openblocks.feature.tank;
import com.openblocks.core.util.OpenBlocksBlockProperties;

import com.openblocks.Config;
import com.openblocks.core.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

/**
 * Glass fluid storage Tank that equalizes with adjacent tanks and persists fluid via item DataComponents.
 */
public class TankBlock extends Block implements EntityBlock {
    public TankBlock() {
        super(OpenBlocksBlockProperties.of()
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.5F)
            .sound(SoundType.GLASS)
            .noOcclusion()
            .isViewBlocking((state, level, pos, shape) -> false));
    }

    @Override
    protected InteractionResult useItemOn(
        ItemStack stack,
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        BlockHitResult hitResult
    ) {
        if (!Config.isFeatureEnabled("tank")) {
            return InteractionResult.PASS;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection(), transaction)) {
                transaction.commit();
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof TankBlockEntity tank) {
            tank.markNeedsEqualize();
        }
    }

    @Override
    protected void neighborChanged(
        BlockState state,
        Level level,
        BlockPos pos,
        Block neighborBlock,
        net.minecraft.world.level.redstone.Orientation orientation,
        boolean movedByPiston
    ) {
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof TankBlockEntity tank) {
            tank.markNeedsEqualize();
        }
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof TankBlockEntity tank) {
            FluidStack fluid = tank.getFluid();
            if (!fluid.isEmpty()) {
                return fluid.getFluidType().getLightLevel(fluid);
            }
        }
        return super.getLightEmission(state, level, pos);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        if (level.getBlockEntity(pos) instanceof TankBlockEntity tank) {
            int cap = tank.getCapacity();
            if (cap > 0 && tank.getFluidAmount() > 0) {
                return 1 + (int) Math.floor((14.0 * tank.getFluidAmount()) / cap);
            }
        }
        return 0;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TankBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
        Level level,
        BlockState state,
        BlockEntityType<T> type
    ) {
        if (level.isClientSide() || type != ModBlockEntities.TANK.get()) {
            return null;
        }
        return (lvl, pos, st, be) -> TankBlockEntity.serverTick(lvl, pos, st, (TankBlockEntity) be);
    }
}
