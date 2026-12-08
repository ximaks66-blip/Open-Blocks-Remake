package com.openblocks.feature.xp;

import com.openblocks.Config;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class AutoEnchantmentTableBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_LAPIS = 1;
    public static final int SLOT_OUTPUT = 2;
    public static final int SLOT_COUNT = 3;
    public static final int TANK_CAPACITY = 4000;

    private static final String TAG_INVENTORY = "Inventory";
    private static final String TAG_TANK = "Tank";
    private static final String TAG_SEED = "Seed";

    private final RandomSource random = RandomSource.create();
    private final int[] costs = new int[3];
    private int enchantSeed;

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return switch (slot) {
                case SLOT_INPUT -> stack.isEnchantable() || stack.is(Items.BOOK);
                case SLOT_LAPIS -> stack.is(Items.LAPIS_LAZULI);
                default -> false;
            };
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (slot == SLOT_INPUT) {
                recomputeCosts();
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
            return inventory.isItemValid(slot, stack);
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
                case 0 -> costs[0];
                case 1 -> costs[1];
                case 2 -> costs[2];
                case 3 -> tank.getFluidAmount();
                case 4 -> tank.getCapacity();
                case 5 -> countBookshelves();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return 6;
        }
    };

    public AutoEnchantmentTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AUTO_ENCHANTMENT_TABLE.get(), pos, state);
        this.enchantSeed = (int) pos.asLong();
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

    public int countBookshelves() {
        if (level == null) {
            return 0;
        }
        float power = 0.0F;
        for (BlockPos offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
            if (EnchantingTableBlock.isValidBookShelf(level, worldPosition, offset)) {
                BlockPos shelfPos = worldPosition.offset(offset);
                power += level.getBlockState(shelfPos).getEnchantPowerBonus(level, shelfPos);
            }
        }
        return XpMachineMath.clampBookshelfPower(power);
    }

    public void recomputeCosts() {
        ItemStack input = inventory.getStackInSlot(SLOT_INPUT);
        if (level == null || input.isEmpty() || (!input.isEnchantable() && !input.is(Items.BOOK))) {
            costs[0] = 0;
            costs[1] = 0;
            costs[2] = 0;
            return;
        }
        random.setSeed(enchantSeed);
        int bookshelves = countBookshelves();
        for (int i = 0; i < 3; i++) {
            costs[i] = EnchantmentHelper.getEnchantmentCost(random, i, bookshelves, input);
            if (costs[i] < i + 1) {
                costs[i] = 0;
            }
        }
    }

    public boolean enchantSlot(int slotIndex) {
        if (level == null || level.isClientSide || !Config.isFeatureEnabled("auto_enchantment_table")) {
            return false;
        }
        if (slotIndex < 0 || slotIndex > 2) {
            return false;
        }
        recomputeCosts();
        int requiredLevel = costs[slotIndex];
        if (requiredLevel <= 0) {
            return false;
        }

        ItemStack input = inventory.getStackInSlot(SLOT_INPUT);
        ItemStack lapis = inventory.getStackInSlot(SLOT_LAPIS);
        if (input.isEmpty() || !inventory.getStackInSlot(SLOT_OUTPUT).isEmpty()) {
            return false;
        }
        int lapisNeeded = slotIndex + 1;
        if (!lapis.is(Items.LAPIS_LAZULI) || lapis.getCount() < lapisNeeded) {
            return false;
        }

        int costMb = XpMachineMath.enchantmentCostMb(requiredLevel, slotIndex);
        if (tank.getFluidAmount() < costMb) {
            return false;
        }

        var enchantments = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getTag(net.minecraft.tags.EnchantmentTags.IN_ENCHANTING_TABLE);
        if (enchantments.isEmpty()) {
            return false;
        }

        random.setSeed((long) enchantSeed + slotIndex);
        ItemStack enchanted = EnchantmentHelper.enchantItem(
                random,
                input.copyWithCount(1),
                requiredLevel,
                enchantments.get().stream()
        );

        tank.drain(costMb, IFluidHandler.FluidAction.EXECUTE);
        inventory.extractItem(SLOT_INPUT, 1, false);
        inventory.extractItem(SLOT_LAPIS, lapisNeeded, false);
        inventory.setStackInSlot(SLOT_OUTPUT, enchanted);
        enchantSeed = level.random.nextInt();
        recomputeCosts();
        level.playSound(null, worldPosition, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.8F, 1.0F);
        setChanged();
        return true;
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
        tag.putInt(TAG_SEED, enchantSeed);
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
        if (tag.contains(TAG_SEED)) {
            enchantSeed = tag.getInt(TAG_SEED);
        }
        recomputeCosts();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.openblocks.auto_enchantment_table");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new AutoEnchantmentTableMenu(containerId, playerInventory, this);
    }
}
