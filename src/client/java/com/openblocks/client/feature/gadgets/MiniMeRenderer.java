package com.openblocks.client.feature.gadgets;

import com.mojang.blaze3d.vertex.PoseStack;
import com.openblocks.feature.gadgets.MiniMeEntity;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;

/**
 * Client renderer for {@link MiniMeEntity} using its owner's skin when available.
 */
public class MiniMeRenderer extends MobRenderer<MiniMeEntity, HumanoidModel<MiniMeEntity>> {
    public MiniMeRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.25F);
    }

    @Override
    protected void scale(MiniMeEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(0.45F, 0.45F, 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(MiniMeEntity entity) {
        var ownerOpt = entity.getOwnerUuid();
        if (ownerOpt.isPresent()) {
            UUID uuid = ownerOpt.get();
            var connection = Minecraft.getInstance().getConnection();
            if (connection != null) {
                PlayerInfo info = connection.getPlayerInfo(uuid);
                if (info != null) {
                    return info.getSkin().texture();
                }
            }
            return DefaultPlayerSkin.get(uuid).texture();
        }
        return DefaultPlayerSkin.getDefaultTexture();
    }
}
