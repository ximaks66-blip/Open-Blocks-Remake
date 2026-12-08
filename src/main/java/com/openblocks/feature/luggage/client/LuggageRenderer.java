package com.openblocks.feature.luggage.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.openblocks.feature.luggage.LuggageEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;

/** Deferred luggage crate renderer. */
public final class LuggageRenderer extends EntityRenderer<LuggageEntity, EntityRenderState> {
    public LuggageRenderer(EntityRendererProvider.Context context) { super(context); }

    @Override
    public EntityRenderState createRenderState() { return new EntityRenderState(); }

    @Override
    public void submit(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        collector.submitCustomGeometry(poseStack, RenderTypes.debugQuads(), (pose, consumer) -> {
            int color = 0xFF8E5A2A;
            float x0 = -0.35F, x1 = 0.35F, y0 = 0.0F, y1 = 0.55F, z0 = -0.25F, z1 = 0.25F;
            face(consumer, pose, x0,y0,z0, x0,y1,z0, x1,y1,z0, x1,y0,z0, color);
            face(consumer, pose, x1,y0,z1, x1,y1,z1, x0,y1,z1, x0,y0,z1, color);
            face(consumer, pose, x0,y0,z1, x0,y1,z1, x0,y1,z0, x0,y0,z0, color);
            face(consumer, pose, x1,y0,z0, x1,y1,z0, x1,y1,z1, x1,y0,z1, color);
            face(consumer, pose, x0,y1,z0, x0,y1,z1, x1,y1,z1, x1,y1,z0, 0xFFAE7947);
            face(consumer, pose, x0,y0,z1, x0,y0,z0, x1,y0,z0, x1,y0,z1, color);
        });
    }

    private static void face(VertexConsumer out, PoseStack.Pose pose,
            float x0,float y0,float z0, float x1,float y1,float z1,
            float x2,float y2,float z2, float x3,float y3,float z3, int color) {
        out.addVertex(pose,x0,y0,z0).setColor(color);
        out.addVertex(pose,x1,y1,z1).setColor(color);
        out.addVertex(pose,x2,y2,z2).setColor(color);
        out.addVertex(pose,x3,y3,z3).setColor(color);
    }
}
