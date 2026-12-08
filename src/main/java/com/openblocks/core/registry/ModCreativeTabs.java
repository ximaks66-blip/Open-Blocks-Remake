package com.openblocks.core.registry;

import com.openblocks.OpenBlocks;
import com.openblocks.OpenBlocksConfig;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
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
        FabricItemGroup.builder()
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
            })
            .build()
    );

    private ModCreativeTabs() {}

    public static void init() {}
}
