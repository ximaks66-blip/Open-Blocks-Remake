package com.openblocks.feature.utility;

import com.openblocks.core.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import com.openblocks.core.util.OpenBlocksItemStorage;

public class BlockPlacerBlockEntity extends BlockEntity {
    public static final int SLOT_COUNT = 9;
    private static final String TAG_INVENTORY = "Inventory";

    private final OpenBlocksItemStorage inventory = new OpenBlocksItemStorage(SLOT_COUNT) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getItem() instanceof BlockItem;
        }

        @Override
        protected void onStackContentsChanged(int slot) {
            setChanged();
        }
    };

    public BlockPlacerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BLOCK_PLACER.get(), pos, state);
    }

    public OpenBlocksItemStorage getInventory() {
        return inventory;
    }

    public boolean tryPlaceFrontBlock(Direction facing) {
        if (level == null || level.isClientSide()) {
            return false;
        }
        BlockPos targetPos = worldPosition.relative(facing);
        if (!level.isLoaded(targetPos) || !level.getBlockState(targetPos).canBeReplaced()) {
            return false;
        }

        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem) {
                ItemStack single = stack.copyWithCount(1);
                InteractionResult result = blockItem.place(
                        new DirectionalPlaceContext(level, targetPos, facing, single, facing.getOpposite()));
                if (result.consumesAction()) {
                    inventory.extractItem(i, 1, false);
                    setChanged();
                    return true;
                }
            }
        }
        return false;
    }

    public void dropContents(Level lvl, BlockPos pos) {
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(lvl, pos.getX(), pos.getY(), pos.getZ(), stack);
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putChild(TAG_INVENTORY, inventory);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.readChild(TAG_INVENTORY, inventory);
    }
}
