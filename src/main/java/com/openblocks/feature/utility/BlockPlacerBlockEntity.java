package com.openblocks.feature.utility;

import net.minecraft.world.level.storage.ValueInput;

import net.minecraft.world.level.storage.ValueOutput;

import com.openblocks.core.registry.ModBlockEntities;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Block entity for {@link BlockPlacerBlock} backed by a 9-slot {@link SimpleContainer} and {@link ContainerStorage}.
 */
public class BlockPlacerBlockEntity extends BlockEntity {
    public static final int SLOT_COUNT = 9;

    private final SimpleContainer inventory = new SimpleContainer(SLOT_COUNT) {
        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return stack.getItem() instanceof BlockItem;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            BlockPlacerBlockEntity.this.setChanged();
        }
    };

    private final ContainerStorage itemStorage = ContainerStorage.of(this.inventory, null);

    public BlockPlacerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BLOCK_PLACER, pos, state);
    }

    public SimpleContainer getInventory() {
        return this.inventory;
    }

    public ContainerStorage getItemStorage(@Nullable Direction side) {
        return this.itemStorage;
    }

    public boolean tryPlaceFrontBlock(Direction facing) {
        if (this.level == null || this.level.isClientSide()) {
            return false;
        }
        BlockPos targetPos = this.worldPosition.relative(facing);
        if (!this.level.isLoaded(targetPos) || !this.level.getBlockState(targetPos).canBeReplaced()) {
            return false;
        }

        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack stack = this.inventory.getItem(i);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem) {
                ItemStack single = stack.copyWithCount(1);
                InteractionResult result = blockItem.place(
                    new DirectionalPlaceContext(this.level, targetPos, facing, single, facing.getOpposite())
                );
                if (result.consumesAction()) {
                    this.inventory.removeItem(i, 1);
                    setChanged();
                    return true;
                }
            }
        }
        return false;
    }

    public void dropContents(Level lvl, BlockPos pos) {
        Containers.dropContents(lvl, pos, this.inventory);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.inventory.getItems());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.inventory.clearContent();
        ContainerHelper.loadAllItems(input, this.inventory.getItems());
    }
}
