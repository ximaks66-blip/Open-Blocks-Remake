package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.sponge.SpongeOnAStickItem;
import com.openblocks.feature.tank.TankBlockItem;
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
