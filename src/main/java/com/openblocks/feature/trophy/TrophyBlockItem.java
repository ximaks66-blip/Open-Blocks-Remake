package com.openblocks.feature.trophy;

import java.util.function.Consumer;

import net.minecraft.world.item.component.TooltipDisplay;

import com.openblocks.core.registry.ModDataComponents;
import com.openblocks.core.registry.ModItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/**
 * {@link BlockItem} for {@link TrophyBlock} storing mob identity in {@link ModDataComponents#TROPHY_DATA}.
 */
public class TrophyBlockItem extends BlockItem {
    public static final List<Identifier> CLASSIC_TROPHIES = List.of(
        Identifier.withDefaultNamespace("chicken"),
        Identifier.withDefaultNamespace("creeper"),
        Identifier.withDefaultNamespace("skeleton"),
        Identifier.withDefaultNamespace("cow"),
        Identifier.withDefaultNamespace("pig"),
        Identifier.withDefaultNamespace("spider"),
        Identifier.withDefaultNamespace("zombie"),
        Identifier.withDefaultNamespace("enderman"),
        Identifier.withDefaultNamespace("blaze"),
        Identifier.withDefaultNamespace("villager"),
        Identifier.withDefaultNamespace("squid"),
        Identifier.withDefaultNamespace("wolf")
    );

    public TrophyBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static ItemStack createStack(Identifier entityTypeId) {
        ItemStack stack = new ItemStack(ModItems.TROPHY);
        stack.set(ModDataComponents.TROPHY_DATA, new TrophyData(entityTypeId));
        return stack;
    }

    public static Identifier getEntityTypeId(ItemStack stack) {
        TrophyData data = stack.get(ModDataComponents.TROPHY_DATA);
        return data != null ? data.entityTypeId() : TrophyBlockEntity.DEFAULT_ENTITY_TYPE;
    }

    @Override
    public Component getName(ItemStack stack) {
        Identifier id = getEntityTypeId(stack);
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
        TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder,
        TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        Identifier id = getEntityTypeId(stack);
        tooltipAdder.accept(Component.literal(id.toString()).withStyle(ChatFormatting.GRAY));
    }
}
