package com.openblocks.feature.gadgets.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.openblocks.OpenBlocks;
import com.openblocks.feature.gadgets.MiniMeEntity;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;

/** Humanoid Mini-Me model using the 26.1 entity render state pipeline. */
public final class MiniMeRenderer extends MobRenderer<MiniMeEntity, MiniMeRenderer.State, HumanoidModel<HumanoidRenderState>> {
    private static final Identifier FALLBACK = OpenBlocks.id("textures/entity/mini_me.png");

    public static final class State extends HumanoidRenderState {
        private UUID owner;
    }

    public MiniMeRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.25F);
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(MiniMeEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.owner = entity.getOwnerUuid().orElse(null);
    }

    @Override
    protected void scale(State state, PoseStack poseStack) { poseStack.scale(0.45F, 0.45F, 0.45F); }

    @Override
    public Identifier getTextureLocation(State state) {
        if (state.owner == null) return DefaultPlayerSkin.getDefaultSkin().body().texturePath();
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            var info = connection.getPlayerInfo(state.owner);
            if (info != null) return info.getSkin().body().texturePath();
        }
        return DefaultPlayerSkin.get(state.owner).body().texturePath();
    }
}
