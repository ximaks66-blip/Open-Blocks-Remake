package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.devnull.DevNullItem;
import com.openblocks.feature.glider.HangGliderItem;
import com.openblocks.feature.luggage.LuggageItem;
import com.openblocks.feature.sleepingbag.SleepingBagItem;
import com.openblocks.feature.sponge.SpongeOnAStickItem;
import com.openblocks.feature.guide.GuideBlock;
import com.openblocks.feature.paint.PaintBrushItem;
import com.openblocks.feature.paint.PaintCanItem;
import com.openblocks.feature.paint.SqueegeeItem;
import com.openblocks.feature.trophy.TrophyBlockItem;
import com.openblocks.feature.tank.TankBlockItem;
import com.openblocks.feature.utility.PointerItem;
import com.openblocks.feature.gadgets.CartographerItem;
import com.openblocks.feature.gadgets.CursorItem;
import com.openblocks.feature.gadgets.GoldenEggItem;
import com.openblocks.feature.gadgets.SonicGlassesItem;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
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
        properties -> properties.stacksTo(1).durability(256)
    );
    public static final DeferredItem<BlockItem> FAN = ITEMS.registerSimpleBlockItem(ModBlocks.FAN);
    public static final DeferredItem<BlockItem> BEAR_TRAP = ITEMS.registerSimpleBlockItem(ModBlocks.BEAR_TRAP);

    public static final DeferredItem<BucketItem> XP_BUCKET = ITEMS.registerItem(
        "xp_bucket",
        properties -> new BucketItem(
            ModFluids.LIQUID_XP_SOURCE.get(),
            properties.craftRemainder(Items.BUCKET)
        ),
        properties -> properties.stacksTo(1)
    );
    public static final DeferredItem<TankBlockItem> TANK = ITEMS.registerItem(
        "tank",
        properties -> new TankBlockItem(ModBlocks.TANK.get(), properties)
    );
    public static final DeferredItem<BlockItem> VACUUM_HOPPER =
        ITEMS.registerSimpleBlockItem(ModBlocks.VACUUM_HOPPER);
    public static final DeferredItem<BlockItem> XP_DRAIN = ITEMS.registerSimpleBlockItem(ModBlocks.XP_DRAIN);
    public static final DeferredItem<BlockItem> XP_SHOWER = ITEMS.registerSimpleBlockItem(ModBlocks.XP_SHOWER);

    public static final DeferredItem<BlockItem> GRAVE = ITEMS.registerSimpleBlockItem(ModBlocks.GRAVE);
    public static final DeferredItem<BlockItem> GUIDE = ITEMS.registerSimpleBlockItem(ModBlocks.GUIDE);
    public static final DeferredItem<BlockItem> ENHANCED_GUIDE = ITEMS.registerSimpleBlockItem(ModBlocks.ENHANCED_GUIDE);
    public static final DeferredItem<BlockItem> CANVAS = ITEMS.registerSimpleBlockItem(ModBlocks.CANVAS);
    public static final DeferredItem<BlockItem> PAINT_MIXER = ITEMS.registerSimpleBlockItem(ModBlocks.PAINT_MIXER);
    public static final DeferredItem<BlockItem> SKY_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.SKY_BLOCK);
    public static final DeferredItem<BlockItem> INVERTED_SKY_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.INVERTED_SKY_BLOCK);
    public static final DeferredItem<TrophyBlockItem> TROPHY = ITEMS.registerItem(
        "trophy", properties -> new TrophyBlockItem(ModBlocks.TROPHY.get(), properties), properties -> properties.stacksTo(16)
    );
    public static final DeferredItem<PaintCanItem> PAINT_CAN = ITEMS.registerItem(
        "paint_can", PaintCanItem::new, properties -> properties.stacksTo(1)
    );
    public static final DeferredItem<PaintBrushItem> PAINT_BRUSH = ITEMS.registerItem(
        "paint_brush", PaintBrushItem::new, properties -> properties.stacksTo(1)
    );
    public static final DeferredItem<SqueegeeItem> SQUEEGEE = ITEMS.registerItem(
        "squeegee", SqueegeeItem::new, properties -> properties.stacksTo(1)
    );
    public static final DeferredItem<BlockItem> XP_BOTTLER = ITEMS.registerSimpleBlockItem(ModBlocks.XP_BOTTLER);
    public static final DeferredItem<BlockItem> AUTO_ANVIL = ITEMS.registerSimpleBlockItem(ModBlocks.AUTO_ANVIL);
    public static final DeferredItem<BlockItem> AUTO_ENCHANTMENT_TABLE = ITEMS.registerSimpleBlockItem(ModBlocks.AUTO_ENCHANTMENT_TABLE);
    public static final DeferredItem<BlockItem> SPRINKLER = ITEMS.registerSimpleBlockItem(ModBlocks.SPRINKLER);
    public static final DeferredItem<BlockItem> BLOCK_BREAKER = ITEMS.registerSimpleBlockItem(ModBlocks.BLOCK_BREAKER);
    public static final DeferredItem<BlockItem> BLOCK_PLACER = ITEMS.registerSimpleBlockItem(ModBlocks.BLOCK_PLACER);
    public static final DeferredItem<BlockItem> ITEM_CANNON = ITEMS.registerSimpleBlockItem(ModBlocks.ITEM_CANNON);
    public static final DeferredItem<BlockItem> BIG_BUTTON = ITEMS.registerSimpleBlockItem(ModBlocks.BIG_BUTTON);
    public static final DeferredItem<BlockItem> TARGET = ITEMS.registerSimpleBlockItem(ModBlocks.TARGET);
    public static final DeferredItem<BlockItem> PATH = ITEMS.registerSimpleBlockItem(ModBlocks.PATH);
    public static final DeferredItem<BlockItem> ROPE_LADDER = ITEMS.registerSimpleBlockItem(ModBlocks.ROPE_LADDER);
    public static final DeferredItem<BlockItem> SLIMALIZER = ITEMS.registerSimpleBlockItem(ModBlocks.SLIMALIZER);
    public static final DeferredItem<BlockItem> HEAL_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.HEAL_BLOCK);
    public static final DeferredItem<BlockItem> PROJECTOR = ITEMS.registerSimpleBlockItem(ModBlocks.PROJECTOR);
    public static final DeferredItem<PointerItem> POINTER = ITEMS.registerItem(
        "pointer", PointerItem::new, properties -> properties.stacksTo(1)
    );
    public static final DeferredItem<GoldenEggItem> GOLDEN_EGG = ITEMS.registerItem(
        "golden_egg", GoldenEggItem::new, properties -> properties.stacksTo(16)
    );
    public static final DeferredItem<CursorItem> CURSOR = ITEMS.registerItem(
        "cursor", CursorItem::new, properties -> properties.stacksTo(1)
    );
    public static final DeferredItem<SonicGlassesItem> SONIC_GLASSES = ITEMS.registerItem(
        "sonic_glasses", SonicGlassesItem::new, properties -> properties.stacksTo(1).equippable(EquipmentSlot.HEAD)
    );
    public static final DeferredItem<CartographerItem> CARTOGRAPHER = ITEMS.registerItem(
        "cartographer", CartographerItem::new, properties -> properties.stacksTo(1)
    );
    public static final DeferredItem<Item> GLIDER_WING = ITEMS.registerSimpleItem("glider_wing");
    public static final DeferredItem<HangGliderItem> HANG_GLIDER = ITEMS.registerItem(
        "hang_glider",
        HangGliderItem::new,
        properties -> properties.stacksTo(1)
    );
    public static final DeferredItem<LuggageItem> LUGGAGE = ITEMS.registerItem(
        "luggage",
        LuggageItem::new,
        properties -> properties.stacksTo(1)
    );
    public static final DeferredItem<SleepingBagItem> SLEEPING_BAG = ITEMS.registerItem(
        "sleeping_bag",
        SleepingBagItem::new,
        properties -> properties.stacksTo(1)
    );
    public static final DeferredItem<DevNullItem> DEV_NULL = ITEMS.registerItem(
        "dev_null",
        DevNullItem::new,
        properties -> properties.stacksTo(1)
    );

    private ModItems() {}

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
