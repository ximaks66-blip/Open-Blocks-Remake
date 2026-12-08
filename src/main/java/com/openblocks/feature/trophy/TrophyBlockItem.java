package com.openblocks.feature.trophy;

import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/**
 * {@link BlockItem} for {@link TrophyBlock} storing mob identity in {@link ModDataComponents#TROPHY_DATA}.
 */
public class TrophyBlockItem extends BlockItem {
    public static final List<ResourceLocation> CLASSIC_TROPHIES = List.of(
        ResourceLocation.withDefaultNamespace("chicken"),
        ResourceLocation.withDefaultNamespace("creeper"),
        ResourceLocation.withDefaultNamespace("skeleton"),
        ResourceLocation.withDefaultNamespace("cow"),
        ResourceLocation.withDefaultNamespace("pig"),
        ResourceLocation.withDefaultNamespace("spider"),
        ResourceLocation.withDefaultNamespace("zombie"),
        ResourceLocation.withDefaultNamespace("enderman"),
        ResourceLocation.withDefaultNamespace("blaze"),
        ResourceLocation.withDefaultNamespace("villager"),
        ResourceLocation.withDefaultNamespace("squid"),
        ResourceLocation.withDefaultNamespace("wolf")
    );

    public TrophyBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static ItemStack createStack(ResourceLocation entityTypeId) {
        ItemStack stack = new ItemStack(ModItems.TROPHY);
        stack.set(ModDataComponents.TROPHY_DATA, new TrophyData(entityTypeId));
        return stack;
    }

    public static ResourceLocation getEntityTypeId(ItemStack stack) {
        TrophyData data = stack.get(ModDataComponents.TROPHY_DATA);
        return data != null ? data.entityTypeId() : TrophyBlockEntity.DEFAULT_ENTITY_TYPE;
    }

    @Override
    public Component getName(ItemStack stack) {
        ResourceLocation id = getEntityTypeId(stack);
        var entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(id);
        if (entityType.isPresent()) {
            return Component.translatable("block.openblocks.trophy.named", entityType.get().getDescription());
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        List<Component> tooltipComponents,
        TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        ResourceLocation id = getEntityTypeId(stack);
        tooltipComponents.add(Component.literal(id.toString()).withStyle(ChatFormatting.GRAY));
    }
}
