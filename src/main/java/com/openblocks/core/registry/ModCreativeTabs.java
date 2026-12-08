package com.openblocks.core.registry;

import com.openblocks.Config;
import com.openblocks.OpenBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.openblocks.feature.paint.PaintCanItem;
import com.openblocks.feature.trophy.TrophyBlockItem;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, OpenBlocks.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB =
        CREATIVE_TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.openblocks.main"))
            .icon(() -> new ItemStack(ModItems.ELEVATOR_ITEMS.get(DyeColor.WHITE).get()))
            .displayItems((parameters, output) -> {
                if (Config.isFeatureEnabled("elevator")) {
                    for (DyeColor color : DyeColor.values()) {
                        output.accept(ModItems.ELEVATOR_ITEMS.get(color).get());
                    }
                }
                if (Config.isFeatureEnabled("sponge")) {
                    output.accept(ModItems.SPONGE.get());
                }
                if (Config.isFeatureEnabled("sponge_on_a_stick")) {
                    output.accept(ModItems.SPONGE_ON_A_STICK.get());
                }
                if (Config.isFeatureEnabled("fan")) {
                    output.accept(ModItems.FAN.get());
                }
                if (Config.isFeatureEnabled("bear_trap")) {
                    output.accept(ModItems.BEAR_TRAP.get());
                }
                if (Config.isFeatureEnabled("liquid_xp")) {
                    output.accept(ModItems.XP_BUCKET.get());
                }
                if (Config.isFeatureEnabled("tank")) {
                    output.accept(ModItems.TANK.get());
                }
                if (Config.isFeatureEnabled("vacuum_hopper")) {
                    output.accept(ModItems.VACUUM_HOPPER.get());
                }
                if (Config.isFeatureEnabled("xp_drain")) {
                    output.accept(ModItems.XP_DRAIN.get());
                }
                if (Config.isFeatureEnabled("xp_shower")) {
                    output.accept(ModItems.XP_SHOWER.get());
                }
                if (Config.isFeatureEnabled("grave")) {
                    output.accept(ModItems.GRAVE.get());
                }
                if (Config.isFeatureEnabled("hang_glider")) {
                    output.accept(ModItems.GLIDER_WING.get());
                    output.accept(ModItems.HANG_GLIDER.get());
                }
                if (Config.isFeatureEnabled("luggage")) {
                    output.accept(ModItems.LUGGAGE.get());
                }
                if (Config.isFeatureEnabled("sleeping_bag")) {
                    output.accept(ModItems.SLEEPING_BAG.get());
                }
                if (Config.isFeatureEnabled("dev_null")) {
                    output.accept(ModItems.DEV_NULL.get());
                }
                if (Config.isFeatureEnabled("building_guide")) {
                    output.accept(ModItems.GUIDE.get());
                    output.accept(ModItems.ENHANCED_GUIDE.get());
                }
                if (Config.isFeatureEnabled("canvas")) {
                    output.accept(ModItems.CANVAS.get());
                    output.accept(ModItems.PAINT_MIXER.get());
                    output.accept(PaintCanItem.createFilled(0xFFFFFF, PaintCanItem.getDefaultCapacity()));
                    output.accept(ModItems.PAINT_BRUSH.get());
                    output.accept(ModItems.SQUEEGEE.get());
                }
                if (Config.isFeatureEnabled("sky_blocks")) {
                    output.accept(ModItems.SKY_BLOCK.get());
                    output.accept(ModItems.INVERTED_SKY_BLOCK.get());
                }
                if (Config.isFeatureEnabled("trophy")) {
                    for (net.minecraft.resources.ResourceLocation id : TrophyBlockItem.CLASSIC_TROPHIES) {
                        output.accept(TrophyBlockItem.createStack(id));
                    }
                }
                if (Config.isFeatureEnabled("xp_bottler")) {
                    output.accept(ModItems.XP_BOTTLER.get());
                }
                if (Config.isFeatureEnabled("auto_anvil")) {
                    output.accept(ModItems.AUTO_ANVIL.get());
                }
                if (Config.isFeatureEnabled("auto_enchantment_table")) {
                    output.accept(ModItems.AUTO_ENCHANTMENT_TABLE.get());
                }
                if (Config.isFeatureEnabled("sprinkler")) {
                    output.accept(ModItems.SPRINKLER.get());
                }
                if (Config.isFeatureEnabled("block_breaker")) {
                    output.accept(ModItems.BLOCK_BREAKER.get());
                }
                if (Config.isFeatureEnabled("block_placer")) {
                    output.accept(ModItems.BLOCK_PLACER.get());
                }
                if (Config.isFeatureEnabled("item_cannon")) {
                    output.accept(ModItems.ITEM_CANNON.get());
                    output.accept(ModItems.POINTER.get());
                }
                if (Config.isFeatureEnabled("big_button")) {
                    output.accept(ModItems.BIG_BUTTON.get());
                }
                if (Config.isFeatureEnabled("target")) {
                    output.accept(ModItems.TARGET.get());
                }
                if (Config.isFeatureEnabled("path")) {
                    output.accept(ModItems.PATH.get());
                }
                if (Config.isFeatureEnabled("rope_ladder")) {
                    output.accept(ModItems.ROPE_LADDER.get());
                }
                if (Config.isFeatureEnabled("slimalizer")) {
                    output.accept(ModItems.SLIMALIZER.get());
                }
                if (Config.isFeatureEnabled("heal_block")) {
                    output.accept(ModItems.HEAL_BLOCK.get());
                }
                if (Config.isFeatureEnabled("golden_egg")) {
                    output.accept(ModItems.GOLDEN_EGG.get());
                }
                if (Config.isFeatureEnabled("cursor")) {
                    output.accept(ModItems.CURSOR.get());
                }
                if (Config.isFeatureEnabled("sonic_glasses")) {
                    output.accept(ModItems.SONIC_GLASSES.get());
                }
                if (Config.isFeatureEnabled("height_map")) {
                    output.accept(ModItems.CARTOGRAPHER.get());
                    output.accept(ModItems.PROJECTOR.get());
                }
            })
            .build());

    private ModCreativeTabs() {}

    public static void register(IEventBus modEventBus) {
        CREATIVE_TABS.register(modEventBus);
    }
}
