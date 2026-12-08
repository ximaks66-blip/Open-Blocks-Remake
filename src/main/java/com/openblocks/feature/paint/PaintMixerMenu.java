package com.openblocks.feature.paint;

import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Container menu for {@link PaintMixerBlockEntity}.
 */
public class PaintMixerMenu extends AbstractContainerMenu {
    private static final int MIXER_SLOTS = PaintMixerBlockEntity.SLOT_COUNT;

    private final BlockPos blockPos;
    private final ContainerLevelAccess levelAccess;
    private final ContainerData data;

    public PaintMixerMenu(int containerId, Inventory playerInventory, BlockPos pos) {
        this(
            containerId,
            playerInventory,
            pos,
            new SimpleContainer(MIXER_SLOTS),
            new SimpleContainerData(3),
            ContainerLevelAccess.NULL
        );
    }

    public PaintMixerMenu(int containerId, Inventory playerInventory, PaintMixerBlockEntity blockEntity) {
        this(
            containerId,
            playerInventory,
            blockEntity.getBlockPos(),
            blockEntity.getInventory(),
            blockEntity.getDataAccess(),
            ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
        );
    }

    private PaintMixerMenu(
        int containerId,
        Inventory playerInventory,
        BlockPos blockPos,
        Container mixerInventory,
        ContainerData data,
        ContainerLevelAccess levelAccess
    ) {
        super(ModMenus.PAINT_MIXER, containerId);
        checkContainerSize(mixerInventory, MIXER_SLOTS);
        this.blockPos = blockPos;
        this.levelAccess = levelAccess;
        this.data = data;

        // Paint Can + Milk Bucket
        addSlot(new FilteredSlot(mixerInventory, PaintMixerBlockEntity.SLOT_CAN, 134, 24));
        addSlot(new FilteredSlot(mixerInventory, PaintMixerBlockEntity.SLOT_MILK_BUCKET, 20, 48));

        // CMYK Dye slots
        addSlot(new FilteredSlot(mixerInventory, PaintMixerBlockEntity.SLOT_CYAN, 52, 20));
        addSlot(new FilteredSlot(mixerInventory, PaintMixerBlockEntity.SLOT_MAGENTA, 72, 20));
        addSlot(new FilteredSlot(mixerInventory, PaintMixerBlockEntity.SLOT_YELLOW, 92, 20));
        addSlot(new FilteredSlot(mixerInventory, PaintMixerBlockEntity.SLOT_BLACK, 112, 20));

        // Player inventory
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }

        addDataSlots(data);
    }

    public BlockPos getBlockPos() {
        return this.blockPos;
    }

    public int getMilkAmount() {
        return this.data.get(0);
    }

    public int getMilkCapacity() {
        return Math.max(1, this.data.get(1));
    }

    public int getPreviewColor() {
        return this.data.get(2);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();

        if (index < MIXER_SLOTS) {
            if (!moveItemStackTo(source, MIXER_SLOTS, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, 0, MIXER_SLOTS, false)) {
            return ItemStack.EMPTY;
        }

        if (source.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.levelAccess, player, ModBlocks.PAINT_MIXER);
    }

    private static final class FilteredSlot extends Slot {
        private final int slotIndex;

        private FilteredSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
            this.slotIndex = slot;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return PaintMixerBlockEntity.isItemValid(this.slotIndex, stack);
        }
    }
}
