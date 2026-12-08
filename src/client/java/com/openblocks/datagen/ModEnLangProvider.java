package com.openblocks.datagen;

import com.openblocks.core.registry.ModBlocks;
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
