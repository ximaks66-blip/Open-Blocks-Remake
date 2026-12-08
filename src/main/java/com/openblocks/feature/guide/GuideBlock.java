package com.openblocks.feature.guide;

import com.openblocks.OpenBlocksConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Building Guide block projecting holographic block shapes without any {@code BlockEntityTicker}.
 */
public class GuideBlock extends Block implements EntityBlock {
    private final boolean enhanced;

    public GuideBlock(boolean enhanced) {
        super(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_LIGHT_GRAY)
            .strength(1.5F)
            .sound(SoundType.STONE)
            .noOcclusion());
        this.enhanced = enhanced;
    }

    public boolean isEnhanced() {
        return this.enhanced;
    }

    @Override
    protected ItemInteractionResult useItemOn(
        ItemStack stack,
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        BlockHitResult hitResult
    ) {
        if (!OpenBlocksConfig.isFeatureEnabled("building_guide")) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (stack.getItem() instanceof DyeItem dye) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof GuideBlockEntity guide) {
                guide.setColor(dye.getDyeColor().getTextureDiffuseColor() & 0xFFFFFF);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        BlockHitResult hitResult
    ) {
        if (!OpenBlocksConfig.isFeatureEnabled("building_guide")) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof GuideBlockEntity guide) {
            if (player.isShiftKeyDown()) {
                guide.cycleShape();
            } else {
                Direction face = hitResult.getDirection();
                if (this.enhanced && face.getAxis() != Direction.Axis.Y) {
                    guide.incrementAxis(face.getAxis(), 1);
                } else if (this.enhanced && face == Direction.UP) {
                    guide.incrementAxis(Direction.Axis.Y, 1);
                } else {
                    guide.incrementUniformSize(1);
                }
            }
            player.displayClientMessage(
                Component.translatable(
                    "message.openblocks.guide.status",
                    guide.getShape().name(),
                    guide.getSizeX(),
                    guide.getSizeY(),
                    guide.getSizeZ()
                ),
                true
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GuideBlockEntity(pos, state);
    }
}
