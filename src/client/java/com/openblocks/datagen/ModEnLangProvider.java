package com.openblocks.datagen;

import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModEntities;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.DyeColor;

/**
 * Generates English ({@code en_us}) localization strings.
 */
public class ModEnLangProvider extends FabricLanguageProvider {
    public ModEnLangProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, "en_us", registryLookup);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registryLookup, TranslationBuilder builder) {
        builder.add("itemGroup.openblocks.main", "OpenBlocks Modern");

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
