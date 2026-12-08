package com.openblocks.client.feature.paint;

import com.openblocks.feature.paint.CanvasBlockEntity;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * FRAPI {@link ForwardingBakedModel} for {@link com.openblocks.feature.paint.CanvasBlock} that reads
 * per-face RGB colors from {@link BlockAndTintGetter#getBlockEntityRenderData(BlockPos)}.
 */
public class CanvasBakedModel extends ForwardingBakedModel {
    public CanvasBakedModel(BakedModel wrapped) {
        super(wrapped);
    }

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(
        BlockAndTintGetter blockView,
        BlockState state,
        BlockPos pos,
        Supplier<RandomSource> randomSupplier,
        RenderContext context
    ) {
        Object renderData = blockView.getBlockEntityRenderData(pos);
        int[] colors = (renderData instanceof int[] arr && arr.length == 6) ? arr : null;
        if (colors == null && blockView.getBlockEntity(pos) instanceof CanvasBlockEntity canvas
            && canvas.getRenderData() instanceof int[] fallbackArr && fallbackArr.length == 6) {
            colors = fallbackArr;
        }

        TextureAtlasSprite sprite = this.wrapped.getParticleIcon();
        QuadEmitter emitter = context.getEmitter();
        for (Direction dir : Direction.values()) {
            emitter.square(dir, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
            emitter.spriteBake(sprite, MutableQuadView.BAKE_LOCK_UV);
            emitter.cullFace(dir);
            if (colors != null) {
                int argb = 0xFF000000 | (colors[dir.get3DDataValue()] & 0xFFFFFF);
                emitter.color(argb, argb, argb, argb);
                emitter.colorIndex(-1);
            } else {
                emitter.color(-1, -1, -1, -1);
                emitter.colorIndex(dir.get3DDataValue());
            }
            emitter.emit();
        }
    }
}
