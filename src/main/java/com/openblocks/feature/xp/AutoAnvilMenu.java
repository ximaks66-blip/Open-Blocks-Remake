package com.openblocks.feature.xp;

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
 * Container menu for {@link AutoAnvilBlockEntity}.
 */
public class AutoAnvilMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final ContainerData data;

    public AutoAnvilMenu(int containerId, Inventory playerInventory, BlockPos pos) {
        this(
            containerId,
            playerInventory,
            pos,
            new SimpleContainer(AutoAnvilBlockEntity.SLOT_COUNT),
            new SimpleContainerData(3),
            ContainerLevelAccess.NULL
        );
    }

    public AutoAnvilMenu(int containerId, Inventory playerInventory, AutoAnvilBlockEntity blockEntity) {
        this(
            containerId,
            playerInventory,
            blockEntity.getBlockPos(),
            blockEntity.getInventory(),
            blockEntity.getDataAccess(),
            ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
        );
    }

    private AutoAnvilMenu(
        int containerId,
        Inventory playerInventory,
        BlockPos pos,
        Container inventory,
        ContainerData data,
        ContainerLevelAccess access
    ) {
        super(ModMenus.AUTO_ANVIL, containerId);
        checkContainerSize(inventory, AutoAnvilBlockEntity.SLOT_COUNT);
        this.access = access;
        this.data = data;

        addSlot(new Slot(inventory, AutoAnvilBlockEntity.SLOT_LEFT, 44, 35));
        addSlot(new Slot(inventory, AutoAnvilBlockEntity.SLOT_RIGHT, 76, 35));
        addSlot(new Slot(inventory, AutoAnvilBlockEntity.SLOT_OUTPUT, 134, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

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

    public int getXpFluidAmount() {
        return this.data.get(0);
    }

    public int getXpFluidCapacity() {
        return Math.max(1, this.data.get(1));
    }

    public int getRequiredMb() {
        return this.data.get(2);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < AutoAnvilBlockEntity.SLOT_COUNT) {
            if (!moveItemStackTo(stack, AutoAnvilBlockEntity.SLOT_COUNT, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, AutoAnvilBlockEntity.SLOT_OUTPUT, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.AUTO_ANVIL);
    }
}
