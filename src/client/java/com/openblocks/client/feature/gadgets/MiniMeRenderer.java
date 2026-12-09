package com.openblocks.client.feature.gadgets;

import com.mojang.blaze3d.vertex.PoseStack;
import com.openblocks.feature.gadgets.MiniMeEntity;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

/** Renders the Mini-Me with its owner's current skin asset when available. */
public final class MiniMeRenderer extends MobRenderer<MiniMeEntity, AvatarRenderState, PlayerModel> {
    public MiniMeRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER), false), 0.25F);
    }

    @Override
    protected void scale(AvatarRenderState state, PoseStack poseStack) {
        poseStack.scale(0.45F, 0.45F, 0.45F);
    }

    @Override
    public AvatarRenderState createRenderState() {
        return new AvatarRenderState();
    }

    @Override
    public void extractRenderState(MiniMeEntity entity, AvatarRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        PlayerSkin skin = null;
        var owner = entity.getOwnerUuid();
        if (owner.isPresent()) {
            UUID uuid = owner.get();
            var connection = Minecraft.getInstance().getConnection();
            PlayerInfo info = connection == null ? null : connection.getPlayerInfo(uuid);
            skin = info == null ? DefaultPlayerSkin.get(uuid) : info.getSkin();
        }
        if (skin == null) skin = DefaultPlayerSkin.getDefaultSkin();
        state.skin = skin;
    }

    @Override
    public Identifier getTextureLocation(AvatarRenderState state) {
        return state.skin == null ? DefaultPlayerSkin.getDefaultTexture() : state.skin.body().texturePath();
    }
}
