package com.openblocks.datagen;

import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModEntities;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.DyeColor;

/**
 * Generates English ({@code en_us}) localization strings.
 */
public class ModEnLangProvider extends FabricLanguageProvider {
    public ModEnLangProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, "en_us", registryLookup);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registryLookup, TranslationBuilder builder) {
        builder.add("itemGroup.openblocks.main", "OpenBlocks Modern");
        builder.add("tag.item.c.buckets", "Buckets");
        builder.add("tag.item.trinkets.chest.back", "Back Slot Items");
        builder.add("tag.item.trinkets.head.hat", "Headwear");

        // Stage 1
        for (DyeColor color : DyeColor.values()) {
            builder.add(ModBlocks.ELEVATORS.get(color), formatColorEn(color) + " Elevator");
        }
        builder.add(ModTags.Items.ELEVATORS, "Elevators");
        builder.add(ModBlocks.SPONGE, "Sponge");
        builder.add(ModItems.SPONGE_ON_A_STICK, "Sponge on a Stick");
        builder.add(ModBlocks.FAN, "Fan");
        builder.add(ModBlocks.BEAR_TRAP, "Bear Trap");

        // Stage 2
        builder.add(ModBlocks.LIQUID_XP, "Liquid XP");
        builder.add(ModItems.LIQUID_XP_BUCKET, "Liquid XP Bucket");
        builder.add(ModBlocks.TANK, "Tank");
        builder.add(ModBlocks.VACUUM_HOPPER, "Vacuum Hopper");
        builder.add(ModBlocks.XP_DRAIN, "XP Drain");
        builder.add(ModBlocks.XP_SHOWER, "XP Shower");
        builder.add("container.openblocks.vacuum_hopper", "Vacuum Hopper");
        builder.add("tooltip.openblocks.tank.fluid", "%s: %s / %s mB");
        builder.add("tooltip.openblocks.vacuum_hopper.xp", "Liquid XP: %s / %s mB");

        // Stage 3
        builder.add(ModBlocks.GRAVE, "Grave");
        builder.add(ModItems.GLIDER_WING, "Glider Wing");
        builder.add(ModItems.HANG_GLIDER, "Hang Glider");
        builder.add(ModItems.LUGGAGE, "Luggage");
        builder.add(ModEntities.LUGGAGE, "Luggage");
        builder.add("entity.openblocks.luggage.special", "Special Luggage");
        builder.add("tooltip.openblocks.luggage.special", "Supercharged (54 Slots)");
        builder.add(ModItems.SLEEPING_BAG, "Sleeping Bag");
        builder.add(ModItems.DEV_NULL, "/dev/null");
        builder.add("tooltip.openblocks.dev_null.stored", "Filtering: %s (%s)");
        builder.add("tooltip.openblocks.dev_null.empty", "Empty (Shift+Right-Click to configure)");
        builder.add("command.openblocks.inventory.list.empty", "No inventory backups found for %s.");
        builder.add("command.openblocks.inventory.list.header", "Backups for %s (%s):");
        builder.add("command.openblocks.inventory.restore.failed", "Could not restore backup for %s.");
        builder.add("command.openblocks.inventory.restore.success", "Restored %s item stacks to %s.");

        // Stage 4
        builder.add(ModBlocks.BUILDING_GUIDE, "Building Guide");
        builder.add(ModBlocks.ENHANCED_BUILDING_GUIDE, "Enhanced Building Guide");
        builder.add(ModBlocks.CANVAS, "Canvas");
        builder.add(ModBlocks.PAINT_MIXER, "Paint Mixer");
        builder.add(ModBlocks.SKY_BLOCK, "Sky Block");
        builder.add(ModBlocks.INVERTED_SKY_BLOCK, "Inverted Sky Block");
        builder.add(ModBlocks.TROPHY, "Trophy");
        builder.add("block.openblocks.trophy.named", "%s Trophy");
        builder.add(ModItems.PAINT_CAN, "Paint Can");
        builder.add(ModItems.PAINT_BRUSH, "Paint Brush");
        builder.add(ModItems.SQUEEGEE, "Squeegee");
        builder.add("container.openblocks.paint_mixer", "Paint Mixer");
        builder.add("button.openblocks.paint_mixer.mix", "Mix Paint");
        builder.add("tooltip.openblocks.paint_can", "Color %s · Paint %s");
        builder.add("tooltip.openblocks.paint_brush", "Color %s · Charges %s");
        builder.add("message.openblocks.guide.status", "%s · X %s Y %s Z %s");

        // Stage 5
        builder.add(ModBlocks.XP_BOTTLER, "XP Bottler");
        builder.add(ModBlocks.AUTO_ANVIL, "Auto Anvil");
        builder.add(ModBlocks.AUTO_ENCHANTMENT_TABLE, "Auto Enchantment Table");
        builder.add(ModBlocks.SPRINKLER, "Sprinkler");
        builder.add(ModBlocks.BLOCK_BREAKER, "Block Breaker");
        builder.add(ModBlocks.BLOCK_PLACER, "Block Placer");
        builder.add(ModBlocks.ITEM_CANNON, "Item Cannon");
        builder.add(ModItems.POINTER, "Pointer");
        builder.add(ModBlocks.BIG_BUTTON, "Big Button");
        builder.add(ModBlocks.TARGET, "Target");
        builder.add(ModBlocks.PATH, "Path");
        builder.add(ModBlocks.ROPE_LADDER, "Rope Ladder");
        builder.add(ModBlocks.SLIMALIZER, "Slimalizer");
        builder.add(ModBlocks.HEAL_BLOCK, "Heal Block");
        builder.add(ModItems.GOLDEN_EGG, "Golden Egg");
        builder.add(ModEntities.MINI_ME, "Mini-Me");
        builder.add(ModItems.CURSOR, "Cursor");
        builder.add(ModItems.SONIC_GLASSES, "Sonic Glasses");
        builder.add(ModItems.CARTOGRAPHER, "Cartographer");
        builder.add(ModBlocks.PROJECTOR, "Map Projector");
        builder.add("container.openblocks.xp_bottler", "XP Bottler");
        builder.add("container.openblocks.auto_anvil", "Auto Anvil");
        builder.add("container.openblocks.auto_enchantment_table", "Auto Enchantment Table");
        builder.add("message.openblocks.pointer.saved", "Saved target (%s, %s, %s)");
        builder.add("message.openblocks.pointer.linked", "Linked Item Cannon to (%s, %s, %s)");
        builder.add("tooltip.openblocks.pointer.target", "Target: %s, %s, %s");
        builder.add("message.openblocks.big_button.duration", "Pulse duration: %s ticks");
        builder.add("message.openblocks.cursor.bound", "Cursor bound to (%s, %s, %s)");
        builder.add("message.openblocks.cursor.too_far", "Target block is too far away");
        builder.add("message.openblocks.cursor.unloaded", "Target chunk is not loaded");
        builder.add("tooltip.openblocks.cursor.target", "Bound: %s, %s, %s");
        builder.add("message.openblocks.cartographer.recorded", "Height map recorded");
        builder.add("tooltip.openblocks.cartographer.recorded", "Recorded around (%s, %s)");
        builder.add("tooltip.openblocks.jade.grave_owner", "Owner: %s");
        builder.add("tooltip.openblocks.jade.grave_items", "Items: %s");
        builder.add("jei.openblocks.info.paint_mixer", "Mixes Milk and CMYK dyes into colored Paint Cans.");
        builder.add("jei.openblocks.info.xp_bottler", "Fills Glass Bottles using Liquid XP (c:experience).");
        builder.add("jei.openblocks.info.auto_anvil", "Repairs and combines items using Liquid XP.");
        builder.add("jei.openblocks.info.auto_enchantment_table", "Enchants items using Liquid XP and nearby bookshelves.");
        builder.add("jei.openblocks.info.cursor", "Shift+Right-Click to bind a block, Right-Click to interact remotely.");
        builder.add("jei.openblocks.info.item_cannon", "Launches items toward target coordinates set by a Pointer.");
    }

    private static String formatColorEn(DyeColor color) {
        String[] parts = color.getName().split("_");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(parts[i].charAt(0))).append(parts[i].substring(1));
        }
        return sb.toString();
    }
}
