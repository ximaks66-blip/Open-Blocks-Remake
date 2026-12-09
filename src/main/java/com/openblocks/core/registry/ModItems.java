package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.devnull.DevNullItem;
import com.openblocks.feature.gadgets.CartographerItem;
import com.openblocks.feature.gadgets.CursorItem;
import com.openblocks.feature.gadgets.GoldenEggItem;
import com.openblocks.feature.gadgets.SonicGlassesItem;
import com.openblocks.feature.glider.HangGliderItem;
import com.openblocks.feature.luggage.LuggageItem;
import com.openblocks.feature.paint.PaintBrushItem;
import com.openblocks.feature.paint.PaintCanItem;
import com.openblocks.feature.paint.SqueegeeItem;
import com.openblocks.feature.sleepingbag.SleepingBagItem;
import com.openblocks.feature.sponge.SpongeOnAStickItem;
import com.openblocks.feature.tank.TankBlockItem;
import com.openblocks.feature.trophy.TrophyBlockItem;
import com.openblocks.feature.utility.PointerItem;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/**
 * Central item registry for OpenBlocks Modern (Fabric 1.21.1).
 */
public final class ModItems {
    public static final Map<DyeColor, BlockItem> ELEVATOR_ITEMS;
    public static final BlockItem SPONGE;
    public static final Item SPONGE_ON_A_STICK;
    public static final BlockItem FAN;
    public static final BlockItem BEAR_TRAP;

    public static final Item LIQUID_XP_BUCKET;
    public static final TankBlockItem TANK;
    public static final BlockItem VACUUM_HOPPER;
    public static final BlockItem XP_DRAIN;
    public static final BlockItem XP_SHOWER;

    public static final BlockItem GRAVE;
    public static final Item GLIDER_WING;
    public static final Item HANG_GLIDER;
    public static final Item LUGGAGE;
    public static final Item SLEEPING_BAG;
    public static final Item DEV_NULL;

    public static final BlockItem BUILDING_GUIDE;
    public static final BlockItem ENHANCED_BUILDING_GUIDE;
    public static final BlockItem CANVAS;
    public static final BlockItem PAINT_MIXER;
    public static final Item PAINT_CAN;
    public static final Item PAINT_BRUSH;
    public static final Item SQUEEGEE;
    public static final BlockItem SKY_BLOCK;
    public static final BlockItem INVERTED_SKY_BLOCK;
    public static final TrophyBlockItem TROPHY;

    public static final BlockItem XP_BOTTLER;
    public static final BlockItem AUTO_ANVIL;
    public static final BlockItem AUTO_ENCHANTMENT_TABLE;
    public static final BlockItem SPRINKLER;
    public static final BlockItem BLOCK_BREAKER;
    public static final BlockItem BLOCK_PLACER;
    public static final BlockItem ITEM_CANNON;
    public static final Item POINTER;
    public static final BlockItem BIG_BUTTON;
    public static final BlockItem TARGET;
    public static final BlockItem PATH;
    public static final BlockItem ROPE_LADDER;
    public static final BlockItem SLIMALIZER;
    public static final BlockItem HEAL_BLOCK;
    public static final Item GOLDEN_EGG;
    public static final Item CURSOR;
    public static final Item SONIC_GLASSES;
    public static final Item CARTOGRAPHER;
    public static final BlockItem PROJECTOR;

    static {
        EnumMap<DyeColor, BlockItem> elevatorItems = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            elevatorItems.put(color, registerBlockItem(color.getName() + "_elevator", ModBlocks.ELEVATORS.get(color)));
        }
        ELEVATOR_ITEMS = Collections.unmodifiableMap(elevatorItems);

        SPONGE = registerBlockItem("sponge", ModBlocks.SPONGE);
        SPONGE_ON_A_STICK = register("sponge_on_a_stick", new SpongeOnAStickItem(itemProperties("sponge_on_a_stick").durability(256)));
        FAN = registerBlockItem("fan", ModBlocks.FAN);
        BEAR_TRAP = registerBlockItem("bear_trap", ModBlocks.BEAR_TRAP);

        LIQUID_XP_BUCKET = register(
            "liquid_xp_bucket",
            new BucketItem(ModFluids.LIQUID_XP_STILL, itemProperties("liquid_xp_bucket").craftRemainder(Items.BUCKET).stacksTo(1))
        );
        TANK = register("tank", new TankBlockItem(ModBlocks.TANK, itemProperties("tank")));
        VACUUM_HOPPER = registerBlockItem("vacuum_hopper", ModBlocks.VACUUM_HOPPER);
        XP_DRAIN = registerBlockItem("xp_drain", ModBlocks.XP_DRAIN);
        XP_SHOWER = registerBlockItem("xp_shower", ModBlocks.XP_SHOWER);

        GRAVE = registerBlockItem("grave", ModBlocks.GRAVE);
        GLIDER_WING = register("glider_wing", new Item(itemProperties("glider_wing")));
        HANG_GLIDER = register("hang_glider", new HangGliderItem(itemProperties("hang_glider").stacksTo(1)));
        LUGGAGE = register("luggage", new LuggageItem(itemProperties("luggage").stacksTo(1)));
        SLEEPING_BAG = register("sleeping_bag", new SleepingBagItem(itemProperties("sleeping_bag").stacksTo(1)));
        DEV_NULL = register("dev_null", new DevNullItem(itemProperties("dev_null").stacksTo(1)));

        BUILDING_GUIDE = registerBlockItem("building_guide", ModBlocks.BUILDING_GUIDE);
        ENHANCED_BUILDING_GUIDE = registerBlockItem("enhanced_building_guide", ModBlocks.ENHANCED_BUILDING_GUIDE);
        CANVAS = registerBlockItem("canvas", ModBlocks.CANVAS);
        PAINT_MIXER = registerBlockItem("paint_mixer", ModBlocks.PAINT_MIXER);
        PAINT_CAN = register("paint_can", new PaintCanItem(itemProperties("paint_can").stacksTo(1)));
        PAINT_BRUSH = register("paint_brush", new PaintBrushItem(itemProperties("paint_brush").stacksTo(1)));
        SQUEEGEE = register("squeegee", new SqueegeeItem(itemProperties("squeegee").stacksTo(1)));
        SKY_BLOCK = registerBlockItem("sky_block", ModBlocks.SKY_BLOCK);
        INVERTED_SKY_BLOCK = registerBlockItem("inverted_sky_block", ModBlocks.INVERTED_SKY_BLOCK);
        TROPHY = register("trophy", new TrophyBlockItem(ModBlocks.TROPHY, itemProperties("trophy")));

        XP_BOTTLER = registerBlockItem("xp_bottler", ModBlocks.XP_BOTTLER);
        AUTO_ANVIL = registerBlockItem("auto_anvil", ModBlocks.AUTO_ANVIL);
        AUTO_ENCHANTMENT_TABLE = registerBlockItem("auto_enchantment_table", ModBlocks.AUTO_ENCHANTMENT_TABLE);
        SPRINKLER = registerBlockItem("sprinkler", ModBlocks.SPRINKLER);
        BLOCK_BREAKER = registerBlockItem("block_breaker", ModBlocks.BLOCK_BREAKER);
        BLOCK_PLACER = registerBlockItem("block_placer", ModBlocks.BLOCK_PLACER);
        ITEM_CANNON = registerBlockItem("item_cannon", ModBlocks.ITEM_CANNON);
        POINTER = register("pointer", new PointerItem(itemProperties("pointer").stacksTo(1)));
        BIG_BUTTON = registerBlockItem("big_button", ModBlocks.BIG_BUTTON);
        TARGET = registerBlockItem("target", ModBlocks.TARGET);
        PATH = registerBlockItem("path", ModBlocks.PATH);
        ROPE_LADDER = registerBlockItem("rope_ladder", ModBlocks.ROPE_LADDER);
        SLIMALIZER = registerBlockItem("slimalizer", ModBlocks.SLIMALIZER);
        HEAL_BLOCK = registerBlockItem("heal_block", ModBlocks.HEAL_BLOCK);
        GOLDEN_EGG = register("golden_egg", new GoldenEggItem(itemProperties("golden_egg").stacksTo(16)));
        CURSOR = register("cursor", new CursorItem(itemProperties("cursor").stacksTo(1)));
        SONIC_GLASSES = register("sonic_glasses", new SonicGlassesItem(itemProperties("sonic_glasses").stacksTo(1)));
        CARTOGRAPHER = register("cartographer", new CartographerItem(itemProperties("cartographer").stacksTo(1)));
        PROJECTOR = registerBlockItem("projector", ModBlocks.PROJECTOR);
    }

    private ModItems() {}

    private static BlockItem registerBlockItem(String name, Block block) {
        return register(name, new BlockItem(block, itemProperties(name)));
    }

    /** Assigns the registry key before Item construction; Minecraft 26.1 requires it for description/model IDs. */
    public static Item.Properties itemProperties(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, OpenBlocks.id(name)));
    }

    private static <T extends Item> T register(String name, T item) {
        return Registry.register(BuiltInRegistries.ITEM, OpenBlocks.id(name), item);
    }

    public static void init() {}
}
