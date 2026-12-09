package com.openblocks.client.feature.luggage;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.luggage.LuggageEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

/**
 * Client-only renderer for {@link LuggageEntity}, switching texture when struck by lightning.
 */
public class LuggageRenderer extends MobRenderer<LuggageEntity, LuggageRenderState, LuggageModel> {
    private static final Identifier TEXTURE_NORMAL = OpenBlocks.id("textures/entity/luggage.png");
    private static final Identifier TEXTURE_SPECIAL = OpenBlocks.id("textures/entity/luggage_special.png");

    public LuggageRenderer(EntityRendererProvider.Context context) {
        super(context, new LuggageModel(context.bakeLayer(LuggageModel.LAYER_LOCATION)), 0.35F);
    }

    @Override
    public LuggageRenderState createRenderState() {
        return new LuggageRenderState();
    }

    @Override
    public void extractRenderState(LuggageEntity entity, LuggageRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.special = entity.isSpecial();
    }

    @Override
    public Identifier getTextureLocation(LuggageRenderState state) {
        return state.special ? TEXTURE_SPECIAL : TEXTURE_NORMAL;
    }
}
