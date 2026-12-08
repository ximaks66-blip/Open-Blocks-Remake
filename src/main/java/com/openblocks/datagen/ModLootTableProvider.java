package com.openblocks.datagen;

import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModDataComponents;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public final class ModLootTableProvider {
    private ModLootTableProvider() {}

    public static LootTableProvider create(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        return new LootTableProvider(
            output,
            Set.of(),
            List.of(new LootTableProvider.SubProviderEntry(ModBlockLoot::new, LootContextParamSets.BLOCK)),
            registries
        );
    }

    private static final class ModBlockLoot extends BlockLootSubProvider {
        ModBlockLoot(HolderLookup.Provider registries) {
            super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
        }

        @Override
        protected void generate() {
            for (DyeColor color : DyeColor.values()) {
                dropSelf(ModBlocks.ELEVATORS.get(color).get());
            }
            dropSelf(ModBlocks.SPONGE.get());
            dropSelf(ModBlocks.FAN.get());
            dropSelf(ModBlocks.BEAR_TRAP.get());

            Block tank = ModBlocks.TANK.get();
            add(
                tank,
                LootTable.lootTable().withPool(
                    applyExplosionCondition(
                        tank,
                        LootPool.lootPool()
                            .setRolls(ConstantValue.exactly(1.0F))
                            .add(
                                LootItem.lootTableItem(tank).apply(
                                    CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                                        .include(ModDataComponents.FLUID_CONTENT.get())
                                )
                            )
                    )
                )
            );

            dropSelf(ModBlocks.VACUUM_HOPPER.get());
            dropSelf(ModBlocks.XP_DRAIN.get());
            dropSelf(ModBlocks.XP_SHOWER.get());
            add(ModBlocks.GRAVE.get(), LootTable.lootTable());
            dropSelf(ModBlocks.GUIDE.get());
            dropSelf(ModBlocks.ENHANCED_GUIDE.get());
            dropSelf(ModBlocks.CANVAS.get());
            dropSelf(ModBlocks.PAINT_MIXER.get());
            dropSelf(ModBlocks.SKY_BLOCK.get());
            dropSelf(ModBlocks.INVERTED_SKY_BLOCK.get());

            Block trophy = ModBlocks.TROPHY.get();
            add(trophy, LootTable.lootTable().withPool(
                applyExplosionCondition(trophy, LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                    .add(LootItem.lootTableItem(trophy).apply(
                        CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                            .include(ModDataComponents.TROPHY_DATA.get())
                    )))
            ));

            dropSelf(ModBlocks.XP_BOTTLER.get());
            dropSelf(ModBlocks.AUTO_ANVIL.get());
            dropSelf(ModBlocks.AUTO_ENCHANTMENT_TABLE.get());
            dropSelf(ModBlocks.SPRINKLER.get());
            dropSelf(ModBlocks.BLOCK_BREAKER.get());
            dropSelf(ModBlocks.BLOCK_PLACER.get());
            dropSelf(ModBlocks.ITEM_CANNON.get());
            dropSelf(ModBlocks.BIG_BUTTON.get());
            dropSelf(ModBlocks.TARGET.get());
            dropSelf(ModBlocks.PATH.get());
            dropSelf(ModBlocks.ROPE_LADDER.get());
            dropSelf(ModBlocks.SLIMALIZER.get());
            add(ModBlocks.HEAL_BLOCK.get(), LootTable.lootTable());
            dropSelf(ModBlocks.PROJECTOR.get());
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            return ModBlocks.BLOCKS.getEntries().stream()
                .map(entry -> (Block) entry.value())
                .filter(block -> !(block instanceof LiquidBlock))
                .toList();
        }
    }
}
