package com.openblocks.datagen;

import com.openblocks.OpenBlocks;
import com.openblocks.core.condition.FeatureEnabledResourceCondition;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Generates conditional Stage 1–3 recipes gated by {@code openblocks:feature_enabled}.
 */
public class ModRecipeProvider extends FabricRecipeProvider {
    public ModRecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    public void buildRecipes(RecipeOutput exporter) {
        // === Stage 1 ===
        RecipeOutput elevatorOut = withConditions(exporter, new FeatureEnabledResourceCondition("elevator"));
        for (DyeColor color : DyeColor.values()) {
            Item wool = woolForColor(color);
            Item elevatorItem = ModItems.ELEVATOR_ITEMS.get(color);

            ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, elevatorItem)
                .group("openblocks:elevator")
                .pattern("www")
                .pattern("wew")
                .pattern("www")
                .define('w', wool)
                .define('e', Items.ENDER_PEARL)
                .unlockedBy("has_ender_pearl", has(Items.ENDER_PEARL))
                .save(elevatorOut, OpenBlocks.id(color.getName() + "_elevator"));

            ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, elevatorItem)
                .group("openblocks:elevator_redye")
                .requires(ModTags.Items.ELEVATORS)
                .requires(DyeItem.byColor(color))
                .unlockedBy("has_elevator", has(ModTags.Items.ELEVATORS))
                .save(elevatorOut, OpenBlocks.id(color.getName() + "_elevator_redye"));
        }

        RecipeOutput spongeOut = withConditions(exporter, new FeatureEnabledResourceCondition("sponge"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SPONGE)
            .requires(ItemTags.WOOL)
            .requires(ConventionalItemTags.SLIME_BALLS)
            .unlockedBy("has_slime_ball", has(ConventionalItemTags.SLIME_BALLS))
            .save(spongeOut, OpenBlocks.id("sponge"));

        RecipeOutput spongeStickOut = withConditions(
            exporter,
            new FeatureEnabledResourceCondition("sponge"),
            new FeatureEnabledResourceCondition("sponge_on_a_stick")
        );
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.SPONGE_ON_A_STICK)
            .pattern("s")
            .pattern("w")
            .pattern("w")
            .define('s', ModItems.SPONGE)
            .define('w', ConventionalItemTags.WOODEN_RODS)
            .unlockedBy("has_sponge", has(ModItems.SPONGE))
            .save(spongeStickOut, OpenBlocks.id("sponge_on_a_stick"));

        RecipeOutput fanOut = withConditions(exporter, new FeatureEnabledResourceCondition("fan"));
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.FAN)
            .pattern("f")
            .pattern("i")
            .pattern("s")
            .define('f', Items.IRON_BARS)
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('s', Items.STONE_SLAB)
            .unlockedBy("has_iron_ingot", has(ConventionalItemTags.IRON_INGOTS))
            .save(fanOut, OpenBlocks.id("fan"));

        RecipeOutput bearTrapOut = withConditions(exporter, new FeatureEnabledResourceCondition("bear_trap"));
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.BEAR_TRAP)
            .pattern("fif")
            .pattern("fif")
            .pattern("fif")
            .define('f', Items.IRON_BARS)
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .unlockedBy("has_iron_ingot", has(ConventionalItemTags.IRON_INGOTS))
            .save(bearTrapOut, OpenBlocks.id("bear_trap"));

        // === Stage 2 ===
        RecipeOutput tankOut = withConditions(exporter, new FeatureEnabledResourceCondition("tank"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TANK, 2)
            .pattern("ogo")
            .pattern("ggg")
            .pattern("ogo")
            .define('o', ConventionalItemTags.OBSIDIANS)
            .define('g', ConventionalItemTags.GLASS_PANES)
            .unlockedBy("has_obsidian", has(ConventionalItemTags.OBSIDIANS))
            .save(tankOut, OpenBlocks.id("tank"));

        RecipeOutput vacuumOut = withConditions(exporter, new FeatureEnabledResourceCondition("vacuum_hopper"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModItems.VACUUM_HOPPER)
            .requires(Items.HOPPER)
            .requires(ConventionalItemTags.OBSIDIANS)
            .requires(Items.ENDER_EYE)
            .unlockedBy("has_hopper", has(Items.HOPPER))
            .save(vacuumOut, OpenBlocks.id("vacuum_hopper"));

        RecipeOutput xpDrainOut = withConditions(exporter, new FeatureEnabledResourceCondition("xp_drain"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.XP_DRAIN)
            .pattern("iii")
            .pattern("iii")
            .pattern("iii")
            .define('i', Items.IRON_BARS)
            .unlockedBy("has_iron_bars", has(Items.IRON_BARS))
            .save(xpDrainOut, OpenBlocks.id("xp_drain"));

        RecipeOutput xpShowerOut = withConditions(exporter, new FeatureEnabledResourceCondition("xp_shower"));
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.XP_SHOWER)
            .pattern("iii")
            .pattern("  o")
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('o', ConventionalItemTags.OBSIDIANS)
            .unlockedBy("has_obsidian", has(ConventionalItemTags.OBSIDIANS))
            .save(xpShowerOut, OpenBlocks.id("xp_shower"));

        // === Stage 3 ===
        RecipeOutput gliderOut = withConditions(exporter, new FeatureEnabledResourceCondition("hang_glider"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.GLIDER_WING)
            .pattern(" sl")
            .pattern("sll")
            .pattern("lll")
            .define('s', ConventionalItemTags.WOODEN_RODS)
            .define('l', Items.LEATHER)
            .unlockedBy("has_leather", has(Items.LEATHER))
            .save(gliderOut, OpenBlocks.id("glider_wing"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.HANG_GLIDER)
            .pattern("wsw")
            .define('w', ModItems.GLIDER_WING)
            .define('s', ConventionalItemTags.WOODEN_RODS)
            .unlockedBy("has_glider_wing", has(ModItems.GLIDER_WING))
            .save(gliderOut, OpenBlocks.id("hang_glider"));

        RecipeOutput luggageOut = withConditions(exporter, new FeatureEnabledResourceCondition("luggage"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LUGGAGE)
            .pattern("sds")
            .pattern("scs")
            .pattern("sss")
            .define('s', ConventionalItemTags.WOODEN_RODS)
            .define('d', ConventionalItemTags.DIAMOND_GEMS)
            .define('c', ConventionalItemTags.WOODEN_CHESTS)
            .unlockedBy("has_diamond", has(ConventionalItemTags.DIAMOND_GEMS))
            .save(luggageOut, OpenBlocks.id("luggage"));

        RecipeOutput sleepingBagOut = withConditions(exporter, new FeatureEnabledResourceCondition("sleeping_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SLEEPING_BAG)
            .pattern("cc ")
            .pattern("www")
            .pattern("ccw")
            .define('c', ItemTags.WOOL_CARPETS)
            .define('w', ItemTags.WOOL)
            .unlockedBy("has_wool", has(ItemTags.WOOL))
            .save(sleepingBagOut, OpenBlocks.id("sleeping_bag"));

        RecipeOutput devNullOut = withConditions(exporter, new FeatureEnabledResourceCondition("dev_null"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, ModItems.DEV_NULL)
            .requires(ConventionalItemTags.COBBLESTONES)
            .requires(Items.APPLE)
            .unlockedBy("has_cobblestone", has(ConventionalItemTags.COBBLESTONES))
            .save(devNullOut, OpenBlocks.id("dev_null"));
    }

    private static Item woolForColor(DyeColor color) {
        return switch (color) {
            case WHITE -> Items.WHITE_WOOL;
            case ORANGE -> Items.ORANGE_WOOL;
            case MAGENTA -> Items.MAGENTA_WOOL;
            case LIGHT_BLUE -> Items.LIGHT_BLUE_WOOL;
            case YELLOW -> Items.YELLOW_WOOL;
            case LIME -> Items.LIME_WOOL;
            case PINK -> Items.PINK_WOOL;
            case GRAY -> Items.GRAY_WOOL;
            case LIGHT_GRAY -> Items.LIGHT_GRAY_WOOL;
            case CYAN -> Items.CYAN_WOOL;
            case PURPLE -> Items.PURPLE_WOOL;
            case BLUE -> Items.BLUE_WOOL;
            case BROWN -> Items.BROWN_WOOL;
            case GREEN -> Items.GREEN_WOOL;
            case RED -> Items.RED_WOOL;
            case BLACK -> Items.BLACK_WOOL;
        };
    }
}
