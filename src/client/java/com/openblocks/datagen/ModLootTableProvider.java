package com.openblocks.datagen;

import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModDataComponents;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Holder;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * Generates block loot tables for Stages 1–3 (empty loot table for {@link ModBlocks#GRAVE}).
 */
public class ModLootTableProvider extends FabricBlockLootSubProvider {
    public ModLootTableProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {
        for (DyeColor color : DyeColor.values()) {
            dropSelf(ModBlocks.ELEVATORS.get(color));
        }
        dropSelf(ModBlocks.SPONGE);
        dropSelf(ModBlocks.FAN);
        dropSelf(ModBlocks.BEAR_TRAP);

        add(
            ModBlocks.TANK,
            LootTable.lootTable().withPool(
                applyExplosionCondition(
                    ModBlocks.TANK,
                    LootPool.lootPool()
                        .setRolls(Holder.direct(new ConstantValue(1)))
                        .add(
                            LootItem.lootTableItem(ModBlocks.TANK)
                                .apply(
                                    CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                                        .include(ModDataComponents.TANK_DATA)
                                )
                        )
                )
            )
        );
        dropSelf(ModBlocks.VACUUM_HOPPER);
        dropSelf(ModBlocks.XP_DRAIN);
        dropSelf(ModBlocks.XP_SHOWER);

        add(ModBlocks.GRAVE, LootTable.lootTable());

        dropSelf(ModBlocks.BUILDING_GUIDE);
        dropSelf(ModBlocks.ENHANCED_BUILDING_GUIDE);
        dropSelf(ModBlocks.CANVAS);
        dropSelf(ModBlocks.PAINT_MIXER);
        dropSelf(ModBlocks.SKY_BLOCK);
        dropSelf(ModBlocks.INVERTED_SKY_BLOCK);
        add(
            ModBlocks.TROPHY,
            LootTable.lootTable().withPool(
                applyExplosionCondition(
                    ModBlocks.TROPHY,
                    LootPool.lootPool()
                        .setRolls(Holder.direct(new ConstantValue(1)))
                        .add(
                            LootItem.lootTableItem(ModBlocks.TROPHY)
                                .apply(
                                    CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                                        .include(ModDataComponents.TROPHY_DATA)
                                )
                        )
                )
            )
        );

        dropSelf(ModBlocks.XP_BOTTLER);
        dropSelf(ModBlocks.AUTO_ANVIL);
        dropSelf(ModBlocks.AUTO_ENCHANTMENT_TABLE);
        dropSelf(ModBlocks.SPRINKLER);
        dropSelf(ModBlocks.BLOCK_BREAKER);
        dropSelf(ModBlocks.BLOCK_PLACER);
        dropSelf(ModBlocks.ITEM_CANNON);
        dropSelf(ModBlocks.BIG_BUTTON);
        dropSelf(ModBlocks.TARGET);
        dropSelf(ModBlocks.PATH);
        dropSelf(ModBlocks.ROPE_LADDER);
        dropSelf(ModBlocks.SLIMALIZER);
        dropSelf(ModBlocks.HEAL_BLOCK);
        dropSelf(ModBlocks.PROJECTOR);
    }
}
