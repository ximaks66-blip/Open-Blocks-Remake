package com.openblocks.datagen;

import com.openblocks.OpenBlocks;
import com.openblocks.core.condition.FeatureEnabledCondition;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.registry.ModTags;
import com.openblocks.core.registry.ModBlocks;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {
        RecipeOutput elevatorOut = recipeOutput.withConditions(new FeatureEnabledCondition("elevator"));
        for (DyeColor color : DyeColor.values()) {
            Item wool = woolForColor(color);
            Item elevatorItem = ModItems.ELEVATOR_ITEMS.get(color).get();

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

        RecipeOutput spongeOut = recipeOutput.withConditions(new FeatureEnabledCondition("sponge"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SPONGE.get())
            .requires(ItemTags.WOOL)
            .requires(Tags.Items.SLIME_BALLS)
            .unlockedBy("has_slime_ball", has(Tags.Items.SLIME_BALLS))
            .save(spongeOut, OpenBlocks.id("sponge"));

        RecipeOutput spongeStickOut = recipeOutput.withConditions(
            new FeatureEnabledCondition("sponge"),
            new FeatureEnabledCondition("sponge_on_a_stick")
        );
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.SPONGE_ON_A_STICK.get())
            .pattern("s")
            .pattern("w")
            .pattern("w")
            .define('s', ModItems.SPONGE.get())
            .define('w', Tags.Items.RODS_WOODEN)
            .unlockedBy("has_sponge", has(ModItems.SPONGE.get()))
            .save(spongeStickOut, OpenBlocks.id("sponge_on_a_stick"));

        RecipeOutput fanOut = recipeOutput.withConditions(new FeatureEnabledCondition("fan"));
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.FAN.get())
            .pattern("f")
            .pattern("i")
            .pattern("s")
            .define('f', Items.IRON_BARS)
            .define('i', Tags.Items.INGOTS_IRON)
            .define('s', Items.STONE_SLAB)
            .unlockedBy("has_iron_ingot", has(Tags.Items.INGOTS_IRON))
            .save(fanOut, OpenBlocks.id("fan"));

        RecipeOutput bearTrapOut = recipeOutput.withConditions(new FeatureEnabledCondition("bear_trap"));
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.BEAR_TRAP.get())
            .pattern("fif")
            .pattern("fif")
            .pattern("fif")
            .define('f', Items.IRON_BARS)
            .define('i', Tags.Items.INGOTS_IRON)
            .unlockedBy("has_iron_ingot", has(Tags.Items.INGOTS_IRON))
            .save(bearTrapOut, OpenBlocks.id("bear_trap"));

        RecipeOutput tankOut = recipeOutput.withConditions(new FeatureEnabledCondition("tank"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TANK.get(), 2)
            .pattern("ogo")
            .pattern("ggg")
            .pattern("ogo")
            .define('o', Tags.Items.OBSIDIANS)
            .define('g', Tags.Items.GLASS_PANES)
            .unlockedBy("has_obsidian", has(Tags.Items.OBSIDIANS))
            .save(tankOut, OpenBlocks.id("tank"));

        RecipeOutput vacuumOut = recipeOutput.withConditions(new FeatureEnabledCondition("vacuum_hopper"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModItems.VACUUM_HOPPER.get())
            .requires(Items.HOPPER)
            .requires(Tags.Items.OBSIDIANS)
            .requires(Items.ENDER_EYE)
            .unlockedBy("has_ender_eye", has(Items.ENDER_EYE))
            .save(vacuumOut, OpenBlocks.id("vacuum_hopper"));

        RecipeOutput xpDrainOut = recipeOutput.withConditions(new FeatureEnabledCondition("xp_drain"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.XP_DRAIN.get())
            .pattern("iii")
            .pattern("iii")
            .pattern("iii")
            .define('i', Items.IRON_BARS)
            .unlockedBy("has_iron_bars", has(Items.IRON_BARS))
            .save(xpDrainOut, OpenBlocks.id("xp_drain"));

        RecipeOutput xpShowerOut = recipeOutput.withConditions(new FeatureEnabledCondition("xp_shower"));
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.XP_SHOWER.get())
            .pattern("iii")
            .pattern("  o")
            .define('i', Tags.Items.INGOTS_IRON)
            .define('o', Tags.Items.OBSIDIANS)
            .unlockedBy("has_obsidian", has(Tags.Items.OBSIDIANS))
            .save(xpShowerOut, OpenBlocks.id("xp_shower"));

        RecipeOutput gliderOut = recipeOutput.withConditions(new FeatureEnabledCondition("hang_glider"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GLIDER_WING.get())
            .pattern(" sl")
            .pattern("sll")
            .pattern("lll")
            .define('s', Tags.Items.RODS_WOODEN)
            .define('l', Items.LEATHER)
            .unlockedBy("has_leather", has(Items.LEATHER))
            .save(gliderOut, OpenBlocks.id("glider_wing"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.HANG_GLIDER.get())
            .pattern("wsw")
            .define('s', Tags.Items.RODS_WOODEN)
            .define('w', ModItems.GLIDER_WING.get())
            .unlockedBy("has_glider_wing", has(ModItems.GLIDER_WING.get()))
            .save(gliderOut, OpenBlocks.id("hang_glider"));

        RecipeOutput luggageOut = recipeOutput.withConditions(new FeatureEnabledCondition("luggage"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LUGGAGE.get())
            .pattern("sds")
            .pattern("scs")
            .pattern("sss")
            .define('s', Tags.Items.RODS_WOODEN)
            .define('d', Tags.Items.GEMS_DIAMOND)
            .define('c', Tags.Items.CHESTS_WOODEN)
            .unlockedBy("has_diamond", has(Tags.Items.GEMS_DIAMOND))
            .save(luggageOut, OpenBlocks.id("luggage"));

        RecipeOutput sleepingBagOut = recipeOutput.withConditions(new FeatureEnabledCondition("sleeping_bag"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SLEEPING_BAG.get())
            .pattern("cc ")
            .pattern("www")
            .pattern("ccw")
            .define('c', ItemTags.WOOL_CARPETS)
            .define('w', ItemTags.WOOL)
            .unlockedBy("has_wool", has(ItemTags.WOOL))
            .save(sleepingBagOut, OpenBlocks.id("sleeping_bag"));

        RecipeOutput devNullOut = recipeOutput.withConditions(new FeatureEnabledCondition("dev_null"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, ModItems.DEV_NULL.get())
            .requires(Tags.Items.COBBLESTONES)
            .requires(Items.APPLE)
            .unlockedBy("has_apple", has(Items.APPLE))
            .save(devNullOut, OpenBlocks.id("dev_null"));

        RecipeOutput guideOut = recipeOutput.withConditions(new FeatureEnabledCondition("building_guide"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.GUIDE.get())
            .pattern("igi").pattern("gpg").pattern("igi")
            .define('i', Tags.Items.INGOTS_IRON).define('g', Items.GLASS_PANE).define('p', Items.ENDER_PEARL)
            .unlockedBy("has_ender_pearl", has(Items.ENDER_PEARL)).save(guideOut, OpenBlocks.id("guide"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.ENHANCED_GUIDE.get())
            .pattern(" e ").pattern("igi").pattern(" g ")
            .define('e', Items.ENDER_EYE).define('i', Tags.Items.INGOTS_IRON).define('g', ModItems.GUIDE.get())
            .unlockedBy("has_guide", has(ModItems.GUIDE.get())).save(guideOut, OpenBlocks.id("enhanced_guide"));

        RecipeOutput paintOut = recipeOutput.withConditions(new FeatureEnabledCondition("canvas"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.CANVAS.get(), 4)
            .pattern("sss").pattern("sws").pattern("sss")
            .define('s', Tags.Items.RODS_WOODEN).define('w', Items.WHITE_WOOL)
            .unlockedBy("has_wool", has(Items.WHITE_WOOL)).save(paintOut, OpenBlocks.id("canvas"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PAINT_CAN.get())
            .pattern(" i ").pattern("igi").pattern(" i ")
            .define('i', Tags.Items.INGOTS_IRON).define('g', Items.GLASS_PANE)
            .unlockedBy("has_iron_ingot", has(Tags.Items.INGOTS_IRON)).save(paintOut, OpenBlocks.id("paint_can"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.PAINT_BRUSH.get())
            .pattern(" f ").pattern(" s ").pattern(" s ")
            .define('f', Items.FEATHER).define('s', Tags.Items.RODS_WOODEN)
            .unlockedBy("has_feather", has(Items.FEATHER)).save(paintOut, OpenBlocks.id("paint_brush"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.SQUEEGEE.get())
            .pattern("www").pattern(" s ").pattern(" s ")
            .define('w', Items.WHITE_WOOL).define('s', Tags.Items.RODS_WOODEN)
            .unlockedBy("has_wool", has(Items.WHITE_WOOL)).save(paintOut, OpenBlocks.id("squeegee"));
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.PAINT_MIXER.get())
            .pattern("iri").pattern("gbg").pattern("iii")
            .define('i', Tags.Items.INGOTS_IRON).define('r', Items.REDSTONE).define('g', Items.GLASS_PANE).define('b', Items.BUCKET)
            .unlockedBy("has_redstone", has(Items.REDSTONE)).save(paintOut, OpenBlocks.id("paint_mixer"));

        RecipeOutput skyOut = recipeOutput.withConditions(new FeatureEnabledCondition("sky_blocks"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.SKY_BLOCK.get())
            .pattern("ooo").pattern("oeg").pattern("ooo")
            .define('o', Tags.Items.OBSIDIANS).define('e', Items.ENDER_EYE).define('g', Items.GLOWSTONE_DUST)
            .unlockedBy("has_ender_eye", has(Items.ENDER_EYE)).save(skyOut, OpenBlocks.id("sky_block"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.INVERTED_SKY_BLOCK.get())
            .requires(ModItems.SKY_BLOCK.get()).requires(Items.REDSTONE)
            .unlockedBy("has_sky_block", has(ModItems.SKY_BLOCK.get())).save(skyOut, OpenBlocks.id("inverted_sky_block"));

        RecipeOutput trophyOut = recipeOutput.withConditions(new FeatureEnabledCondition("trophy"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.TROPHY.get())
            .pattern(" s ").pattern("igi").pattern("iii")
            .define('s', Items.SMOOTH_STONE_SLAB).define('i', Tags.Items.INGOTS_IRON).define('g', Items.GOLD_INGOT)
            .unlockedBy("has_gold_ingot", has(Items.GOLD_INGOT)).save(trophyOut, OpenBlocks.id("trophy"));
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
