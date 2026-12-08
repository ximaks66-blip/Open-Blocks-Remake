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
import net.minecraft.world.item.Items;
import com.openblocks.core.util.OpenBlocksItemStorage;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

public class AutoEnchantmentTableMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final ContainerData data;
    private final BlockPos blockPos;

    public AutoEnchantmentTableMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInventory, buf.readBlockPos());
    }

    private AutoEnchantmentTableMenu(int containerId, Inventory playerInventory, BlockPos pos) {
        this(
            containerId,
            playerInventory,
            playerInventory.player.level().getBlockEntity(pos) instanceof AutoEnchantmentTableBlockEntity be ? be : null,
            pos
        );
    }

    public AutoEnchantmentTableMenu(int containerId, Inventory playerInventory, AutoEnchantmentTableBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.getBlockPos());
    }

    private AutoEnchantmentTableMenu(int containerId, Inventory playerInventory,
            AutoEnchantmentTableBlockEntity blockEntity, BlockPos pos) {
        super(ModMenus.AUTO_ENCHANTMENT_TABLE.get(), containerId);
        this.blockPos = pos;
        this.access = ContainerLevelAccess.create(playerInventory.player.level(), pos);
        this.data = blockEntity != null ? blockEntity.getDataAccess() : new SimpleContainerData(6);

        OpenBlocksItemStorage itemHandler = blockEntity != null
                ? blockEntity.getInventory()
                : new OpenBlocksItemStorage(AutoEnchantmentTableBlockEntity.SLOT_COUNT);

        addSlot(new ResourceHandlerSlot(itemHandler, itemHandler::set, AutoEnchantmentTableBlockEntity.SLOT_INPUT, 35, 24));
        addSlot(new ResourceHandlerSlot(itemHandler, itemHandler::set, AutoEnchantmentTableBlockEntity.SLOT_LAPIS, 35, 48) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.LAPIS_LAZULI);
            }
        });
        addSlot(new ResourceHandlerSlot(itemHandler, itemHandler::set, AutoEnchantmentTableBlockEntity.SLOT_OUTPUT, 145, 36) {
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

    public BlockPos getBlockPos() {
        return blockPos;
    }

    public int getCost(int index) {
        return (index >= 0 && index <= 2) ? data.get(index) : 0;
    }

    public int getXpFluidAmount() {
        return data.get(3);
    }

    public int getXpFluidCapacity() {
        return Math.max(1, data.get(4));
    }

    public int getBookshelfCount() {
        return data.get(5);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < AutoEnchantmentTableBlockEntity.SLOT_COUNT) {
            if (!moveItemStackTo(stack, AutoEnchantmentTableBlockEntity.SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(Items.LAPIS_LAZULI)) {
            if (!moveItemStackTo(stack, AutoEnchantmentTableBlockEntity.SLOT_LAPIS,
                    AutoEnchantmentTableBlockEntity.SLOT_LAPIS + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, AutoEnchantmentTableBlockEntity.SLOT_INPUT,
                AutoEnchantmentTableBlockEntity.SLOT_INPUT + 1, false)) {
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
        return stillValid(access, player, ModBlocks.AUTO_ENCHANTMENT_TABLE.get());
    }
}
