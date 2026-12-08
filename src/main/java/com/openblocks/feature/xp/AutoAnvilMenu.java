package com.openblocks.feature.xp;

import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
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

public class AutoAnvilMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final ContainerData data;

    public AutoAnvilMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInventory, buf.readBlockPos());
    }

    private AutoAnvilMenu(int containerId, Inventory playerInventory, BlockPos pos) {
        this(
            containerId,
            playerInventory,
            playerInventory.player.level().getBlockEntity(pos) instanceof AutoAnvilBlockEntity be ? be : null,
            pos
        );
    }

    public AutoAnvilMenu(int containerId, Inventory playerInventory, AutoAnvilBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.getBlockPos());
    }

    private AutoAnvilMenu(int containerId, Inventory playerInventory, AutoAnvilBlockEntity blockEntity, BlockPos pos) {
        super(ModMenus.AUTO_ANVIL.get(), containerId);
        this.access = ContainerLevelAccess.create(playerInventory.player.level(), pos);
        this.data = blockEntity != null ? blockEntity.getDataAccess() : new SimpleContainerData(3);

        OpenBlocksItemStorage itemHandler = blockEntity != null
                ? blockEntity.getInventory()
                : new OpenBlocksItemStorage(AutoAnvilBlockEntity.SLOT_COUNT);

        addSlot(new ResourceHandlerSlot(itemHandler, itemHandler::set, AutoAnvilBlockEntity.SLOT_LEFT, 44, 35));
        addSlot(new ResourceHandlerSlot(itemHandler, itemHandler::set, AutoAnvilBlockEntity.SLOT_RIGHT, 76, 35));
        addSlot(new ResourceHandlerSlot(itemHandler, itemHandler::set, AutoAnvilBlockEntity.SLOT_OUTPUT, 134, 35) {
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
        return data.get(0);
    }

    public int getXpFluidCapacity() {
        return Math.max(1, data.get(1));
    }

    public int getRequiredMb() {
        return data.get(2);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < AutoAnvilBlockEntity.SLOT_COUNT) {
            if (!moveItemStackTo(stack, AutoAnvilBlockEntity.SLOT_COUNT, slots.size(), true)) {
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
        return stillValid(access, player, ModBlocks.AUTO_ANVIL.get());
    }
}
