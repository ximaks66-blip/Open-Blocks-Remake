package com.openblocks.datagen;

import com.openblocks.OpenBlocks;
import com.openblocks.core.condition.FeatureEnabledCondition;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.registry.ModTags;
import com.openblocks.core.registry.ModBlocks;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.Tags;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(
        BootstrapContext<Recipe<?>> recipes,
        BootstrapContext<Advancement> advancements
    ) {
        super(recipes, advancements);
    }

    @Override
    protected void buildRecipes() {
        RecipeOutput recipeOutput = this.output;
        RecipeOutput elevatorOut = recipeOutput.withConditions(new FeatureEnabledCondition("elevator"));
        for (DyeColor color : DyeColor.values()) {
            Item wool = woolForColor(color);
            Item elevatorItem = ModItems.ELEVATOR_ITEMS.get(color).get();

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
                .requires(dyeItem(color))
                .unlockedBy("has_elevator", has(ModTags.Items.ELEVATORS))
                .save(elevatorOut, recipeKey(color.getName() + "_elevator_redye"));
        }

        RecipeOutput spongeOut = recipeOutput.withConditions(new FeatureEnabledCondition("sponge"));
        shapeless(RecipeCategory.MISC, ModItems.SPONGE.get())
            .requires(ItemTags.WOOL)
            .requires(Tags.Items.SLIME_BALLS)
            .unlockedBy("has_slime_ball", has(Tags.Items.SLIME_BALLS))
            .save(spongeOut, recipeKey("sponge"));

        RecipeOutput spongeStickOut = recipeOutput.withConditions(
            new FeatureEnabledCondition("sponge"),
            new FeatureEnabledCondition("sponge_on_a_stick")
        );
        shaped(RecipeCategory.TOOLS, ModItems.SPONGE_ON_A_STICK.get())
            .pattern("s")
            .pattern("w")
            .pattern("w")
            .define('s', ModItems.SPONGE.get())
            .define('w', Tags.Items.RODS_WOODEN)
            .unlockedBy("has_sponge", has(ModItems.SPONGE.get()))
            .save(spongeStickOut, recipeKey("sponge_on_a_stick"));

        RecipeOutput fanOut = recipeOutput.withConditions(new FeatureEnabledCondition("fan"));
        shaped(RecipeCategory.REDSTONE, ModItems.FAN.get())
            .pattern("f")
            .pattern("i")
            .pattern("s")
            .define('f', Items.IRON_BARS)
            .define('i', Tags.Items.INGOTS_IRON)
            .define('s', Items.STONE_SLAB)
            .unlockedBy("has_iron_ingot", has(Tags.Items.INGOTS_IRON))
            .save(fanOut, recipeKey("fan"));

        RecipeOutput bearTrapOut = recipeOutput.withConditions(new FeatureEnabledCondition("bear_trap"));
        shaped(RecipeCategory.REDSTONE, ModItems.BEAR_TRAP.get())
            .pattern("fif")
            .pattern("fif")
            .pattern("fif")
            .define('f', Items.IRON_BARS)
            .define('i', Tags.Items.INGOTS_IRON)
            .unlockedBy("has_iron_ingot", has(Tags.Items.INGOTS_IRON))
            .save(bearTrapOut, recipeKey("bear_trap"));

        RecipeOutput tankOut = recipeOutput.withConditions(new FeatureEnabledCondition("tank"));
        shaped(RecipeCategory.MISC, ModItems.TANK.get(), 2)
            .pattern("ogo")
            .pattern("ggg")
            .pattern("ogo")
            .define('o', Tags.BlockItems.OBSIDIANS.item())
            .define('g', Tags.BlockItems.GLASS_PANES.item())
            .unlockedBy("has_obsidian", has(Tags.BlockItems.OBSIDIANS.item()))
            .save(tankOut, recipeKey("tank"));

        RecipeOutput vacuumOut = recipeOutput.withConditions(new FeatureEnabledCondition("vacuum_hopper"));
        shapeless(RecipeCategory.REDSTONE, ModItems.VACUUM_HOPPER.get())
            .requires(Items.HOPPER)
            .requires(Tags.BlockItems.OBSIDIANS.item())
            .requires(Items.ENDER_EYE)
            .unlockedBy("has_ender_eye", has(Items.ENDER_EYE))
            .save(vacuumOut, recipeKey("vacuum_hopper"));

        RecipeOutput xpDrainOut = recipeOutput.withConditions(new FeatureEnabledCondition("xp_drain"));
        shaped(RecipeCategory.MISC, ModItems.XP_DRAIN.get())
            .pattern("iii")
            .pattern("iii")
            .pattern("iii")
            .define('i', Items.IRON_BARS)
            .unlockedBy("has_iron_bars", has(Items.IRON_BARS))
            .save(xpDrainOut, recipeKey("xp_drain"));

        RecipeOutput xpShowerOut = recipeOutput.withConditions(new FeatureEnabledCondition("xp_shower"));
        shaped(RecipeCategory.REDSTONE, ModItems.XP_SHOWER.get())
            .pattern("iii")
            .pattern("  o")
            .define('i', Tags.Items.INGOTS_IRON)
            .define('o', Tags.BlockItems.OBSIDIANS.item())
            .unlockedBy("has_obsidian", has(Tags.BlockItems.OBSIDIANS.item()))
            .save(xpShowerOut, recipeKey("xp_shower"));

        RecipeOutput gliderOut = recipeOutput.withConditions(new FeatureEnabledCondition("hang_glider"));
        shaped(RecipeCategory.MISC, ModItems.GLIDER_WING.get())
            .pattern(" sl")
            .pattern("sll")
            .pattern("lll")
            .define('s', Tags.Items.RODS_WOODEN)
            .define('l', Items.LEATHER)
            .unlockedBy("has_leather", has(Items.LEATHER))
            .save(gliderOut, recipeKey("glider_wing"));

        shaped(RecipeCategory.TRANSPORTATION, ModItems.HANG_GLIDER.get())
            .pattern("wsw")
            .define('s', Tags.Items.RODS_WOODEN)
            .define('w', ModItems.GLIDER_WING.get())
            .unlockedBy("has_glider_wing", has(ModItems.GLIDER_WING.get()))
            .save(gliderOut, recipeKey("hang_glider"));

        RecipeOutput luggageOut = recipeOutput.withConditions(new FeatureEnabledCondition("luggage"));
        shaped(RecipeCategory.MISC, ModItems.LUGGAGE.get())
            .pattern("sds")
            .pattern("scs")
            .pattern("sss")
            .define('s', Tags.Items.RODS_WOODEN)
            .define('d', Tags.Items.GEMS_DIAMOND)
            .define('c', Tags.BlockItems.CHESTS_WOODEN.item())
            .unlockedBy("has_diamond", has(Tags.Items.GEMS_DIAMOND))
            .save(luggageOut, recipeKey("luggage"));

        RecipeOutput sleepingBagOut = recipeOutput.withConditions(new FeatureEnabledCondition("sleeping_bag"));
        shaped(RecipeCategory.MISC, ModItems.SLEEPING_BAG.get())
            .pattern("cc ")
            .pattern("www")
            .pattern("ccw")
            .define('c', ItemTags.WOOL_CARPETS)
            .define('w', ItemTags.WOOL)
            .unlockedBy("has_wool", has(ItemTags.WOOL))
            .save(sleepingBagOut, recipeKey("sleeping_bag"));

        RecipeOutput devNullOut = recipeOutput.withConditions(new FeatureEnabledCondition("dev_null"));
        shapeless(RecipeCategory.TOOLS, ModItems.DEV_NULL.get())
            .requires(Tags.BlockItems.COBBLESTONES.item())
            .requires(Items.APPLE)
            .unlockedBy("has_apple", has(Items.APPLE))
            .save(devNullOut, recipeKey("dev_null"));

        RecipeOutput guideOut = recipeOutput.withConditions(new FeatureEnabledCondition("building_guide"));
        shaped(RecipeCategory.DECORATIONS, ModItems.GUIDE.get())
            .pattern("igi").pattern("gpg").pattern("igi")
            .define('i', Tags.Items.INGOTS_IRON).define('g', Items.GLASS_PANE).define('p', Items.ENDER_PEARL)
            .unlockedBy("has_ender_pearl", has(Items.ENDER_PEARL)).save(guideOut, recipeKey("guide"));
        shaped(RecipeCategory.DECORATIONS, ModItems.ENHANCED_GUIDE.get())
            .pattern(" e ").pattern("igi").pattern(" g ")
            .define('e', Items.ENDER_EYE).define('i', Tags.Items.INGOTS_IRON).define('g', ModItems.GUIDE.get())
            .unlockedBy("has_guide", has(ModItems.GUIDE.get())).save(guideOut, recipeKey("enhanced_guide"));

        RecipeOutput paintOut = recipeOutput.withConditions(new FeatureEnabledCondition("canvas"));
        shaped(RecipeCategory.DECORATIONS, ModItems.CANVAS.get(), 4)
            .pattern("sss").pattern("sws").pattern("sss")
            .define('s', Tags.Items.RODS_WOODEN).define('w', Items.WOOL.pick(DyeColor.WHITE))
            .unlockedBy("has_wool", has(Items.WOOL.pick(DyeColor.WHITE))).save(paintOut, recipeKey("canvas"));
        shaped(RecipeCategory.MISC, ModItems.PAINT_CAN.get())
            .pattern(" i ").pattern("igi").pattern(" i ")
            .define('i', Tags.Items.INGOTS_IRON).define('g', Items.GLASS_PANE)
            .unlockedBy("has_iron_ingot", has(Tags.Items.INGOTS_IRON)).save(paintOut, recipeKey("paint_can"));
        shaped(RecipeCategory.TOOLS, ModItems.PAINT_BRUSH.get())
            .pattern(" f ").pattern(" s ").pattern(" s ")
            .define('f', Items.FEATHER).define('s', Tags.Items.RODS_WOODEN)
            .unlockedBy("has_feather", has(Items.FEATHER)).save(paintOut, recipeKey("paint_brush"));
        shaped(RecipeCategory.TOOLS, ModItems.SQUEEGEE.get())
            .pattern("www").pattern(" s ").pattern(" s ")
            .define('w', Items.WOOL.pick(DyeColor.WHITE)).define('s', Tags.Items.RODS_WOODEN)
            .unlockedBy("has_wool", has(Items.WOOL.pick(DyeColor.WHITE))).save(paintOut, recipeKey("squeegee"));
        shaped(RecipeCategory.REDSTONE, ModItems.PAINT_MIXER.get())
            .pattern("iri").pattern("gbg").pattern("iii")
            .define('i', Tags.Items.INGOTS_IRON).define('r', Items.REDSTONE).define('g', Items.GLASS_PANE).define('b', Items.BUCKET)
            .unlockedBy("has_redstone", has(Items.REDSTONE)).save(paintOut, recipeKey("paint_mixer"));

        RecipeOutput skyOut = recipeOutput.withConditions(new FeatureEnabledCondition("sky_blocks"));
        shaped(RecipeCategory.DECORATIONS, ModItems.SKY_BLOCK.get())
            .pattern("ooo").pattern("oeg").pattern("ooo")
            .define('o', Tags.BlockItems.OBSIDIANS.item()).define('e', Items.ENDER_EYE).define('g', Items.GLOWSTONE_DUST)
            .unlockedBy("has_ender_eye", has(Items.ENDER_EYE)).save(skyOut, recipeKey("sky_block"));
        shapeless(RecipeCategory.DECORATIONS, ModItems.INVERTED_SKY_BLOCK.get())
            .requires(ModItems.SKY_BLOCK.get()).requires(Items.REDSTONE)
            .unlockedBy("has_sky_block", has(ModItems.SKY_BLOCK.get())).save(skyOut, recipeKey("inverted_sky_block"));

        RecipeOutput trophyOut = recipeOutput.withConditions(new FeatureEnabledCondition("trophy"));
        shaped(RecipeCategory.DECORATIONS, ModItems.TROPHY.get())
            .pattern(" s ").pattern("igi").pattern("iii")
            .define('s', Items.SMOOTH_STONE_SLAB).define('i', Tags.Items.INGOTS_IRON).define('g', Items.GOLD_INGOT)
            .unlockedBy("has_gold_ingot", has(Items.GOLD_INGOT)).save(trophyOut, recipeKey("trophy"));

        RecipeOutput xpBottlerOut = recipeOutput.withConditions(new FeatureEnabledCondition("xp_bottler"));
        shaped(RecipeCategory.REDSTONE, ModItems.XP_BOTTLER.get())
            .pattern("iii").pattern("ibi").pattern("igi")
            .define('i', Tags.Items.INGOTS_IRON).define('b', Items.BUCKET).define('g', Items.GLASS_BOTTLE)
            .unlockedBy("has_glass_bottle", has(Items.GLASS_BOTTLE)).save(xpBottlerOut, recipeKey("xp_bottler"));

        RecipeOutput autoAnvilOut = recipeOutput.withConditions(new FeatureEnabledCondition("auto_anvil"));
        shaped(RecipeCategory.REDSTONE, ModItems.AUTO_ANVIL.get())
            .pattern("iii").pattern(" a ").pattern("rbr")
            .define('i', Tags.Items.INGOTS_IRON).define('a', Items.ANVIL).define('r', Items.REDSTONE).define('b', Items.IRON_BLOCK)
            .unlockedBy("has_anvil", has(Items.ANVIL)).save(autoAnvilOut, recipeKey("auto_anvil"));

        RecipeOutput autoEnchOut = recipeOutput.withConditions(new FeatureEnabledCondition("auto_enchantment_table"));
        shaped(RecipeCategory.REDSTONE, ModItems.AUTO_ENCHANTMENT_TABLE.get())
            .pattern(" o ").pattern("iei").pattern("rbr")
            .define('o', Tags.BlockItems.OBSIDIANS.item()).define('i', Tags.Items.INGOTS_IRON).define('e', Items.ENCHANTING_TABLE)
            .define('r', Items.REDSTONE).define('b', Items.BOOK)
            .unlockedBy("has_enchanting_table", has(Items.ENCHANTING_TABLE)).save(autoEnchOut, recipeKey("auto_enchantment_table"));

        RecipeOutput sprinklerOut = recipeOutput.withConditions(new FeatureEnabledCondition("sprinkler"));
        shaped(RecipeCategory.REDSTONE, ModItems.SPRINKLER.get())
            .pattern("ibi").pattern("iii").pattern("   ")
            .define('i', Tags.Items.INGOTS_IRON).define('b', Items.IRON_BARS)
            .unlockedBy("has_iron_bars", has(Items.IRON_BARS)).save(sprinklerOut, recipeKey("sprinkler"));

        RecipeOutput breakerOut = recipeOutput.withConditions(new FeatureEnabledCondition("block_breaker"));
        shaped(RecipeCategory.REDSTONE, ModItems.BLOCK_BREAKER.get())
            .pattern("ccc").pattern("cpc").pattern("crc")
            .define('c', Tags.BlockItems.COBBLESTONES.item()).define('p', Items.DIAMOND_PICKAXE).define('r', Items.REDSTONE)
            .unlockedBy("has_redstone", has(Items.REDSTONE)).save(breakerOut, recipeKey("block_breaker"));

        RecipeOutput placerOut = recipeOutput.withConditions(new FeatureEnabledCondition("block_placer"));
        shaped(RecipeCategory.REDSTONE, ModItems.BLOCK_PLACER.get())
            .pattern("ccc").pattern("cpc").pattern("crc")
            .define('c', Tags.BlockItems.COBBLESTONES.item()).define('p', Items.PISTON).define('r', Items.REDSTONE)
            .unlockedBy("has_piston", has(Items.PISTON)).save(placerOut, recipeKey("block_placer"));

        RecipeOutput cannonOut = recipeOutput.withConditions(new FeatureEnabledCondition("item_cannon"));
        shaped(RecipeCategory.REDSTONE, ModItems.ITEM_CANNON.get())
            .pattern("iii").pattern(" d ").pattern("iri")
            .define('i', Tags.Items.INGOTS_IRON).define('d', Items.DISPENSER).define('r', Items.REDSTONE)
            .unlockedBy("has_dispenser", has(Items.DISPENSER)).save(cannonOut, recipeKey("item_cannon"));
        shaped(RecipeCategory.TOOLS, ModItems.POINTER.get())
            .pattern("  i").pattern(" r ").pattern("s  ")
            .define('i', Tags.Items.INGOTS_IRON).define('r', Items.REDSTONE).define('s', Tags.Items.RODS_WOODEN)
            .unlockedBy("has_redstone", has(Items.REDSTONE)).save(cannonOut, recipeKey("pointer"));

        RecipeOutput bigButtonOut = recipeOutput.withConditions(new FeatureEnabledCondition("big_button"));
        shaped(RecipeCategory.REDSTONE, ModItems.BIG_BUTTON.get())
            .pattern("ss").pattern("ss")
            .define('s', Items.STONE_BUTTON)
            .unlockedBy("has_button", has(Items.STONE_BUTTON)).save(bigButtonOut, recipeKey("big_button"));

        RecipeOutput targetOut = recipeOutput.withConditions(new FeatureEnabledCondition("target"));
        shaped(RecipeCategory.REDSTONE, ModItems.TARGET.get())
            .pattern("iii").pattern("iwi").pattern("iii")
            .define('i', Tags.Items.INGOTS_IRON).define('w', Items.WOOL.pick(DyeColor.RED))
            .unlockedBy("has_red_wool", has(Items.WOOL.pick(DyeColor.RED))).save(targetOut, recipeKey("target"));

        RecipeOutput pathOut = recipeOutput.withConditions(new FeatureEnabledCondition("path"));
        shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.PATH.get(), 4)
            .pattern("scs")
            .define('s', Items.STONE).define('c', Tags.BlockItems.COBBLESTONES.item())
            .unlockedBy("has_stone", has(Items.STONE)).save(pathOut, recipeKey("path"));

        RecipeOutput ropeOut = recipeOutput.withConditions(new FeatureEnabledCondition("rope_ladder"));
        shaped(RecipeCategory.DECORATIONS, ModItems.ROPE_LADDER.get(), 4)
            .pattern("s s").pattern("tlt").pattern("s s")
            .define('s', Items.STRING).define('t', Tags.Items.RODS_WOODEN).define('l', Items.LADDER)
            .unlockedBy("has_ladder", has(Items.LADDER)).save(ropeOut, recipeKey("rope_ladder"));

        RecipeOutput slimeOut = recipeOutput.withConditions(new FeatureEnabledCondition("slimalizer"));
        shaped(RecipeCategory.REDSTONE, ModItems.SLIMALIZER.get())
            .pattern("isi").pattern("srs").pattern("isi")
            .define('i', Tags.Items.INGOTS_IRON).define('s', Items.SLIME_BALL).define('r', Items.REDSTONE)
            .unlockedBy("has_slime_ball", has(Items.SLIME_BALL)).save(slimeOut, recipeKey("slimalizer"));

        RecipeOutput eggOut = recipeOutput.withConditions(new FeatureEnabledCondition("golden_egg"));
        shaped(RecipeCategory.MISC, ModItems.GOLDEN_EGG.get())
            .pattern("ggg").pattern("geg").pattern("ggg")
            .define('g', Tags.Items.INGOTS_GOLD).define('e', Items.EGG)
            .unlockedBy("has_egg", has(Items.EGG)).save(eggOut, recipeKey("golden_egg"));

        RecipeOutput cursorOut = recipeOutput.withConditions(new FeatureEnabledCondition("cursor"));
        shaped(RecipeCategory.TOOLS, ModItems.CURSOR.get())
            .pattern(" w ").pattern("wpw").pattern(" s ")
            .define('w', Items.WOOL.pick(DyeColor.WHITE)).define('p', Items.ENDER_PEARL).define('s', Tags.Items.RODS_WOODEN)
            .unlockedBy("has_ender_pearl", has(Items.ENDER_PEARL)).save(cursorOut, recipeKey("cursor"));

        RecipeOutput sonicOut = recipeOutput.withConditions(new FeatureEnabledCondition("sonic_glasses"));
        shaped(RecipeCategory.TOOLS, ModItems.SONIC_GLASSES.get())
            .pattern("ini").pattern("g g")
            .define('i', Tags.Items.INGOTS_IRON).define('n', Items.NOTE_BLOCK).define('g', Items.GLASS_PANE)
            .unlockedBy("has_note_block", has(Items.NOTE_BLOCK)).save(sonicOut, recipeKey("sonic_glasses"));

        RecipeOutput mapOut = recipeOutput.withConditions(new FeatureEnabledCondition("height_map"));
        shaped(RecipeCategory.TOOLS, ModItems.CARTOGRAPHER.get())
            .pattern("igi").pattern("imi").pattern("iii")
            .define('i', Tags.Items.INGOTS_IRON).define('g', Items.GLASS_PANE).define('m', Items.MAP)
            .unlockedBy("has_map", has(Items.MAP)).save(mapOut, recipeKey("cartographer"));
        shaped(RecipeCategory.DECORATIONS, ModItems.PROJECTOR.get())
            .pattern("igi").pattern("iri").pattern("iii")
            .define('i', Tags.Items.INGOTS_IRON).define('g', Items.GLOWSTONE_DUST).define('r', Items.REDSTONE)
            .unlockedBy("has_redstone", has(Items.REDSTONE)).save(mapOut, recipeKey("projector"));
    }

    private static Item woolForColor(DyeColor color) {
        return Items.WOOL.pick(color);
    }

    private static Item dyeItem(DyeColor color) {
        return Items.DYE.pick(color);
    }

    private static ResourceKey<Recipe<?>> recipeKey(String path) {
        return ResourceKey.create(Registries.RECIPE, OpenBlocks.id(path));
    }

}
