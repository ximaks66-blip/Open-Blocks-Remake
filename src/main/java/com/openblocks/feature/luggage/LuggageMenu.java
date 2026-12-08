package com.openblocks.feature.luggage;

import com.openblocks.core.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Dynamic 27-slot (3x9) or 54-slot (6x9) container menu for {@link LuggageEntity}.
 */
public class LuggageMenu extends AbstractContainerMenu {
    @Nullable
    private final LuggageEntity luggage;
    private final int rows;
    private final int slotCount;

    public LuggageMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(
            containerId,
            playerInventory,
            resolveEntity(playerInventory.player, extraData.readInt()),
            extraData.readBoolean()
        );
    }

    public LuggageMenu(int containerId, Inventory playerInventory, LuggageEntity luggage) {
        this(containerId, playerInventory, luggage, luggage.isSpecial());
    }

    private LuggageMenu(
        int containerId,
        Inventory playerInventory,
        @Nullable LuggageEntity luggage,
        boolean special
    ) {
        super(ModMenus.LUGGAGE.get(), containerId);
        this.luggage = luggage;
        this.rows = special ? 6 : 3;
        this.slotCount = this.rows * 9;

        IItemHandler handler = luggage != null
            ? luggage.getInventory()
            : new ItemStackHandler(this.slotCount);

        for (int row = 0; row < this.rows; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new SlotItemHandler(handler, col + row * 9, 8 + col * 18, 18 + row * 18));
            }
        }

        int invTop = 18 + this.rows * 18 + 14;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, invTop + row * 18));
            }
        }

        int hotbarTop = invTop + 58;
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, hotbarTop));
        }
    }

    private static @Nullable LuggageEntity resolveEntity(Player player, int entityId) {
        Entity entity = player.level().getEntity(entityId);
        return entity instanceof LuggageEntity luggage ? luggage : null;
    }

    public int getRows() {
        return this.rows;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();

        if (index < this.slotCount) {
            if (!moveItemStackTo(source, this.slotCount, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, 0, this.slotCount, false)) {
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
        return this.luggage == null || (this.luggage.isAlive() && player.distanceToSqr(this.luggage) <= 64.0);
    }
}
