package com.openblocks.feature.xp;

import com.openblocks.core.util.OpenBlocksInteractionResults;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModFluids;
import com.openblocks.core.registry.ModItems;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Auto Enchantment Table block enchanting items using nearby bookshelves and Liquid XP.
 */
public class AutoEnchantmentTableBlock extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0);

    public AutoEnchantmentTableBlock() {
        super(com.openblocks.core.registry.ModBlocks.blockProperties("auto_enchantment_table")
            .mapColor(MapColor.COLOR_RED)
            .strength(5.0F, 1200.0F)
            .sound(SoundType.STONE)
            .requiresCorrectToolForDrops());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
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
        if (!OpenBlocksConfig.isFeatureEnabled("auto_enchantment_table")) {
            return InteractionResult.PASS;
        }
        if (stack.is(ModItems.LIQUID_XP_BUCKET)
            && level.getBlockEntity(pos) instanceof AutoEnchantmentTableBlockEntity table) {
            if (!level.isClientSide()) {
                try (Transaction tx = Transaction.openOuter()) {
                    long inserted = table.getFluidStorage(hitResult.getDirection()).insert(
                        FluidVariant.of(ModFluids.LIQUID_XP_STILL),
                        FluidConstants.BUCKET,
                        tx
                    );
                    if (inserted == FluidConstants.BUCKET) {
                        tx.commit();
                        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                        level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                        return OpenBlocksInteractionResults.sidedSuccess(false);
                    }
                }
            }
            return OpenBlocksInteractionResults.sidedSuccess(level.isClientSide());
        }
        return InteractionResult.PASS;
    }

    @Override
    protected InteractionResult useWithoutItem(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        BlockHitResult hitResult
    ) {
        if (!OpenBlocksConfig.isFeatureEnabled("auto_enchantment_table")) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (level.getBlockEntity(pos) instanceof AutoEnchantmentTableBlockEntity table) {
            table.recomputeCosts();
            player.openMenu(table);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if (level.getBlockEntity(pos) instanceof AutoEnchantmentTableBlockEntity table) {
            table.dropContents(level, pos);
        }
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AutoEnchantmentTableBlockEntity(pos, state);
    }
}
