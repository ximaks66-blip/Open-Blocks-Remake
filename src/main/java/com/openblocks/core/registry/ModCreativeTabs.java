package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.OpenBlocksConfig;
import com.openblocks.feature.trophy.TrophyBlockItem;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

/**
 * Creative mode tab registration respecting {@link OpenBlocksConfig} feature flags.
 */
public final class ModCreativeTabs {
    public static final ResourceKey<CreativeModeTab> MAIN_TAB_KEY =
        ResourceKey.create(Registries.CREATIVE_MODE_TAB, OpenBlocks.id("main"));

    public static final CreativeModeTab MAIN = Registry.register(
        BuiltInRegistries.CREATIVE_MODE_TAB,
        MAIN_TAB_KEY,
        FabricCreativeModeTab.builder()
            .title(Component.translatable("itemGroup.openblocks.main"))
            .icon(() -> new ItemStack(ModItems.ELEVATOR_ITEMS.get(DyeColor.WHITE)))
            .displayItems((parameters, output) -> {
                if (OpenBlocksConfig.isFeatureEnabled("elevator")) {
                    for (DyeColor color : DyeColor.values()) {
                        output.accept(ModItems.ELEVATOR_ITEMS.get(color));
                    }
                }
                if (OpenBlocksConfig.isFeatureEnabled("sponge")) {
                    output.accept(ModItems.SPONGE);
                }
                if (OpenBlocksConfig.isFeatureEnabled("sponge")
                    && OpenBlocksConfig.isFeatureEnabled("sponge_on_a_stick")) {
                    output.accept(ModItems.SPONGE_ON_A_STICK);
                }
                if (OpenBlocksConfig.isFeatureEnabled("fan")) {
                    output.accept(ModItems.FAN);
                }
                if (OpenBlocksConfig.isFeatureEnabled("bear_trap")) {
                    output.accept(ModItems.BEAR_TRAP);
                }
                if (OpenBlocksConfig.isFeatureEnabled("liquid_xp")) {
                    output.accept(ModItems.LIQUID_XP_BUCKET);
                }
                if (OpenBlocksConfig.isFeatureEnabled("tank")) {
                    output.accept(ModItems.TANK);
                }
                if (OpenBlocksConfig.isFeatureEnabled("vacuum_hopper")) {
                    output.accept(ModItems.VACUUM_HOPPER);
                }
                if (OpenBlocksConfig.isFeatureEnabled("xp_drain")) {
                    output.accept(ModItems.XP_DRAIN);
                }
                if (OpenBlocksConfig.isFeatureEnabled("xp_shower")) {
                    output.accept(ModItems.XP_SHOWER);
                }
                if (OpenBlocksConfig.isFeatureEnabled("grave")) {
                    output.accept(ModItems.GRAVE);
                }
                if (OpenBlocksConfig.isFeatureEnabled("hang_glider")) {
                    output.accept(ModItems.GLIDER_WING);
                    output.accept(ModItems.HANG_GLIDER);
                }
                if (OpenBlocksConfig.isFeatureEnabled("luggage")) {
                    output.accept(ModItems.LUGGAGE);
                }
                if (OpenBlocksConfig.isFeatureEnabled("sleeping_bag")) {
                    output.accept(ModItems.SLEEPING_BAG);
                }
                if (OpenBlocksConfig.isFeatureEnabled("dev_null")) {
                    output.accept(ModItems.DEV_NULL);
                }
                if (OpenBlocksConfig.isFeatureEnabled("building_guide")) {
                    output.accept(ModItems.BUILDING_GUIDE);
                    output.accept(ModItems.ENHANCED_BUILDING_GUIDE);
                }
                if (OpenBlocksConfig.isFeatureEnabled("canvas")) {
                    output.accept(ModItems.CANVAS);
                    output.accept(ModItems.PAINT_CAN);
                    output.accept(ModItems.PAINT_BRUSH);
                    output.accept(ModItems.SQUEEGEE);
                }
                if (OpenBlocksConfig.isFeatureEnabled("paint_mixer")) {
                    output.accept(ModItems.PAINT_MIXER);
                }
                if (OpenBlocksConfig.isFeatureEnabled("sky_blocks")) {
                    output.accept(ModItems.SKY_BLOCK);
                    output.accept(ModItems.INVERTED_SKY_BLOCK);
                }
                if (OpenBlocksConfig.isFeatureEnabled("trophy")) {
                    for (var entityId : TrophyBlockItem.CLASSIC_TROPHIES) {
                        output.accept(TrophyBlockItem.createStack(entityId));
                    }
                }
                if (OpenBlocksConfig.isFeatureEnabled("xp_bottler")) {
                    output.accept(ModItems.XP_BOTTLER);
                }
                if (OpenBlocksConfig.isFeatureEnabled("auto_anvil")) {
                    output.accept(ModItems.AUTO_ANVIL);
                }
                if (OpenBlocksConfig.isFeatureEnabled("auto_enchantment_table")) {
                    output.accept(ModItems.AUTO_ENCHANTMENT_TABLE);
                }
                if (OpenBlocksConfig.isFeatureEnabled("sprinkler")) {
                    output.accept(ModItems.SPRINKLER);
                }
                if (OpenBlocksConfig.isFeatureEnabled("block_breaker")) {
                    output.accept(ModItems.BLOCK_BREAKER);
                }
                if (OpenBlocksConfig.isFeatureEnabled("block_placer")) {
                    output.accept(ModItems.BLOCK_PLACER);
                }
                if (OpenBlocksConfig.isFeatureEnabled("item_cannon")) {
                    output.accept(ModItems.ITEM_CANNON);
                    output.accept(ModItems.POINTER);
                }
                if (OpenBlocksConfig.isFeatureEnabled("big_button")) {
                    output.accept(ModItems.BIG_BUTTON);
                }
                if (OpenBlocksConfig.isFeatureEnabled("target")) {
                    output.accept(ModItems.TARGET);
                }
                if (OpenBlocksConfig.isFeatureEnabled("path")) {
                    output.accept(ModItems.PATH);
                }
                if (OpenBlocksConfig.isFeatureEnabled("rope_ladder")) {
                    output.accept(ModItems.ROPE_LADDER);
                }
                if (OpenBlocksConfig.isFeatureEnabled("slimalizer")) {
                    output.accept(ModItems.SLIMALIZER);
                }
                if (OpenBlocksConfig.isFeatureEnabled("heal_block")) {
                    output.accept(ModItems.HEAL_BLOCK);
                }
                if (OpenBlocksConfig.isFeatureEnabled("golden_egg")) {
                    output.accept(ModItems.GOLDEN_EGG);
                }
                if (OpenBlocksConfig.isFeatureEnabled("cursor")) {
                    output.accept(ModItems.CURSOR);
                }
                if (OpenBlocksConfig.isFeatureEnabled("sonic_glasses")) {
                    output.accept(ModItems.SONIC_GLASSES);
                }
                if (OpenBlocksConfig.isFeatureEnabled("height_map")) {
                    output.accept(ModItems.CARTOGRAPHER);
                    output.accept(ModItems.PROJECTOR);
                }
            })
            .build()
    );

    private ModCreativeTabs() {}

    public static void init() {}
}
