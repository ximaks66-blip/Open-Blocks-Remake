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
 * Container menu for {@link AutoEnchantmentTableBlockEntity}.
 */
public class AutoEnchantmentTableMenu extends AbstractContainerMenu {
    private final BlockPos blockPos;
    private final ContainerLevelAccess access;
    private final ContainerData data;

    public AutoEnchantmentTableMenu(int containerId, Inventory playerInventory, BlockPos pos) {
        this(
            containerId,
            playerInventory,
            pos,
            new SimpleContainer(AutoEnchantmentTableBlockEntity.SLOT_COUNT),
            new SimpleContainerData(5),
            ContainerLevelAccess.NULL
        );
    }

    public AutoEnchantmentTableMenu(
        int containerId,
        Inventory playerInventory,
        AutoEnchantmentTableBlockEntity blockEntity
    ) {
        this(
            containerId,
            playerInventory,
            blockEntity.getBlockPos(),
            blockEntity.getInventory(),
            blockEntity.getDataAccess(),
            ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
        );
    }

    private AutoEnchantmentTableMenu(
        int containerId,
        Inventory playerInventory,
        BlockPos pos,
        Container inventory,
        ContainerData data,
        ContainerLevelAccess access
    ) {
        super(ModMenus.AUTO_ENCHANTMENT_TABLE, containerId);
        checkContainerSize(inventory, AutoEnchantmentTableBlockEntity.SLOT_COUNT);
        this.blockPos = pos;
        this.access = access;
        this.data = data;

        addSlot(new Slot(inventory, AutoEnchantmentTableBlockEntity.SLOT_INPUT, 35, 24));
        addSlot(new Slot(inventory, AutoEnchantmentTableBlockEntity.SLOT_LAPIS, 35, 48) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.LAPIS_LAZULI);
            }
        });
        addSlot(new Slot(inventory, AutoEnchantmentTableBlockEntity.SLOT_OUTPUT, 145, 36) {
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
        return this.blockPos;
    }

    public int getXpFluidAmount() {
        return this.data.get(0);
    }

    public int getXpFluidCapacity() {
        return Math.max(1, this.data.get(1));
    }

    public int getCost(int slotIndex) {
        if (slotIndex < 0 || slotIndex > 2) {
            return 0;
        }
        return this.data.get(2 + slotIndex);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < AutoEnchantmentTableBlockEntity.SLOT_COUNT) {
            if (!moveItemStackTo(stack, AutoEnchantmentTableBlockEntity.SLOT_COUNT, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(Items.LAPIS_LAZULI)) {
            if (!moveItemStackTo(stack, AutoEnchantmentTableBlockEntity.SLOT_LAPIS, AutoEnchantmentTableBlockEntity.SLOT_LAPIS + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, AutoEnchantmentTableBlockEntity.SLOT_INPUT, AutoEnchantmentTableBlockEntity.SLOT_INPUT + 1, false)) {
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
        return stillValid(this.access, player, ModBlocks.AUTO_ENCHANTMENT_TABLE);
    }
}
