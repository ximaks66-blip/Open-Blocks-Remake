package com.openblocks.feature.luggage;

import com.openblocks.Config;
import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModEntities;
import com.openblocks.core.registry.ModItems;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import com.openblocks.core.util.OpenBlocksItemStorage;
import org.jetbrains.annotations.Nullable;

/**
 * Sentient walking chest companion that follows its owner, collects nearby dropped items,
 * expands to 54 slots when struck by lightning, and packs into {@link LuggageItem} on Shift+Right-Click.
 */
public class LuggageEntity extends PathfinderMob implements MenuProvider {
    public static final int NORMAL_SLOTS = 27;
    public static final int SPECIAL_SLOTS = 54;

    private static final EntityDataAccessor<Boolean> DATA_SPECIAL =
        SynchedEntityData.defineId(LuggageEntity.class, EntityDataSerializers.BOOLEAN);

    private static final String TAG_INVENTORY = "Inventory";
    private static final String TAG_OWNER = "Owner";
    private static final String TAG_SPECIAL = "Special";

    private final OpenBlocksItemStorage inventory = new OpenBlocksItemStorage(SPECIAL_SLOTS);
    @Nullable
    private UUID ownerUuid;

    public LuggageEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 20.0)
            .add(Attributes.MOVEMENT_SPEED, 0.35);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SPECIAL, Boolean.FALSE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new CollectItemsGoal(this));
        this.goalSelector.addGoal(2, new FollowOwnerGoal(this));
    }

    public boolean isSpecial() {
        return this.entityData.get(DATA_SPECIAL);
    }

    public void setSpecial(boolean special) {
        this.entityData.set(DATA_SPECIAL, special);
    }

    public int getInventorySize() {
        return isSpecial() ? SPECIAL_SLOTS : NORMAL_SLOTS;
    }

    public OpenBlocksItemStorage getInventory() {
        return this.inventory;
    }

    public @Nullable UUID getOwnerUuid() {
        return this.ownerUuid;
    }

    public void setOwnerUuid(@Nullable UUID ownerUuid) {
        this.ownerUuid = ownerUuid;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurtServer(level, source, amount);
        }
        return false;
    }

    @Override
    public void thunderHit(ServerLevel level, LightningBolt lightning) {
        setSpecial(true);
    }

    public boolean canPickupItems() {
        int activeSize = getInventorySize();
        for (int i = 0; i < activeSize; i++) {
            ItemStack stack = this.inventory.getStackInSlot(i);
            if (stack.isEmpty() || stack.getCount() < stack.getMaxStackSize()) {
                return true;
            }
        }
        return false;
    }

    public ItemStack insertIntoActiveInventory(ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack remaining = stack.copy();
        int activeSize = getInventorySize();
        // Pass 1: merge with matching non-full stacks
        for (int i = 0; i < activeSize && !remaining.isEmpty(); i++) {
            if (!this.inventory.getStackInSlot(i).isEmpty()) {
                remaining = this.inventory.insertItem(i, remaining, false);
            }
        }
        // Pass 2: place into empty slots
        for (int i = 0; i < activeSize && !remaining.isEmpty(); i++) {
            if (this.inventory.getStackInSlot(i).isEmpty()) {
                remaining = this.inventory.insertItem(i, remaining, false);
            }
        }
        return remaining;
    }

    public boolean tryPickupItem(ItemEntity itemEntity) {
        if (!itemEntity.isAlive() || itemEntity.hasPickUpDelay()) {
            return false;
        }
        ItemStack stack = itemEntity.getItem();
        if (stack.isEmpty()) {
            return false;
        }
        ItemStack remainder = insertIntoActiveInventory(stack);
        if (remainder.isEmpty()) {
            itemEntity.discard();
            playSound(SoundEvents.ITEM_PICKUP, 0.4F, 1.0F);
            return true;
        }
        if (remainder.getCount() != stack.getCount()) {
            itemEntity.setItem(remainder);
            playSound(SoundEvents.ITEM_PICKUP, 0.4F, 1.0F);
            return true;
        }
        return false;
    }

    public ItemStack toItemStack() {
        int size = getInventorySize();
        List<ItemStack> items = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            items.add(this.inventory.getStackInSlot(i).copy());
        }
        ItemStack result = new ItemStack(ModItems.LUGGAGE.get());
        result.set(
            ModDataComponents.LUGGAGE_DATA.get(),
            new LuggageData(ItemContainerContents.fromItems(items), isSpecial())
        );
        return result;
    }

    public void applyItemData(LuggageData data) {
        setSpecial(data.special());
        for (int i = 0; i < SPECIAL_SLOTS; i++) {
            this.inventory.setStackInSlot(i, ItemStack.EMPTY);
        }
        ItemContainerContents contents = data.items();
        int copyCount = Math.min(getInventorySize(), contents.getSlots());
        NonNullList<ItemStack> copiedItems = NonNullList.withSize(contents.getSlots(), ItemStack.EMPTY);
        contents.copyInto(copiedItems);
        for (int i = 0; i < copyCount; i++) {
            this.inventory.setStackInSlot(i, copiedItems.get(i));
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!Config.isFeatureEnabled("luggage")) {
            return InteractionResult.PASS;
        }
        if (level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (player.isShiftKeyDown() && (this.ownerUuid == null || this.ownerUuid.equals(player.getUUID()))) {
            ItemStack packed = toItemStack();
            if (!player.getInventory().add(packed)) {
                Containers.dropItemStack(level(), getX(), getY(), getZ(), packed);
            }
            discard();
            return InteractionResult.CONSUME;
        }

        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(this, buf -> {
                buf.writeInt(getId());
                buf.writeBoolean(isSpecial());
            });
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putChild(TAG_INVENTORY, this.inventory);
        if (this.ownerUuid != null) {
            output.putString(TAG_OWNER, this.ownerUuid.toString());
        }
        output.putBoolean(TAG_SPECIAL, isSpecial());
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.readChild(TAG_INVENTORY, this.inventory);
        this.ownerUuid = input.getString(TAG_OWNER)
            .flatMap(value -> {
                try {
                    return java.util.Optional.of(UUID.fromString(value));
                } catch (IllegalArgumentException ignored) {
                    return java.util.Optional.empty();
                }
            })
            .orElse(null);
        setSpecial(input.getBooleanOr(TAG_SPECIAL, false));
    }

    @Override
    public Component getDisplayName() {
        return isSpecial()
            ? Component.translatable("entity.openblocks.luggage.special")
            : Component.translatable("entity.openblocks.luggage");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new LuggageMenu(containerId, playerInventory, this);
    }

    private static final class FollowOwnerGoal extends Goal {
        private final LuggageEntity luggage;
        @Nullable
        private Player owner;
        private int recalcTicks;

        FollowOwnerGoal(LuggageEntity luggage) {
            this.luggage = luggage;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.luggage.ownerUuid == null || !(this.luggage.level() instanceof ServerLevel serverLevel)) {
                return false;
            }
            Player candidate = serverLevel.getPlayerByUUID(this.luggage.ownerUuid);
            if (candidate == null || candidate.isSpectator() || this.luggage.distanceToSqr(candidate) < 9.0) {
                return false;
            }
            this.owner = candidate;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.owner != null
                && this.owner.isAlive()
                && !this.luggage.getNavigation().isDone()
                && this.luggage.distanceToSqr(this.owner) > 4.0;
        }

        @Override
        public void start() {
            this.recalcTicks = 0;
        }

        @Override
        public void stop() {
            this.owner = null;
            this.luggage.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (this.owner == null) {
                return;
            }
            this.luggage.getLookControl().setLookAt(this.owner, 10.0F, this.luggage.getMaxHeadXRot());
            if (--this.recalcTicks <= 0) {
                this.recalcTicks = 10;
                double distSqr = this.luggage.distanceToSqr(this.owner);
                if (distSqr >= 144.0) {
                    BlockPos targetPos = this.owner.blockPosition();
                    this.luggage.setPos(targetPos.getX() + 0.5, targetPos.getY(), targetPos.getZ() + 0.5);
                    this.luggage.getNavigation().stop();
                } else {
                    this.luggage.getNavigation().moveTo(this.owner, 1.15);
                }
            }
        }
    }

    private static final class CollectItemsGoal extends Goal {
        private final LuggageEntity luggage;
        @Nullable
        private ItemEntity targetItem;

        CollectItemsGoal(LuggageEntity luggage) {
            this.luggage = luggage;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!Config.isFeatureEnabled("luggage") || !this.luggage.canPickupItems()) {
                return false;
            }
            double radius = Config.LUGGAGE_PICKUP_RADIUS.get();
            AABB box = this.luggage.getBoundingBox().inflate(radius);
            List<ItemEntity> items = this.luggage.level().getEntitiesOfClass(
                ItemEntity.class,
                box,
                item -> item.isAlive() && !item.hasPickUpDelay() && !item.getItem().isEmpty()
            );
            if (items.isEmpty()) {
                return false;
            }
            this.targetItem = items.stream()
                .min(Comparator.comparingDouble(this.luggage::distanceToSqr))
                .orElse(null);
            return this.targetItem != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.targetItem != null
                && this.targetItem.isAlive()
                && this.luggage.canPickupItems()
                && this.luggage.distanceToSqr(this.targetItem) <= 256.0;
        }

        @Override
        public void tick() {
            if (this.targetItem == null || !this.targetItem.isAlive()) {
                return;
            }
            if (this.luggage.distanceToSqr(this.targetItem) <= 2.25) {
                this.luggage.tryPickupItem(this.targetItem);
            } else {
                this.luggage.getNavigation().moveTo(this.targetItem, 1.2);
            }
        }

        @Override
        public void stop() {
            this.targetItem = null;
        }
    }
}
