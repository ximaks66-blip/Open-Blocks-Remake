package com.openblocks.feature.xp;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModBlockEntities;
import com.openblocks.core.registry.ModTags;
import com.openblocks.core.util.XpUtils;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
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
import org.jetbrains.annotations.Nullable;

/**
 * Block entity for {@link AutoEnchantmentTableBlock} with Fabric {@link SingleFluidStorage} (droplets).
 */
public class AutoEnchantmentTableBlockEntity extends BlockEntity implements ExtendedScreenHandlerFactory<BlockPos> {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_LAPIS = 1;
    public static final int SLOT_OUTPUT = 2;
    public static final int SLOT_COUNT = 3;
    public static final long TANK_CAPACITY_DROPLETS = FluidConstants.BUCKET * 8L; // 648,000 droplets (8,000 mB)

    private static final String TAG_TANK = "Tank";
    private static final String TAG_SEED = "Seed";
    private static final int[] ALL_SLOTS = {SLOT_INPUT, SLOT_LAPIS, SLOT_OUTPUT};

    private final RandomSource random = RandomSource.create();
    private final int[] costs = new int[3];
    private int enchantSeed;

    private final EnchantTableContainer inventory = new EnchantTableContainer();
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
                case 0 -> (int) XpUtils.dropletsToMb(AutoEnchantmentTableBlockEntity.this.tank.getAmount());
                case 1 -> (int) XpUtils.dropletsToMb(TANK_CAPACITY_DROPLETS);
                case 2 -> AutoEnchantmentTableBlockEntity.this.costs[0];
                case 3 -> AutoEnchantmentTableBlockEntity.this.costs[1];
                case 4 -> AutoEnchantmentTableBlockEntity.this.costs[2];
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return 5;
        }
    };

    public AutoEnchantmentTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AUTO_ENCHANTMENT_TABLE, pos, state);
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

    public int countBookshelves() {
        if (this.level == null) {
            return 0;
        }
        float power = 0.0F;
        for (BlockPos offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
            if (EnchantingTableBlock.isValidBookShelf(this.level, this.worldPosition, offset)) {
                power += 1.0F;
            }
        }
        return XpMachineMath.clampBookshelfPower(power);
    }

    public void recomputeCosts() {
        ItemStack input = this.inventory.getItem(SLOT_INPUT);
        if (this.level == null || input.isEmpty() || (!input.isEnchantable() && !input.is(Items.BOOK))) {
            this.costs[0] = 0;
            this.costs[1] = 0;
            this.costs[2] = 0;
            return;
        }
        this.random.setSeed(this.enchantSeed);
        int bookshelves = countBookshelves();
        for (int i = 0; i < 3; i++) {
            this.costs[i] = EnchantmentHelper.getEnchantmentCost(this.random, i, bookshelves, input);
            if (this.costs[i] < i + 1) {
                this.costs[i] = 0;
            }
        }
    }

    public boolean enchantSlot(int slotIndex) {
        if (this.level == null || this.level.isClientSide
            || !OpenBlocksConfig.isFeatureEnabled("auto_enchantment_table")) {
            return false;
        }
        if (slotIndex < 0 || slotIndex > 2) {
            return false;
        }
        recomputeCosts();
        int requiredLevel = this.costs[slotIndex];
        if (requiredLevel <= 0) {
            return false;
        }

        ItemStack input = this.inventory.getItem(SLOT_INPUT);
        ItemStack lapis = this.inventory.getItem(SLOT_LAPIS);
        if (input.isEmpty() || !this.inventory.getItem(SLOT_OUTPUT).isEmpty()) {
            return false;
        }
        int lapisNeeded = slotIndex + 1;
        if (!lapis.is(Items.LAPIS_LAZULI) || lapis.getCount() < lapisNeeded) {
            return false;
        }

        long costDroplets = XpUtils.mbToDroplets(XpMachineMath.enchantmentCostMb(requiredLevel, slotIndex));
        if (this.tank.getAmount() < costDroplets) {
            return false;
        }

        var enchantments = this.level.registryAccess()
            .registryOrThrow(Registries.ENCHANTMENT)
            .getTag(EnchantmentTags.IN_ENCHANTING_TABLE);
        if (enchantments.isEmpty()) {
            return false;
        }

        this.random.setSeed((long) this.enchantSeed + slotIndex);
        ItemStack enchanted = EnchantmentHelper.enchantItem(
            this.random,
            input.copyWithCount(1),
            requiredLevel,
            enchantments.get().stream()
        );

        try (Transaction tx = Transaction.openOuter()) {
            long drained = this.tank.extract(this.tank.getResource(), costDroplets, tx);
            if (drained != costDroplets) {
                return false;
            }
            tx.commit();
        }
        this.inventory.removeItem(SLOT_INPUT, 1);
        this.inventory.removeItem(SLOT_LAPIS, lapisNeeded);
        this.inventory.setItem(SLOT_OUTPUT, enchanted);
        this.enchantSeed = this.level.random.nextInt();
        recomputeCosts();
        this.level.playSound(null, this.worldPosition, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.8F, 1.0F);
        setChanged();
        return true;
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
        tag.putInt(TAG_SEED, this.enchantSeed);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.inventory.clearContent();
        ContainerHelper.loadAllItems(tag, this.inventory.getItems(), registries);
        if (tag.contains(TAG_TANK)) {
            this.tank.readNbt(tag.getCompound(TAG_TANK), registries);
        }
        if (tag.contains(TAG_SEED)) {
            this.enchantSeed = tag.getInt(TAG_SEED);
        }
        recomputeCosts();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.openblocks.auto_enchantment_table");
    }

    @Override
    public BlockPos getScreenOpeningData(ServerPlayer player) {
        return this.worldPosition;
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new AutoEnchantmentTableMenu(containerId, playerInventory, this);
    }

    private final class EnchantTableContainer extends SimpleContainer implements WorldlyContainer {
        private EnchantTableContainer() {
            super(SLOT_COUNT);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            recomputeCosts();
            AutoEnchantmentTableBlockEntity.this.setChanged();
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return switch (slot) {
                case SLOT_INPUT -> stack.isEnchantable() || stack.is(Items.BOOK);
                case SLOT_LAPIS -> stack.is(Items.LAPIS_LAZULI);
                default -> false;
            };
        }

        @Override
        public int[] getSlotsForFace(Direction side) {
            return ALL_SLOTS;
        }

        @Override
        public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
            return canPlaceItem(index, stack);
        }

        @Override
        public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
            return index == SLOT_OUTPUT;
        }
    }
}
