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
import net.minecraft.world.item.Items;

/**
 * Container menu for {@link XpBottlerBlockEntity}.
 */
public class XpBottlerMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final ContainerData data;

    public XpBottlerMenu(int containerId, Inventory playerInventory, BlockPos pos) {
        this(
            containerId,
            playerInventory,
            pos,
            new SimpleContainer(XpBottlerBlockEntity.SLOT_COUNT),
            new SimpleContainerData(4),
            ContainerLevelAccess.NULL
        );
    }

    public XpBottlerMenu(int containerId, Inventory playerInventory, XpBottlerBlockEntity blockEntity) {
        this(
            containerId,
            playerInventory,
            blockEntity.getBlockPos(),
            blockEntity.getInventory(),
            blockEntity.getDataAccess(),
            ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
        );
    }

    private XpBottlerMenu(
        int containerId,
        Inventory playerInventory,
        BlockPos pos,
        Container inventory,
        ContainerData data,
        ContainerLevelAccess access
    ) {
        super(ModMenus.XP_BOTTLER, containerId);
        checkContainerSize(inventory, XpBottlerBlockEntity.SLOT_COUNT);
        this.access = access;
        this.data = data;

        addSlot(new Slot(inventory, XpBottlerBlockEntity.SLOT_INPUT, 44, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.GLASS_BOTTLE);
            }
        });
        addSlot(new Slot(inventory, XpBottlerBlockEntity.SLOT_OUTPUT, 116, 35) {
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

    public int getProgress() {
        return this.data.get(0);
    }

    public int getMaxProgress() {
        return Math.max(1, this.data.get(1));
    }

    public int getXpFluidAmount() {
        return this.data.get(2);
    }

    public int getXpFluidCapacity() {
        return Math.max(1, this.data.get(3));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < XpBottlerBlockEntity.SLOT_COUNT) {
            if (!moveItemStackTo(stack, XpBottlerBlockEntity.SLOT_COUNT, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(Items.GLASS_BOTTLE)) {
            if (!moveItemStackTo(stack, XpBottlerBlockEntity.SLOT_INPUT, XpBottlerBlockEntity.SLOT_INPUT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else {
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
        return stillValid(this.access, player, ModBlocks.XP_BOTTLER);
    }
}
