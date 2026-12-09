package com.openblocks.feature.paint;

import java.util.function.Consumer;

import net.minecraft.world.item.component.TooltipDisplay;

import com.openblocks.core.util.OpenBlocksInteractionResults;

import com.openblocks.OpenBlocksConfig;
import com.openblocks.core.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Paint Brush item storing its active color and charges in {@link ModDataComponents#PAINT_BRUSH_DATA}.
 */
public class PaintBrushItem extends Item {
    private static final Block[][] VANILLA_PAINTABLE_FAMILIES = {
        colorFamily(Blocks.WOOL),
        colorFamily(Blocks.CONCRETE),
        colorFamily(Blocks.DYED_TERRACOTTA),
        colorFamily(Blocks.STAINED_GLASS),
        colorFamily(Blocks.CARPET)
    };

    private static Block[] colorFamily(ColorCollection<Block> blocks) {
        return blocks.asList().toArray(Block[]::new);
    }

    public PaintBrushItem(Properties properties) {
        super(properties);
    }

    public static PaintBrushData getData(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.PAINT_BRUSH_DATA, PaintBrushData.EMPTY);
    }

    public static boolean dipIntoCan(ItemStack brush, ItemStack can, boolean creative) {
        if (!(brush.getItem() instanceof PaintBrushItem) || !(can.getItem() instanceof PaintCanItem)) {
            return false;
        }
        PaintCanData canData = PaintCanItem.getData(can);
        if (canData.amount() <= 0) {
            return false;
        }
        int maxCharges = OpenBlocksConfig.getData().paintBrushMaxCharges;
        brush.set(ModDataComponents.PAINT_BRUSH_DATA, new PaintBrushData(canData.color() & 0xFFFFFF, maxCharges));
        if (!creative) {
            int remaining = canData.amount() - 1;
            if (remaining <= 0) {
                can.remove(ModDataComponents.PAINT_CAN_DATA);
            } else {
                can.set(ModDataComponents.PAINT_CAN_DATA, new PaintCanData(canData.color(), remaining));
            }
        }
        return true;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack brush = player.getItemInHand(hand);
        if (!OpenBlocksConfig.isFeatureEnabled("canvas")) {
            return InteractionResult.PASS;
        }
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack other = player.getItemInHand(otherHand);
        if (other.getItem() instanceof PaintCanItem) {
            if (!level.isClientSide() && dipIntoCan(brush, other, player.getAbilities().instabuild)) {
                level.playSound(null, player.blockPosition(), SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.5F, 1.3F);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!OpenBlocksConfig.isFeatureEnabled("canvas")) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        ItemStack brush = context.getItemInHand();
        PaintBrushData data = getData(brush);
        if (data.charges() <= 0) {
            return InteractionResult.PASS;
        }

        if (level.getBlockEntity(context.getClickedPos()) instanceof CanvasBlockEntity canvas) {
            if (!level.isClientSide()) {
                canvas.setFaceColor(context.getClickedFace(), data.color());
                consumeCharge(brush, data, context.getPlayer());
                level.playSound(null, context.getClickedPos(), SoundEvents.SLIME_SQUISH_SMALL, SoundSource.BLOCKS, 0.5F, 1.2F);
            }
            return OpenBlocksInteractionResults.sidedSuccess(level.isClientSide());
        }
        if (level.isClientSide()) {
            return isVanillaPaintable(level.getBlockState(context.getClickedPos()).getBlock(), data.color())
                ? OpenBlocksInteractionResults.sidedSuccess(true) : InteractionResult.PASS;
        }
        if (recolorVanillaBlock(level, context.getClickedPos(), data.color())) {
            consumeCharge(brush, data, context.getPlayer());
            level.playSound(null, context.getClickedPos(), SoundEvents.SLIME_SQUISH_SMALL, SoundSource.BLOCKS, 0.5F, 1.2F);
            return OpenBlocksInteractionResults.sidedSuccess(false);
        }
        return InteractionResult.PASS;
    }

    private static void consumeCharge(ItemStack brush, PaintBrushData data, Player player) {
        if (player != null && player.getAbilities().instabuild) {
            return;
        }
        int nextCharges = data.charges() - 1;
        if (nextCharges <= 0) {
            brush.remove(ModDataComponents.PAINT_BRUSH_DATA);
        } else {
            brush.set(ModDataComponents.PAINT_BRUSH_DATA, new PaintBrushData(data.color(), nextCharges));
        }
    }

    private static boolean recolorVanillaBlock(Level level, BlockPos pos, int rgb) {
        Block current = level.getBlockState(pos).getBlock();
        DyeColor color = nearestDyeColor(rgb);
        for (Block[] family : VANILLA_PAINTABLE_FAMILIES) {
            for (int i = 0; i < family.length; i++) {
                if (family[i] == current) {
                    Block replacement = family[color.getId()];
                    if (replacement == current) {
                        return false;
                    }
                    BlockState replacementState = replacement.defaultBlockState();
                    return level.setBlock(pos, replacementState, Block.UPDATE_ALL);
                }
            }
        }
        return false;
    }

    private static boolean isVanillaPaintable(Block current, int rgb) {
        int colorId = nearestDyeColor(rgb).getId();
        for (Block[] family : VANILLA_PAINTABLE_FAMILIES) {
            for (Block block : family) {
                if (block == current) {
                    return family[colorId] != current;
                }
            }
        }
        return false;
    }

    private static DyeColor nearestDyeColor(int rgb) {
        DyeColor nearest = DyeColor.WHITE;
        long bestDistance = Long.MAX_VALUE;
        for (DyeColor dye : DyeColor.values()) {
            int target = dye.getTextureDiffuseColor();
            int dr = ((rgb >>> 16) & 0xFF) - ((target >>> 16) & 0xFF);
            int dg = ((rgb >>> 8) & 0xFF) - ((target >>> 8) & 0xFF);
            int db = (rgb & 0xFF) - (target & 0xFF);
            long distance = (long) dr * dr + (long) dg * dg + (long) db * db;
            if (distance < bestDistance) {
                nearest = dye;
                bestDistance = distance;
            }
        }
        return nearest;
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder,
        TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        PaintBrushData data = getData(stack);
        if (data.charges() > 0) {
            tooltipAdder.accept(
                Component.translatable(
                    "tooltip.openblocks.paint_brush",
                    String.format("#%06X", data.color() & 0xFFFFFF),
                    data.charges()
                ).withStyle(ChatFormatting.GRAY)
            );
        }
    }
}
