package com.openblocks.feature.vacuum;

import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import com.openblocks.core.util.OpenBlocksItemStorage;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

/**
 * Container menu for {@link VacuumHopperBlockEntity}.
 */
public class VacuumHopperMenu extends AbstractContainerMenu {
    private static final int HOPPER_SLOTS = VacuumHopperBlockEntity.SLOT_COUNT;

    private final BlockPos blockPos;
    private final ContainerLevelAccess levelAccess;
    private final ContainerData data;

    public VacuumHopperMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(
            containerId,
            playerInventory,
            extraData.readBlockPos(),
            new OpenBlocksItemStorage(HOPPER_SLOTS),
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
        OpenBlocksItemStorage hopperInventory,
        ContainerData data,
        ContainerLevelAccess levelAccess
    ) {
        super(ModMenus.VACUUM_HOPPER.get(), containerId);
        this.blockPos = blockPos;
        this.levelAccess = levelAccess;
        this.data = data;

        // 10 hopper slots (2x5)
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 5; col++) {
                int index = col + row * 5;
                addSlot(new ResourceHandlerSlot(hopperInventory, hopperInventory::set, index, 44 + col * 18, 20 + row * 18));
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

    public int getXpAmount() {
        return this.data.get(0);
    }

    public int getXpCapacity() {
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
        return stillValid(this.levelAccess, player, ModBlocks.VACUUM_HOPPER.get());
    }
}
