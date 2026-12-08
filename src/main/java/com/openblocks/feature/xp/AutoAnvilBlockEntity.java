package com.openblocks.feature.xp;

import com.openblocks.Config;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModTags;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class AutoAnvilBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOT_LEFT = 0;
    public static final int SLOT_RIGHT = 1;
    public static final int SLOT_OUTPUT = 2;
    public static final int SLOT_COUNT = 3;
    public static final int TANK_CAPACITY = 4000;

    private static final String TAG_INVENTORY = "Inventory";
    private static final String TAG_TANK = "Tank";

    private int tickCounter;
    private int lastRequiredMb;

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            if (slot != SLOT_OUTPUT) {
                recalculatePreview();
            }
            setChanged();
        }
    };

    private final IItemHandler automationHandler = new IItemHandler() {
        @Override
        public int getSlots() {
            return SLOT_COUNT;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inventory.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot == SLOT_OUTPUT) {
                return stack;
            }
            return inventory.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != SLOT_OUTPUT) {
                return ItemStack.EMPTY;
            }
            return inventory.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return inventory.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot != SLOT_OUTPUT;
        }
    };

    private final FluidTank tank = new FluidTank(TANK_CAPACITY, stack -> stack.is(ModTags.Fluids.EXPERIENCE)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> tank.getFluidAmount();
                case 1 -> tank.getCapacity();
                case 2 -> lastRequiredMb;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return 3;
        }
    };

    public AutoAnvilBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AUTO_ANVIL.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public IItemHandler getAutomationItemHandler() {
        return automationHandler;
    }

    public IFluidHandler getFluidHandler() {
        return tank;
    }

    public ContainerData getDataAccess() {
        return dataAccess;
    }

    public void tickServer() {
        if (level == null || level.isClientSide || !Config.isFeatureEnabled("auto_anvil")) {
            return;
        }
        tickCounter++;
        if (tickCounter % 5 != 0) {
            return;
        }
        tryProcessNow();
    }

    public boolean tryProcessNow() {
        if (!inventory.getStackInSlot(SLOT_OUTPUT).isEmpty()) {
            return false;
        }
        AnvilOutcome outcome = computeOutcome();
        if (outcome == null) {
            lastRequiredMb = 0;
            return false;
        }
        lastRequiredMb = outcome.costMb();
        if (tank.getFluidAmount() < outcome.costMb()) {
            return false;
        }

        tank.drain(outcome.costMb(), IFluidHandler.FluidAction.EXECUTE);
        inventory.extractItem(SLOT_LEFT, 1, false);
        inventory.extractItem(SLOT_RIGHT, outcome.rightConsumed(), false);
        inventory.setStackInSlot(SLOT_OUTPUT, outcome.result());
        lastRequiredMb = 0;
        if (level != null) {
            level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.6F, 1.0F);
        }
        setChanged();
        return true;
    }

    private void recalculatePreview() {
        AnvilOutcome outcome = computeOutcome();
        lastRequiredMb = outcome != null ? outcome.costMb() : 0;
    }

    @Nullable
    private AnvilOutcome computeOutcome() {
        ItemStack left = inventory.getStackInSlot(SLOT_LEFT);
        ItemStack right = inventory.getStackInSlot(SLOT_RIGHT);
        if (left.isEmpty() || right.isEmpty()) {
            return null;
        }

        ItemStack result = left.copy();
        int baseCost = left.getOrDefault(DataComponents.REPAIR_COST, 0)
                + right.getOrDefault(DataComponents.REPAIR_COST, 0);
        int operationCost = 0;
        int rightConsumed = 1;

        if (left.isDamageableItem() && left.getItem().isValidRepairItem(left, right)) {
            int repairPerItem = Math.max(1, left.getMaxDamage() / 4);
            int damage = result.getDamageValue();
            if (damage <= 0) {
                return null;
            }
            int materialsNeeded = 0;
            while (damage > 0 && materialsNeeded < right.getCount()) {
                damage = Math.max(0, damage - repairPerItem);
                materialsNeeded++;
                operationCost++;
            }
            result.setDamageValue(damage);
            rightConsumed = materialsNeeded;
        } else if (right.is(Items.ENCHANTED_BOOK) || (right.is(left.getItem()) && left.isDamageableItem())) {
            boolean changed = false;
            if (right.is(left.getItem()) && left.isDamageableItem() && result.isDamaged()) {
                int leftRemaining = left.getMaxDamage() - left.getDamageValue();
                int rightRemaining = right.getMaxDamage() - right.getDamageValue();
                int restored = leftRemaining + rightRemaining + left.getMaxDamage() * 12 / 100;
                int newDamage = Math.max(0, left.getMaxDamage() - restored);
                if (newDamage < result.getDamageValue()) {
                    result.setDamageValue(newDamage);
                    operationCost += 2;
                    changed = true;
                }
            }

            ItemEnchantments.Mutable merged = new ItemEnchantments.Mutable(
                    EnchantmentHelper.getEnchantmentsForCrafting(result));
            ItemEnchantments rightEnchants = EnchantmentHelper.getEnchantmentsForCrafting(right);
            for (Object2IntMap.Entry<Holder<Enchantment>> entry : rightEnchants.entrySet()) {
                Holder<Enchantment> holder = entry.getKey();
                if (!holder.value().canEnchant(result) && !result.is(Items.ENCHANTED_BOOK)) {
                    continue;
                }
                int currentLevel = merged.getLevel(holder);
                int incomingLevel = entry.getIntValue();
                int nextLevel = (currentLevel == incomingLevel)
                        ? Math.min(holder.value().getMaxLevel(), incomingLevel + 1)
                        : Math.max(currentLevel, incomingLevel);
                if (nextLevel > currentLevel) {
                    merged.set(holder, nextLevel);
                    operationCost += nextLevel;
                    changed = true;
                }
            }
            if (!changed) {
                return null;
            }
            EnchantmentHelper.setEnchantments(result, merged.toImmutable());
        } else {
            return null;
        }

        if (operationCost <= 0) {
            return null;
        }

        int totalLevels = Math.max(1, baseCost + operationCost);
        result.set(DataComponents.REPAIR_COST, AnvilMenu.calculateIncreasedRepairCost(
                Math.max(left.getOrDefault(DataComponents.REPAIR_COST, 0),
                        right.getOrDefault(DataComponents.REPAIR_COST, 0))));
        int costMb = XpMachineMath.anvilCostMb(totalLevels);
        return new AnvilOutcome(result, rightConsumed, costMb);
    }

    public void dropContents(Level lvl, BlockPos pos) {
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(lvl, pos.getX(), pos.getY(), pos.getZ(), stack);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(TAG_INVENTORY, inventory.serializeNBT(registries));
        tag.put(TAG_TANK, tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TAG_INVENTORY)) {
            inventory.deserializeNBT(registries, tag.getCompound(TAG_INVENTORY));
        }
        if (tag.contains(TAG_TANK)) {
            tank.readFromNBT(registries, tag.getCompound(TAG_TANK));
        }
        recalculatePreview();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.openblocks.auto_anvil");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new AutoAnvilMenu(containerId, playerInventory, this);
    }

    private record AnvilOutcome(ItemStack result, int rightConsumed, int costMb) {}
}
