package com.openblocks.feature.xp;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModTags;
import com.openblocks.core.util.XpUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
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
import org.jetbrains.annotations.Nullable;

/**
 * Block entity for {@link AutoAnvilBlock} using Fabric Transfer API ({@link SingleFluidStorage} in droplets).
 */
public class AutoAnvilBlockEntity extends BlockEntity implements ExtendedScreenHandlerFactory<BlockPos> {
    public static final int SLOT_LEFT = 0;
    public static final int SLOT_RIGHT = 1;
    public static final int SLOT_OUTPUT = 2;
    public static final int SLOT_COUNT = 3;
    public static final long TANK_CAPACITY_DROPLETS = FluidConstants.BUCKET * 8L; // 648,000 droplets (8,000 mB)

    private static final String TAG_TANK = "Tank";
    private static final int[] ALL_SLOTS = {SLOT_LEFT, SLOT_RIGHT, SLOT_OUTPUT};

    private int tickCounter;
    private int lastRequiredMb;

    private final AnvilContainer inventory = new AnvilContainer();
    private final InventoryStorage itemStorage = InventoryStorage.of(this.inventory, null);

    private final SingleFluidStorage tank = new SingleFluidStorage() {
        @Override
        protected long getCapacity(FluidVariant variant) {
            return TANK_CAPACITY_DROPLETS;
        }

        @Override
        protected boolean canInsert(FluidVariant variant) {
            return !variant.isBlank()
                && BuiltInRegistries.FLUID.wrapAsHolder(variant.getFluid()).is(ModTags.Fluids.EXPERIENCE);
        }

        @Override
        protected void onFinalCommit() {
            setChanged();
        }
    };

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> (int) XpUtils.dropletsToMb(AutoAnvilBlockEntity.this.tank.getAmount());
                case 1 -> (int) XpUtils.dropletsToMb(TANK_CAPACITY_DROPLETS);
                case 2 -> AutoAnvilBlockEntity.this.lastRequiredMb;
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
        super(ModBlockEntities.AUTO_ANVIL, pos, state);
    }

    public SimpleContainer getInventory() {
        return this.inventory;
    }

    public InventoryStorage getItemStorage(@Nullable Direction side) {
        return this.itemStorage;
    }

    public Storage<FluidVariant> getFluidStorage(@Nullable Direction side) {
        return this.tank;
    }

    public SingleFluidStorage getTank() {
        return this.tank;
    }

    public ContainerData getDataAccess() {
        return this.dataAccess;
    }

    public void tickServer() {
        if (this.level == null || this.level.isClientSide || !OpenBlocksConfig.isFeatureEnabled("auto_anvil")) {
            return;
        }
        this.tickCounter++;
        if (this.tickCounter % 5 != 0) {
            return;
        }
        tryProcessNow();
    }

    public boolean tryProcessNow() {
        if (!this.inventory.getItem(SLOT_OUTPUT).isEmpty()) {
            return false;
        }
        AnvilOutcome outcome = computeOutcome();
        if (outcome == null) {
            this.lastRequiredMb = 0;
            return false;
        }
        this.lastRequiredMb = outcome.costMb();
        long costDroplets = XpUtils.mbToDroplets(outcome.costMb());
        if (this.tank.getAmount() < costDroplets) {
            return false;
        }

        try (Transaction tx = Transaction.openOuter()) {
            long drained = this.tank.extract(this.tank.getResource(), costDroplets, tx);
            if (drained != costDroplets) {
                return false;
            }
            tx.commit();
        }
        this.inventory.removeItem(SLOT_LEFT, 1);
        this.inventory.removeItem(SLOT_RIGHT, outcome.rightConsumed());
        this.inventory.setItem(SLOT_OUTPUT, outcome.result());
        this.lastRequiredMb = 0;
        if (this.level != null) {
            this.level.playSound(null, this.worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.6F, 1.0F);
        }
        setChanged();
        return true;
    }

    private void recalculatePreview() {
        AnvilOutcome outcome = computeOutcome();
        this.lastRequiredMb = outcome != null ? outcome.costMb() : 0;
    }

    @Nullable
    private AnvilOutcome computeOutcome() {
        ItemStack left = this.inventory.getItem(SLOT_LEFT);
        ItemStack right = this.inventory.getItem(SLOT_RIGHT);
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
                EnchantmentHelper.getEnchantmentsForCrafting(result)
            );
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
        result.set(DataComponents.REPAIR_COST, AnvilMenu.calculateIncreasedRepairCost(totalLevels));
        int costMb = XpMachineMath.anvilCostMb(totalLevels);
        return new AnvilOutcome(result, rightConsumed, costMb);
    }

    public void dropContents(Level lvl, BlockPos pos) {
        Containers.dropContents(lvl, pos, this.inventory);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.inventory.getItems(), registries);
        CompoundTag tankTag = new CompoundTag();
        this.tank.writeNbt(tankTag, registries);
        tag.put(TAG_TANK, tankTag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.inventory.clearContent();
        ContainerHelper.loadAllItems(tag, this.inventory.getItems(), registries);
        if (tag.contains(TAG_TANK)) {
            this.tank.readNbt(tag.getCompound(TAG_TANK), registries);
        }
        recalculatePreview();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.openblocks.auto_anvil");
    }

    @Override
    public BlockPos getScreenOpeningData(ServerPlayer player) {
        return this.worldPosition;
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new AutoAnvilMenu(containerId, playerInventory, this);
    }

    private record AnvilOutcome(ItemStack result, int rightConsumed, int costMb) {}

    private final class AnvilContainer extends SimpleContainer implements WorldlyContainer {
        private AnvilContainer() {
            super(SLOT_COUNT);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            recalculatePreview();
            AutoAnvilBlockEntity.this.setChanged();
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return slot != SLOT_OUTPUT;
        }

        @Override
        public int[] getSlotsForFace(Direction side) {
            return ALL_SLOTS;
        }

        @Override
        public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
            return index != SLOT_OUTPUT;
        }

        @Override
        public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
            return index == SLOT_OUTPUT;
        }
    }
}
