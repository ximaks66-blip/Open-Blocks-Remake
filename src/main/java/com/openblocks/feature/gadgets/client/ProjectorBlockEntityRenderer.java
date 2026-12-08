package com.openblocks.feature.gadgets.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.openblocks.feature.gadgets.HeightMapData;
import com.openblocks.feature.gadgets.ProjectorBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;

public final class ProjectorBlockEntityRenderer implements BlockEntityRenderer<ProjectorBlockEntity, ProjectorBlockEntityRenderer.State> {
    public static final class State extends BlockEntityRenderState {
        private HeightMapData data;
    }

    public ProjectorBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(ProjectorBlockEntity blockEntity, State state, float partialTick, Vec3 cameraPos,
            net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(blockEntity, state, breakProgress);
        state.data = blockEntity.getMapData();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        HeightMapData data = state.data;
        if (data == null || data.heights().isEmpty() || data.colors().isEmpty()) return;
        int gridSize = data.gridSize();
        int count = Math.min(gridSize * gridSize, Math.min(data.heights().size(), data.colors().size()));
        if (gridSize <= 0 || count == 0) return;
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (int i = 0; i < count; i++) {
            int h = data.heights().get(i);
            minY = Math.min(minY, h);
            maxY = Math.max(maxY, h);
        }
        float ySpan = Math.max(1.0F, maxY - minY);
        int baseMinY = minY;
        poseStack.pushPose();
        poseStack.translate(0.0, 0.65, 0.0);
        collector.submitCustomGeometry(poseStack, RenderTypes.debugQuads(), (pose, consumer) -> {
            float cell = 1.0F / gridSize;
            for (int idx = 0; idx < count; idx++) {
                int gx = idx % gridSize;
                int gz = idx / gridSize;
                float x0 = gx * cell, z0 = gz * cell;
                float x1 = x0 + cell, z1 = z0 + cell;
                float y = ((data.heights().get(idx) - baseMinY) / ySpan) * 0.45F + 0.04F;
                int rgb = data.colors().get(idx);
                int r = (rgb >>> 16) & 0xFF, g = (rgb >>> 8) & 0xFF, b = rgb & 0xFF;
                consumer.addVertex(pose, x0, y, z1).setColor(r, g, b, 190);
                consumer.addVertex(pose, x1, y, z1).setColor(r, g, b, 190);
                consumer.addVertex(pose, x1, y, z0).setColor(r, g, b, 190);
                consumer.addVertex(pose, x0, y, z0).setColor(r, g, b, 190);
            }
        });
        poseStack.popPose();
    }
}
