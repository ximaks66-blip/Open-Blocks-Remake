package com.openblocks.feature.grave;

import net.minecraft.world.level.storage.ValueInput;

import net.minecraft.world.level.storage.ValueOutput;

import com.openblocks.core.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Stores a player's death inventory and metadata safely without a per-tick ticker.
 */
public class GraveBlockEntity extends BlockEntity {
    private static final String TAG_ITEMS = "Items";
    private static final String TAG_OWNER_NAME = "OwnerName";
    private static final String TAG_OWNER_UUID = "OwnerUuid";
    private static final String TAG_DEATH_TIME = "DeathTime";
    private static final String TAG_DEATH_MESSAGE = "DeathMessage";
    private static final String TAG_DROPPED = "Dropped";

    private final List<ItemStack> items = new ArrayList<>();
    private String ownerName = "";
    @Nullable
    private UUID ownerUuid;
    private long deathTime = 0L;
    private String deathMessage = "";
    private boolean dropped = false;

    public GraveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GRAVE, pos, state);
    }

    public void setDeathData(
        List<ItemStack> storedItems,
        String ownerName,
        @Nullable UUID ownerUuid,
        long deathTime,
        String deathMessage
    ) {
        this.items.clear();
        for (ItemStack stack : storedItems) {
            if (!stack.isEmpty()) {
                this.items.add(stack.copy());
            }
        }
        this.ownerName = ownerName;
        this.ownerUuid = ownerUuid;
        this.deathTime = deathTime;
        this.deathMessage = deathMessage;
        this.dropped = false;
        setChanged();
    }

    public List<ItemStack> getItems() {
        return Collections.unmodifiableList(this.items);
    }

    public String getOwnerName() {
        return this.ownerName;
    }

    public @Nullable UUID getOwnerUuid() {
        return this.ownerUuid;
    }

    public long getDeathTime() {
        return this.deathTime;
    }

    public String getDeathMessage() {
        return this.deathMessage;
    }

    public void dropStoredItems(Level level, BlockPos pos) {
        if (level.isClientSide() || this.dropped) {
            return;
        }
        this.dropped = true;
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack.copy());
            }
        }
        this.items.clear();
        setChanged();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ValueOutput.TypedOutputList<ItemStack> stacks = output.list(TAG_ITEMS, ItemStack.OPTIONAL_CODEC);
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                stacks.add(stack.copy());
            }
        }
        output.putString(TAG_OWNER_NAME, this.ownerName);
        if (this.ownerUuid != null) {
            output.putString(TAG_OWNER_UUID, this.ownerUuid.toString());
        }
        output.putLong(TAG_DEATH_TIME, this.deathTime);
        output.putString(TAG_DEATH_MESSAGE, this.deathMessage);
        output.putBoolean(TAG_DROPPED, this.dropped);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items.clear();
        for (ItemStack stack : input.listOrEmpty(TAG_ITEMS, ItemStack.OPTIONAL_CODEC)) {
            if (!stack.isEmpty()) {
                this.items.add(stack.copy());
            }
        }
        this.ownerName = input.getStringOr(TAG_OWNER_NAME, "");
        this.ownerUuid = input.getString(TAG_OWNER_UUID).flatMap(GraveBlockEntity::parseUuid).orElse(null);
        this.deathTime = input.getLongOr(TAG_DEATH_TIME, 0L);
        this.deathMessage = input.getStringOr(TAG_DEATH_MESSAGE, "");
        this.dropped = input.getBooleanOr(TAG_DROPPED, false);
    }

    private static java.util.Optional<UUID> parseUuid(String value) {
        try {
            return java.util.Optional.of(UUID.fromString(value));
        } catch (IllegalArgumentException ignored) {
            return java.util.Optional.empty();
        }
    }
}
