package com.openblocks.feature.luggage;

import com.openblocks.core.registry.ModMenus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Container menu for {@link LuggageEntity} supporting 27 (normal) and 54 (special) slots.
 */
public class LuggageMenu extends AbstractContainerMenu {
    @Nullable
    private final LuggageEntity entity;
    private final Container luggageInventory;
    private final int slotCount;
    private final int rows;

    public record OpeningData(int entityId, boolean special) {
        public static final StreamCodec<RegistryFriendlyByteBuf, OpeningData> STREAM_CODEC =
            StreamCodec.composite(
                ByteBufCodecs.VAR_INT, OpeningData::entityId,
                ByteBufCodecs.BOOL, OpeningData::special,
                OpeningData::new
            );
    }

    public LuggageMenu(int containerId, Inventory playerInventory, OpeningData data) {
        this(
            containerId,
            playerInventory,
            resolveEntity(playerInventory, data.entityId()),
            data.special()
        );
    }

    public LuggageMenu(int containerId, Inventory playerInventory, LuggageEntity entity) {
        this(containerId, playerInventory, entity, entity.isSpecial());
    }

    private static @Nullable LuggageEntity resolveEntity(Inventory playerInventory, int entityId) {
        Entity e = playerInventory.player.level().getEntity(entityId);
        return e instanceof LuggageEntity luggage ? luggage : null;
    }

    private LuggageMenu(
        int containerId,
        Inventory playerInventory,
        @Nullable LuggageEntity entity,
        boolean special
    ) {
        super(ModMenus.LUGGAGE, containerId);
        this.entity = entity;
        this.slotCount = special ? LuggageEntity.SPECIAL_SLOTS : LuggageEntity.NORMAL_SLOTS;
        this.rows = this.slotCount / 9;
        this.luggageInventory = entity != null ? entity.getInventory() : new SimpleContainer(LuggageEntity.SPECIAL_SLOTS);

        for (int row = 0; row < this.rows; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(this.luggageInventory, col + row * 9, 8 + col * 18, 18 + row * 18));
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
        return this.entity == null || (this.entity.isAlive() && player.distanceToSqr(this.entity) <= 64.0);
    }
}
