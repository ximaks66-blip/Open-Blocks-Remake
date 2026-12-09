package com.openblocks.feature.paint;

import com.openblocks.core.util.OpenBlocksInteractionResults;

import com.openblocks.OpenBlocksConfig;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Squeegee tool that cleans paint off a single face (or all faces when sneaking) of a {@link CanvasBlock}.
 */
public class SqueegeeItem extends Item {
    public SqueegeeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!OpenBlocksConfig.isFeatureEnabled("canvas")) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        if (level.getBlockEntity(context.getClickedPos()) instanceof CanvasBlockEntity canvas) {
            if (!level.isClientSide()) {
                Player player = context.getPlayer();
                if (player != null && player.isShiftKeyDown()) {
                    canvas.clearAll();
                } else {
                    canvas.clearFace(context.getClickedFace());
                }
                level.playSound(null, context.getClickedPos(), SoundEvents.SPONGE_ABSORB, SoundSource.BLOCKS, 0.7F, 1.4F);
            }
            return OpenBlocksInteractionResults.sidedSuccess(level.isClientSide());
        }
        return InteractionResult.PASS;
    }
}
