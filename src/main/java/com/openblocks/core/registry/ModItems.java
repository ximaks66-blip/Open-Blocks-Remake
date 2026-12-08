package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.devnull.DevNullItem;
import com.openblocks.feature.glider.HangGliderItem;
import com.openblocks.feature.luggage.LuggageItem;
import com.openblocks.feature.paint.PaintBrushItem;
import com.openblocks.feature.paint.PaintCanItem;
import com.openblocks.feature.paint.SqueegeeItem;
import com.openblocks.feature.sleepingbag.SleepingBagItem;
import com.openblocks.feature.sponge.SpongeOnAStickItem;
import com.openblocks.feature.tank.TankBlockItem;
import com.openblocks.feature.trophy.TrophyBlockItem;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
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

    static {
        EnumMap<DyeColor, BlockItem> elevatorItems = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            elevatorItems.put(color, registerBlockItem(color.getName() + "_elevator", ModBlocks.ELEVATORS.get(color)));
        }
        ELEVATOR_ITEMS = Collections.unmodifiableMap(elevatorItems);

        SPONGE = registerBlockItem("sponge", ModBlocks.SPONGE);
        SPONGE_ON_A_STICK = register("sponge_on_a_stick", new SpongeOnAStickItem(new Item.Properties().durability(256)));
        FAN = registerBlockItem("fan", ModBlocks.FAN);
        BEAR_TRAP = registerBlockItem("bear_trap", ModBlocks.BEAR_TRAP);

        LIQUID_XP_BUCKET = register(
            "liquid_xp_bucket",
            new BucketItem(ModFluids.LIQUID_XP_STILL, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1))
        );
        TANK = register("tank", new TankBlockItem(ModBlocks.TANK, new Item.Properties()));
        VACUUM_HOPPER = registerBlockItem("vacuum_hopper", ModBlocks.VACUUM_HOPPER);
        XP_DRAIN = registerBlockItem("xp_drain", ModBlocks.XP_DRAIN);
        XP_SHOWER = registerBlockItem("xp_shower", ModBlocks.XP_SHOWER);

        GRAVE = registerBlockItem("grave", ModBlocks.GRAVE);
        GLIDER_WING = register("glider_wing", new Item(new Item.Properties()));
        HANG_GLIDER = register("hang_glider", new HangGliderItem(new Item.Properties().stacksTo(1)));
        LUGGAGE = register("luggage", new LuggageItem(new Item.Properties().stacksTo(1)));
        SLEEPING_BAG = register("sleeping_bag", new SleepingBagItem(new Item.Properties().stacksTo(1)));
        DEV_NULL = register("dev_null", new DevNullItem(new Item.Properties().stacksTo(1)));

        BUILDING_GUIDE = registerBlockItem("building_guide", ModBlocks.BUILDING_GUIDE);
        ENHANCED_BUILDING_GUIDE = registerBlockItem("enhanced_building_guide", ModBlocks.ENHANCED_BUILDING_GUIDE);
        CANVAS = registerBlockItem("canvas", ModBlocks.CANVAS);
        PAINT_MIXER = registerBlockItem("paint_mixer", ModBlocks.PAINT_MIXER);
        PAINT_CAN = register("paint_can", new PaintCanItem(new Item.Properties().stacksTo(1)));
        PAINT_BRUSH = register("paint_brush", new PaintBrushItem(new Item.Properties().stacksTo(1)));
        SQUEEGEE = register("squeegee", new SqueegeeItem(new Item.Properties().stacksTo(1)));
        SKY_BLOCK = registerBlockItem("sky_block", ModBlocks.SKY_BLOCK);
        INVERTED_SKY_BLOCK = registerBlockItem("inverted_sky_block", ModBlocks.INVERTED_SKY_BLOCK);
        TROPHY = register("trophy", new TrophyBlockItem(ModBlocks.TROPHY, new Item.Properties()));
    }

    private ModItems() {}

    private static BlockItem registerBlockItem(String name, Block block) {
        return register(name, new BlockItem(block, new Item.Properties()));
    }

    private static <T extends Item> T register(String name, T item) {
        return Registry.register(BuiltInRegistries.ITEM, OpenBlocks.id(name), item);
    }

    public static void init() {}
}
