package com.openblocks.datagen;

import com.openblocks.OpenBlocks;
import com.openblocks.core.condition.FeatureEnabledResourceCondition;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Generates conditional Stage 1–3 recipes gated by {@code openblocks:feature_enabled}.
 */
public class ModRecipeProvider extends FabricRecipeProvider {
    public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        return new RecipeProvider(registries, output) {
        @Override
        public void buildRecipes() {
        RecipeOutput exporter = this.output;
        // === Stage 1 ===
        RecipeOutput elevatorOut = withConditions(exporter, new FeatureEnabledResourceCondition("elevator"));
        for (DyeColor color : DyeColor.values()) {
            Item wool = woolForColor(color);
            Item elevatorItem = ModItems.ELEVATOR_ITEMS.get(color);

            shaped(RecipeCategory.TRANSPORTATION, elevatorItem)
                .group("openblocks:elevator")
                .pattern("www")
                .pattern("wew")
                .pattern("www")
                .define('w', wool)
                .define('e', Items.ENDER_PEARL)
                .unlockedBy("has_ender_pearl", has(Items.ENDER_PEARL))
                .save(elevatorOut, recipeKey(color.getName() + "_elevator"));

            shapeless(RecipeCategory.TRANSPORTATION, elevatorItem)
                .group("openblocks:elevator_redye")
                .requires(ModTags.Items.ELEVATORS)
                .requires(dyeForColor(color))
                .unlockedBy("has_elevator", has(ModTags.Items.ELEVATORS))
                .save(elevatorOut, recipeKey(color.getName() + "_elevator_redye"));
        }

        RecipeOutput spongeOut = withConditions(exporter, new FeatureEnabledResourceCondition("sponge"));
        shapeless(RecipeCategory.MISC, ModItems.SPONGE)
            .requires(ItemTags.WOOL)
            .requires(ConventionalItemTags.SLIME_BALLS)
            .unlockedBy("has_slime_ball", has(ConventionalItemTags.SLIME_BALLS))
            .save(spongeOut, recipeKey("sponge"));

        RecipeOutput spongeStickOut = withConditions(
            exporter,
            new FeatureEnabledResourceCondition("sponge"),
            new FeatureEnabledResourceCondition("sponge_on_a_stick")
        );
        shaped(RecipeCategory.TOOLS, ModItems.SPONGE_ON_A_STICK)
            .pattern("s")
            .pattern("w")
            .pattern("w")
            .define('s', ModItems.SPONGE)
            .define('w', ConventionalItemTags.WOODEN_RODS)
            .unlockedBy("has_sponge", has(ModItems.SPONGE))
            .save(spongeStickOut, recipeKey("sponge_on_a_stick"));

        RecipeOutput fanOut = withConditions(exporter, new FeatureEnabledResourceCondition("fan"));
        shaped(RecipeCategory.REDSTONE, ModItems.FAN)
            .pattern("f")
            .pattern("i")
            .pattern("s")
            .define('f', Items.IRON_BARS)
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('s', Items.STONE_SLAB)
            .unlockedBy("has_iron_ingot", has(ConventionalItemTags.IRON_INGOTS))
            .save(fanOut, recipeKey("fan"));

        RecipeOutput bearTrapOut = withConditions(exporter, new FeatureEnabledResourceCondition("bear_trap"));
        shaped(RecipeCategory.REDSTONE, ModItems.BEAR_TRAP)
            .pattern("fif")
            .pattern("fif")
            .pattern("fif")
            .define('f', Items.IRON_BARS)
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .unlockedBy("has_iron_ingot", has(ConventionalItemTags.IRON_INGOTS))
            .save(bearTrapOut, recipeKey("bear_trap"));

        // === Stage 2 ===
        RecipeOutput tankOut = withConditions(exporter, new FeatureEnabledResourceCondition("tank"));
        shaped(RecipeCategory.MISC, ModItems.TANK, 2)
            .pattern("ogo")
            .pattern("ggg")
            .pattern("ogo")
            .define('o', ConventionalItemTags.OBSIDIANS)
            .define('g', ConventionalItemTags.GLASS_PANES)
            .unlockedBy("has_obsidian", has(ConventionalItemTags.OBSIDIANS))
            .save(tankOut, recipeKey("tank"));

        RecipeOutput vacuumOut = withConditions(exporter, new FeatureEnabledResourceCondition("vacuum_hopper"));
        shapeless(RecipeCategory.REDSTONE, ModItems.VACUUM_HOPPER)
            .requires(Items.HOPPER)
            .requires(ConventionalItemTags.OBSIDIANS)
            .requires(Items.ENDER_EYE)
            .unlockedBy("has_hopper", has(Items.HOPPER))
            .save(vacuumOut, recipeKey("vacuum_hopper"));

        RecipeOutput xpDrainOut = withConditions(exporter, new FeatureEnabledResourceCondition("xp_drain"));
        shaped(RecipeCategory.MISC, ModItems.XP_DRAIN)
            .pattern("iii")
            .pattern("iii")
            .pattern("iii")
            .define('i', Items.IRON_BARS)
            .unlockedBy("has_iron_bars", has(Items.IRON_BARS))
            .save(xpDrainOut, recipeKey("xp_drain"));

        RecipeOutput xpShowerOut = withConditions(exporter, new FeatureEnabledResourceCondition("xp_shower"));
        shaped(RecipeCategory.REDSTONE, ModItems.XP_SHOWER)
            .pattern("iii")
            .pattern("  o")
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('o', ConventionalItemTags.OBSIDIANS)
            .unlockedBy("has_obsidian", has(ConventionalItemTags.OBSIDIANS))
            .save(xpShowerOut, recipeKey("xp_shower"));

        // === Stage 3 ===
        RecipeOutput gliderOut = withConditions(exporter, new FeatureEnabledResourceCondition("hang_glider"));
        shaped(RecipeCategory.TRANSPORTATION, ModItems.GLIDER_WING)
            .pattern(" sl")
            .pattern("sll")
            .pattern("lll")
            .define('s', ConventionalItemTags.WOODEN_RODS)
            .define('l', Items.LEATHER)
            .unlockedBy("has_leather", has(Items.LEATHER))
            .save(gliderOut, recipeKey("glider_wing"));

        shaped(RecipeCategory.TRANSPORTATION, ModItems.HANG_GLIDER)
            .pattern("wsw")
            .define('w', ModItems.GLIDER_WING)
            .define('s', ConventionalItemTags.WOODEN_RODS)
            .unlockedBy("has_glider_wing", has(ModItems.GLIDER_WING))
            .save(gliderOut, recipeKey("hang_glider"));

        RecipeOutput luggageOut = withConditions(exporter, new FeatureEnabledResourceCondition("luggage"));
        shaped(RecipeCategory.MISC, ModItems.LUGGAGE)
            .pattern("sds")
            .pattern("scs")
            .pattern("sss")
            .define('s', ConventionalItemTags.WOODEN_RODS)
            .define('d', ConventionalItemTags.DIAMOND_GEMS)
            .define('c', ConventionalItemTags.WOODEN_CHESTS)
            .unlockedBy("has_diamond", has(ConventionalItemTags.DIAMOND_GEMS))
            .save(luggageOut, recipeKey("luggage"));

        RecipeOutput sleepingBagOut = withConditions(exporter, new FeatureEnabledResourceCondition("sleeping_bag"));
        shaped(RecipeCategory.MISC, ModItems.SLEEPING_BAG)
            .pattern("cc ")
            .pattern("www")
            .pattern("ccw")
            .define('c', ItemTags.WOOL_CARPETS)
            .define('w', ItemTags.WOOL)
            .unlockedBy("has_wool", has(ItemTags.WOOL))
            .save(sleepingBagOut, recipeKey("sleeping_bag"));

        RecipeOutput devNullOut = withConditions(exporter, new FeatureEnabledResourceCondition("dev_null"));
        shapeless(RecipeCategory.TOOLS, ModItems.DEV_NULL)
            .requires(ConventionalItemTags.COBBLESTONES)
            .requires(Items.APPLE)
            .unlockedBy("has_cobblestone", has(ConventionalItemTags.COBBLESTONES))
            .save(devNullOut, recipeKey("dev_null"));

        // === Stage 4 ===
        RecipeOutput guideOut = withConditions(exporter, new FeatureEnabledResourceCondition("building_guide"));
        shaped(RecipeCategory.DECORATIONS, ModItems.BUILDING_GUIDE)
            .pattern("igi")
            .pattern("gpg")
            .pattern("igi")
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('g', ConventionalItemTags.GLASS_PANES)
            .define('p', Items.ENDER_PEARL)
            .unlockedBy("has_ender_pearl", has(Items.ENDER_PEARL))
            .save(guideOut, recipeKey("building_guide"));

        shaped(RecipeCategory.DECORATIONS, ModItems.ENHANCED_BUILDING_GUIDE)
            .pattern(" e ")
            .pattern("igi")
            .pattern(" g ")
            .define('e', Items.ENDER_EYE)
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('g', ModItems.BUILDING_GUIDE)
            .unlockedBy("has_building_guide", has(ModItems.BUILDING_GUIDE))
            .save(guideOut, recipeKey("enhanced_building_guide"));

        RecipeOutput canvasOut = withConditions(exporter, new FeatureEnabledResourceCondition("canvas"));
        shaped(RecipeCategory.DECORATIONS, ModItems.CANVAS, 4)
            .pattern("sss")
            .pattern("sws")
            .pattern("sss")
            .define('s', ConventionalItemTags.WOODEN_RODS)
            .define('w', Items.WHITE_WOOL)
            .unlockedBy("has_white_wool", has(Items.WHITE_WOOL))
            .save(canvasOut, recipeKey("canvas"));

        shaped(RecipeCategory.MISC, ModItems.PAINT_CAN)
            .pattern(" i ")
            .pattern("igi")
            .pattern(" i ")
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('g', ConventionalItemTags.GLASS_PANES)
            .unlockedBy("has_iron_ingot", has(ConventionalItemTags.IRON_INGOTS))
            .save(canvasOut, recipeKey("paint_can"));

        shaped(RecipeCategory.TOOLS, ModItems.PAINT_BRUSH)
            .pattern(" f ")
            .pattern(" s ")
            .pattern(" s ")
            .define('f', Items.FEATHER)
            .define('s', ConventionalItemTags.WOODEN_RODS)
            .unlockedBy("has_feather", has(Items.FEATHER))
            .save(canvasOut, recipeKey("paint_brush"));

        shaped(RecipeCategory.TOOLS, ModItems.SQUEEGEE)
            .pattern("www")
            .pattern(" s ")
            .pattern(" s ")
            .define('w', Items.WHITE_WOOL)
            .define('s', ConventionalItemTags.WOODEN_RODS)
            .unlockedBy("has_white_wool", has(Items.WHITE_WOOL))
            .save(canvasOut, recipeKey("squeegee"));

        RecipeOutput paintMixerOut = withConditions(exporter, new FeatureEnabledResourceCondition("paint_mixer"));
        shaped(RecipeCategory.REDSTONE, ModItems.PAINT_MIXER)
            .pattern("iri")
            .pattern("gbg")
            .pattern("iii")
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('r', Items.REDSTONE)
            .define('g', ConventionalItemTags.GLASS_PANES)
            .define('b', Items.BUCKET)
            .unlockedBy("has_bucket", has(Items.BUCKET))
            .save(paintMixerOut, recipeKey("paint_mixer"));

        RecipeOutput skyOut = withConditions(exporter, new FeatureEnabledResourceCondition("sky_blocks"));
        shaped(RecipeCategory.DECORATIONS, ModItems.SKY_BLOCK)
            .pattern("ooo")
            .pattern("oeg")
            .pattern("ooo")
            .define('o', ConventionalItemTags.OBSIDIANS)
            .define('e', Items.ENDER_EYE)
            .define('g', Items.GLOWSTONE_DUST)
            .unlockedBy("has_obsidian", has(ConventionalItemTags.OBSIDIANS))
            .save(skyOut, recipeKey("sky_block"));

        shapeless(RecipeCategory.DECORATIONS, ModItems.INVERTED_SKY_BLOCK)
            .requires(ModItems.SKY_BLOCK)
            .requires(Items.REDSTONE)
            .unlockedBy("has_sky_block", has(ModItems.SKY_BLOCK))
            .save(skyOut, recipeKey("inverted_sky_block"));

        RecipeOutput trophyOut = withConditions(exporter, new FeatureEnabledResourceCondition("trophy"));
        shaped(RecipeCategory.DECORATIONS, ModItems.TROPHY)
            .pattern(" s ")
            .pattern("igi")
            .pattern("iii")
            .define('s', Items.SMOOTH_STONE_SLAB)
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('g', Items.GOLD_INGOT)
            .unlockedBy("has_gold_ingot", has(Items.GOLD_INGOT))
            .save(trophyOut, recipeKey("trophy"));

        // === Stage 5 ===
        shaped(RecipeCategory.REDSTONE, ModItems.XP_BOTTLER)
            .pattern("iii")
            .pattern("ibi")
            .pattern("igi")
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('b', Items.BUCKET)
            .define('g', Items.GLASS_BOTTLE)
            .unlockedBy("has_glass_bottle", has(Items.GLASS_BOTTLE))
            .save(withConditions(exporter, new FeatureEnabledResourceCondition("xp_bottler")), recipeKey("xp_bottler"));

        shaped(RecipeCategory.REDSTONE, ModItems.AUTO_ANVIL)
            .pattern("iii")
            .pattern(" a ")
            .pattern("rbr")
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('a', Items.ANVIL)
            .define('r', Items.REDSTONE)
            .define('b', Items.IRON_BLOCK)
            .unlockedBy("has_anvil", has(Items.ANVIL))
            .save(withConditions(exporter, new FeatureEnabledResourceCondition("auto_anvil")), recipeKey("auto_anvil"));

        shaped(RecipeCategory.REDSTONE, ModItems.AUTO_ENCHANTMENT_TABLE)
            .pattern(" o ")
            .pattern("iei")
            .pattern("rbr")
            .define('o', ConventionalItemTags.OBSIDIANS)
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('e', Items.ENCHANTING_TABLE)
            .define('r', Items.REDSTONE)
            .define('b', Items.BOOK)
            .unlockedBy("has_enchanting_table", has(Items.ENCHANTING_TABLE))
            .save(
                withConditions(exporter, new FeatureEnabledResourceCondition("auto_enchantment_table")),
                recipeKey("auto_enchantment_table")
            );

        shaped(RecipeCategory.REDSTONE, ModItems.SPRINKLER)
            .pattern("ibi")
            .pattern("iii")
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('b', Items.IRON_BARS)
            .unlockedBy("has_iron_bars", has(Items.IRON_BARS))
            .save(withConditions(exporter, new FeatureEnabledResourceCondition("sprinkler")), recipeKey("sprinkler"));

        shaped(RecipeCategory.REDSTONE, ModItems.BLOCK_BREAKER)
            .pattern("ccc")
            .pattern("cpc")
            .pattern("crc")
            .define('c', ConventionalItemTags.COBBLESTONES)
            .define('p', Items.DIAMOND_PICKAXE)
            .define('r', Items.REDSTONE)
            .unlockedBy("has_redstone", has(Items.REDSTONE))
            .save(withConditions(exporter, new FeatureEnabledResourceCondition("block_breaker")), recipeKey("block_breaker"));

        shaped(RecipeCategory.REDSTONE, ModItems.BLOCK_PLACER)
            .pattern("ccc")
            .pattern("cpc")
            .pattern("crc")
            .define('c', ConventionalItemTags.COBBLESTONES)
            .define('p', Items.PISTON)
            .define('r', Items.REDSTONE)
            .unlockedBy("has_piston", has(Items.PISTON))
            .save(withConditions(exporter, new FeatureEnabledResourceCondition("block_placer")), recipeKey("block_placer"));

        RecipeOutput cannonOut = withConditions(exporter, new FeatureEnabledResourceCondition("item_cannon"));
        shaped(RecipeCategory.REDSTONE, ModItems.ITEM_CANNON)
            .pattern("iii")
            .pattern(" d ")
            .pattern("iri")
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('d', Items.DISPENSER)
            .define('r', Items.REDSTONE)
            .unlockedBy("has_dispenser", has(Items.DISPENSER))
            .save(cannonOut, recipeKey("item_cannon"));

        shaped(RecipeCategory.TOOLS, ModItems.POINTER)
            .pattern("  i")
            .pattern(" r ")
            .pattern("s  ")
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('r', Items.REDSTONE)
            .define('s', ConventionalItemTags.WOODEN_RODS)
            .unlockedBy("has_redstone", has(Items.REDSTONE))
            .save(cannonOut, recipeKey("pointer"));

        shaped(RecipeCategory.REDSTONE, ModItems.BIG_BUTTON)
            .pattern("ss")
            .pattern("ss")
            .define('s', Items.STONE_BUTTON)
            .unlockedBy("has_stone_button", has(Items.STONE_BUTTON))
            .save(withConditions(exporter, new FeatureEnabledResourceCondition("big_button")), recipeKey("big_button"));

        shaped(RecipeCategory.REDSTONE, ModItems.TARGET)
            .pattern("iii")
            .pattern("iwi")
            .pattern("iii")
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('w', Items.RED_WOOL)
            .unlockedBy("has_red_wool", has(Items.RED_WOOL))
            .save(withConditions(exporter, new FeatureEnabledResourceCondition("target")), recipeKey("target"));

        shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.PATH, 4)
            .pattern("scs")
            .define('s', Items.STONE)
            .define('c', ConventionalItemTags.COBBLESTONES)
            .unlockedBy("has_stone", has(Items.STONE))
            .save(withConditions(exporter, new FeatureEnabledResourceCondition("path")), recipeKey("path"));

        shaped(RecipeCategory.MISC, ModItems.ROPE_LADDER, 4)
            .pattern("s s")
            .pattern("tlt")
            .pattern("s s")
            .define('s', Items.STRING)
            .define('t', ConventionalItemTags.WOODEN_RODS)
            .define('l', Items.LADDER)
            .unlockedBy("has_ladder", has(Items.LADDER))
            .save(withConditions(exporter, new FeatureEnabledResourceCondition("rope_ladder")), recipeKey("rope_ladder"));

        shaped(RecipeCategory.REDSTONE, ModItems.SLIMALIZER)
            .pattern("isi")
            .pattern("srs")
            .pattern("isi")
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('s', Items.SLIME_BALL)
            .define('r', Items.REDSTONE)
            .unlockedBy("has_slime_ball", has(Items.SLIME_BALL))
            .save(withConditions(exporter, new FeatureEnabledResourceCondition("slimalizer")), recipeKey("slimalizer"));

        shaped(RecipeCategory.MISC, ModItems.GOLDEN_EGG)
            .pattern("ggg")
            .pattern("geg")
            .pattern("ggg")
            .define('g', ConventionalItemTags.GOLD_INGOTS)
            .define('e', Items.EGG)
            .unlockedBy("has_egg", has(Items.EGG))
            .save(withConditions(exporter, new FeatureEnabledResourceCondition("golden_egg")), recipeKey("golden_egg"));

        shaped(RecipeCategory.TOOLS, ModItems.CURSOR)
            .pattern(" w ")
            .pattern("wpw")
            .pattern(" s ")
            .define('w', Items.WHITE_WOOL)
            .define('p', Items.ENDER_PEARL)
            .define('s', ConventionalItemTags.WOODEN_RODS)
            .unlockedBy("has_ender_pearl", has(Items.ENDER_PEARL))
            .save(withConditions(exporter, new FeatureEnabledResourceCondition("cursor")), recipeKey("cursor"));

        shaped(RecipeCategory.COMBAT, ModItems.SONIC_GLASSES)
            .pattern("ini")
            .pattern("g g")
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('n', Items.NOTE_BLOCK)
            .define('g', ConventionalItemTags.GLASS_PANES)
            .unlockedBy("has_note_block", has(Items.NOTE_BLOCK))
            .save(withConditions(exporter, new FeatureEnabledResourceCondition("sonic_glasses")), recipeKey("sonic_glasses"));

        RecipeOutput heightMapOut = withConditions(exporter, new FeatureEnabledResourceCondition("height_map"));
        shaped(RecipeCategory.TOOLS, ModItems.CARTOGRAPHER)
            .pattern("igi")
            .pattern("imi")
            .pattern("iii")
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('g', ConventionalItemTags.GLASS_PANES)
            .define('m', Items.MAP)
            .unlockedBy("has_map", has(Items.MAP))
            .save(heightMapOut, recipeKey("cartographer"));

        shaped(RecipeCategory.MISC, ModItems.PROJECTOR)
            .pattern("igi")
            .pattern("iri")
            .pattern("iii")
            .define('i', ConventionalItemTags.IRON_INGOTS)
            .define('g', Items.GLOWSTONE_DUST)
            .define('r', Items.REDSTONE)
            .unlockedBy("has_glowstone", has(Items.GLOWSTONE_DUST))
            .save(heightMapOut, recipeKey("projector"));
        }
        };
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

    private static Item dyeForColor(DyeColor color) {
        return switch (color) {
            case WHITE -> Items.WHITE_DYE;
            case ORANGE -> Items.ORANGE_DYE;
            case MAGENTA -> Items.MAGENTA_DYE;
            case LIGHT_BLUE -> Items.LIGHT_BLUE_DYE;
            case YELLOW -> Items.YELLOW_DYE;
            case LIME -> Items.LIME_DYE;
            case PINK -> Items.PINK_DYE;
            case GRAY -> Items.GRAY_DYE;
            case LIGHT_GRAY -> Items.LIGHT_GRAY_DYE;
            case CYAN -> Items.CYAN_DYE;
            case PURPLE -> Items.PURPLE_DYE;
            case BLUE -> Items.BLUE_DYE;
            case BROWN -> Items.BROWN_DYE;
            case GREEN -> Items.GREEN_DYE;
            case RED -> Items.RED_DYE;
            case BLACK -> Items.BLACK_DYE;
        };
    }

    private static ResourceKey<Recipe<?>> recipeKey(String path) {
        return ResourceKey.create(Registries.RECIPE, OpenBlocks.id(path));
    }

    @Override
    public String getName() {
        return "OpenBlocks recipes";
    }
}
