package com.openblocks.feature.paint.client;

import com.openblocks.feature.paint.CanvasBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

/**
 * Client-only {@link BakedModelWrapper} assigning per-direction {@code tintIndex} values ({@code 0..5})
 * so {@link CanvasBlockEntity} can color all 6 faces independently via chunk mesh baking.
 */
public class CanvasBakedModel extends BakedModelWrapper<BakedModel> implements IDynamicBakedModel {
    public CanvasBakedModel(BakedModel originalModel) {
        super(originalModel);
    }

    @Override
    public List<BakedQuad> getQuads(
        @Nullable BlockState state,
        @Nullable Direction side,
        RandomSource rand,
        ModelData extraData,
        @Nullable RenderType renderType
    ) {
        List<BakedQuad> base = super.getQuads(state, side, rand, extraData, renderType);
        if (base.isEmpty()) {
            return base;
        }
        List<BakedQuad> tinted = new ArrayList<>(base.size());
        for (BakedQuad quad : base) {
            int tintIndex = quad.getDirection().get3DDataValue();
            tinted.add(new BakedQuad(
                quad.getVertices(),
                tintIndex,
                quad.getDirection(),
                quad.getSprite(),
                quad.isShade(),
                quad.hasAmbientOcclusion()
            ));
        }
        return tinted;
    }
}
