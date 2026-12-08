package com.openblocks.feature.tank.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.openblocks.feature.tank.TankBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;

/** Deferred translucent fill for Tank blocks. The block's casing remains in the regular block pipeline. */
public final class TankBlockEntityRenderer implements BlockEntityRenderer<TankBlockEntity, TankBlockEntityRenderer.State> {
    private static final float INSET = 0.0625F;
    private static final float MAX = 1.0F - INSET;

    public static final class State extends BlockEntityRenderState {
        private int amount;
        private int capacity;
    }

    public TankBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(TankBlockEntity blockEntity, State state, float partialTick, Vec3 cameraPos,
            net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(blockEntity, state, breakProgress);
        state.amount = blockEntity.getFluid().getAmount();
        state.capacity = blockEntity.getCapacity();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (state.amount <= 0 || state.capacity <= 0) return;
        float ratio = Math.clamp((float) state.amount / state.capacity, 0.01F, 1.0F);
        float y = INSET + ratio * (1.0F - 2.0F * INSET);
        collector.submitCustomGeometry(poseStack, RenderTypes.debugQuads(), (pose, consumer) -> {
            int r = 104, g = 255, b = 62, a = 210;
            quad(consumer, pose, INSET, y, INSET, INSET, y, MAX, MAX, y, MAX, MAX, y, INSET, r, g, b, a);
            quad(consumer, pose, MAX, y, INSET, MAX, INSET, INSET, INSET, INSET, INSET, INSET, y, INSET, r, g, b, a);
            quad(consumer, pose, INSET, y, MAX, INSET, INSET, MAX, MAX, INSET, MAX, MAX, y, MAX, r, g, b, a);
            quad(consumer, pose, INSET, y, INSET, INSET, INSET, INSET, INSET, INSET, MAX, INSET, y, MAX, r, g, b, a);
            quad(consumer, pose, MAX, y, MAX, MAX, INSET, MAX, MAX, INSET, INSET, MAX, y, INSET, r, g, b, a);
        });
    }

    private static void quad(com.mojang.blaze3d.vertex.VertexConsumer consumer, PoseStack.Pose pose,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float x2, float y2, float z2, float x3, float y3, float z3, int r, int g, int b, int a) {
        consumer.addVertex(pose, x0, y0, z0).setColor(r, g, b, a);
        consumer.addVertex(pose, x1, y1, z1).setColor(r, g, b, a);
        consumer.addVertex(pose, x2, y2, z2).setColor(r, g, b, a);
        consumer.addVertex(pose, x3, y3, z3).setColor(r, g, b, a);
    }
}
