package com.openblocks.feature.glider.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.openblocks.OpenBlocks;
import com.openblocks.feature.glider.GliderHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

/** Player glider layer drawing fabric wings through the deferred collector. */
public final class GliderLayerRenderer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(OpenBlocks.id("hang_glider"), "main");
    private static final Identifier TEXTURE = OpenBlocks.id("textures/entity/hang_glider.png");

    public GliderLayerRenderer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer) { super(renderer); }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight,
            AvatarRenderState state, float limbSwing, float limbSwingAmount) {
        if (Minecraft.getInstance().level == null
                || !(Minecraft.getInstance().level.getEntity(state.id) instanceof Player player)
                || !GliderHandler.isDeployed(player)) return;
        poseStack.pushPose();
        poseStack.translate(0.0F, -0.55F, 0.0F);
        if (state.isCrouching) poseStack.translate(0.0F, 0.12F, 0.0F);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(TEXTURE, false), (pose, consumer) -> {
            consumer.setNormal(pose, 0.0F, 1.0F, 0.0F);
            wing(consumer, pose, -1.5F, -0.05F, -0.5F, 0.0F, -0.05F, 0.5F, packedLight);
            wing(consumer, pose, 0.0F, -0.05F, 0.5F, 1.5F, -0.05F, -0.5F, packedLight);
            consumer.addVertex(pose, -0.04F, 0.0F, -0.6F).setColor(255,255,255,255).setUv(0,0.5F).setLight(packedLight);
            consumer.addVertex(pose, 0.04F, 0.0F, -0.6F).setColor(255,255,255,255).setUv(0.1F,0.5F).setLight(packedLight);
            consumer.addVertex(pose, 0.04F, 0.0F, 0.6F).setColor(255,255,255,255).setUv(0.1F,1).setLight(packedLight);
            consumer.addVertex(pose, -0.04F, 0.0F, 0.6F).setColor(255,255,255,255).setUv(0,1).setLight(packedLight);
        });
        poseStack.popPose();
    }

    private static void wing(VertexConsumer out, PoseStack.Pose pose,
            float x0,float y0,float z0,float x1,float y1,float z1,int light) {
        out.addVertex(pose,x0,y0,z0).setColor(255,255,255,255).setUv(0,0).setLight(light);
        out.addVertex(pose,x1,y1,z1).setColor(255,255,255,255).setUv(1,0).setLight(light);
        out.addVertex(pose,x1,0.0F,z1).setColor(255,255,255,255).setUv(1,1).setLight(light);
        out.addVertex(pose,x0,0.0F,z0).setColor(255,255,255,255).setUv(0,1).setLight(light);
    }
}
