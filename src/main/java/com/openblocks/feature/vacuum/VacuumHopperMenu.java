package com.openblocks.feature.vacuum;

import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
 * Container menu for {@link VacuumHopperBlockEntity} (9 hopper slots + 36 player slots).
 */
public class VacuumHopperMenu extends AbstractContainerMenu {
    private static final int HOPPER_SLOTS = VacuumHopperBlockEntity.SLOT_COUNT;

    private final BlockPos blockPos;
    private final ContainerLevelAccess levelAccess;
    private final ContainerData data;

    public VacuumHopperMenu(int containerId, Inventory playerInventory, BlockPos pos) {
        this(
            containerId,
            playerInventory,
            pos,
            new SimpleContainer(HOPPER_SLOTS),
            new SimpleContainerData(4),
            ContainerLevelAccess.NULL
        );
    }

    public VacuumHopperMenu(int containerId, Inventory playerInventory, VacuumHopperBlockEntity blockEntity) {
        this(
            containerId,
            playerInventory,
            blockEntity.getBlockPos(),
            blockEntity.getInventory(),
            blockEntity.getDataAccess(),
            ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
        );
    }

    private VacuumHopperMenu(
        int containerId,
        Inventory playerInventory,
        BlockPos blockPos,
        Container hopperInventory,
        ContainerData data,
        ContainerLevelAccess levelAccess
    ) {
        super(ModMenus.VACUUM_HOPPER, containerId);
        checkContainerSize(hopperInventory, HOPPER_SLOTS);
        this.blockPos = blockPos;
        this.levelAccess = levelAccess;
        this.data = data;

        // 9 hopper slots (3x3)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int index = col + row * 3;
                addSlot(new Slot(hopperInventory, index, 62 + col * 18, 17 + row * 18));
            }
        }

        // Player inventory (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 94 + row * 18));
            }
        }

        // Player hotbar (1x9)
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 152));
        }

        addDataSlots(data);
    }

    public BlockPos getBlockPos() {
        return this.blockPos;
    }

    public int getXpAmountMb() {
        return this.data.get(0);
    }

    public int getXpCapacityMb() {
        return Math.max(1, this.data.get(1));
    }

    public boolean isItemOutputEnabled(Direction side) {
        return (this.data.get(2) & (1 << side.get3DDataValue())) != 0;
    }

    public boolean isFluidOutputEnabled(Direction side) {
        return (this.data.get(3) & (1 << side.get3DDataValue())) != 0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();

        if (index < HOPPER_SLOTS) {
            if (!moveItemStackTo(source, HOPPER_SLOTS, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, 0, HOPPER_SLOTS, false)) {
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
        return stillValid(this.levelAccess, player, ModBlocks.VACUUM_HOPPER);
    }
}
