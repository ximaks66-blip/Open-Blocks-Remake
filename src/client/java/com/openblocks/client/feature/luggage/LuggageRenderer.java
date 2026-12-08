package com.openblocks.client.feature.luggage;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.luggage.LuggageEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Client-only renderer for {@link LuggageEntity}, switching texture when struck by lightning.
 */
public class LuggageRenderer extends MobRenderer<LuggageEntity, LuggageModel> {
    private static final ResourceLocation TEXTURE_NORMAL = OpenBlocks.id("textures/entity/luggage.png");
    private static final ResourceLocation TEXTURE_SPECIAL = OpenBlocks.id("textures/entity/luggage_special.png");

    public LuggageRenderer(EntityRendererProvider.Context context) {
        super(context, new LuggageModel(context.bakeLayer(LuggageModel.LAYER_LOCATION)), 0.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(LuggageEntity entity) {
        return entity.isSpecial() ? TEXTURE_SPECIAL : TEXTURE_NORMAL;
    }
}
