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
                new ItemStack(ModItems.PAINT_MIXER.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.openblocks.info.paint_mixer"));
        registration.addIngredientInfo(
                new ItemStack(ModItems.XP_BOTTLER.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.openblocks.info.xp_bottler"));
        registration.addIngredientInfo(
                new ItemStack(ModItems.AUTO_ANVIL.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.openblocks.info.auto_anvil"));
        registration.addIngredientInfo(
                new ItemStack(ModItems.AUTO_ENCHANTMENT_TABLE.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.openblocks.info.auto_enchantment_table"));
        registration.addIngredientInfo(
                new ItemStack(ModItems.CURSOR.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.openblocks.info.cursor"));
        registration.addIngredientInfo(
                new ItemStack(ModItems.ITEM_CANNON.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.openblocks.info.item_cannon"));
    }
}
