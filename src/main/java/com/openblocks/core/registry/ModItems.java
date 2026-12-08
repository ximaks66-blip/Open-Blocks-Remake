package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.sponge.SpongeOnAStickItem;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(OpenBlocks.MOD_ID);

    public static final Map<DyeColor, DeferredItem<BlockItem>> ELEVATOR_ITEMS;

    static {
        Map<DyeColor, DeferredItem<BlockItem>> items = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            items.put(color, ITEMS.registerSimpleBlockItem(ModBlocks.ELEVATORS.get(color)));
        }
        ELEVATOR_ITEMS = Collections.unmodifiableMap(items);
    }

    public static final DeferredItem<BlockItem> SPONGE = ITEMS.registerSimpleBlockItem(ModBlocks.SPONGE);
    public static final DeferredItem<SpongeOnAStickItem> SPONGE_ON_A_STICK = ITEMS.registerItem(
        "sponge_on_a_stick",
        SpongeOnAStickItem::new,
        new Item.Properties().stacksTo(1).durability(256)
    );
    public static final DeferredItem<BlockItem> FAN = ITEMS.registerSimpleBlockItem(ModBlocks.FAN);
    public static final DeferredItem<BlockItem> BEAR_TRAP = ITEMS.registerSimpleBlockItem(ModBlocks.BEAR_TRAP);

    private ModItems() {}

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
