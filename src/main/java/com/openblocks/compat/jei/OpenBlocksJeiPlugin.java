package com.openblocks.compat.jei;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Optional JEI Fabric plugin providing machine descriptions (compiled via {@code modCompileOnly}).
 */
@JeiPlugin
public class OpenBlocksJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_UID = OpenBlocks.id("jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addIngredientInfo(
            new ItemStack(ModItems.PAINT_MIXER),
            VanillaTypes.ITEM_STACK,
            Component.translatable("jei.openblocks.info.paint_mixer")
        );
        registration.addIngredientInfo(
            new ItemStack(ModItems.XP_BOTTLER),
            VanillaTypes.ITEM_STACK,
            Component.translatable("jei.openblocks.info.xp_bottler")
        );
        registration.addIngredientInfo(
            new ItemStack(ModItems.AUTO_ANVIL),
            VanillaTypes.ITEM_STACK,
            Component.translatable("jei.openblocks.info.auto_anvil")
        );
        registration.addIngredientInfo(
            new ItemStack(ModItems.AUTO_ENCHANTMENT_TABLE),
            VanillaTypes.ITEM_STACK,
            Component.translatable("jei.openblocks.info.auto_enchantment_table")
        );
        registration.addIngredientInfo(
            new ItemStack(ModItems.CURSOR),
            VanillaTypes.ITEM_STACK,
            Component.translatable("jei.openblocks.info.cursor")
        );
        registration.addIngredientInfo(
            new ItemStack(ModItems.ITEM_CANNON),
            VanillaTypes.ITEM_STACK,
            Component.translatable("jei.openblocks.info.item_cannon")
        );
    }
}
