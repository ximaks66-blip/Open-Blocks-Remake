package com.openblocks.client.feature.gadgets;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.openblocks.feature.gadgets.HeightMapData;
import com.openblocks.feature.gadgets.ProjectorBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.joml.Matrix4f;

/**
 * Renders holographic terrain quads above {@link ProjectorBlockEntity}.
 */
public class ProjectorBlockEntityRenderer implements BlockEntityRenderer<ProjectorBlockEntity> {
    public ProjectorBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(
        ProjectorBlockEntity blockEntity,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay
    ) {
        HeightMapData data = blockEntity.getMapData();
        if (data == null || data.heights().isEmpty() || data.colors().isEmpty()) {
            return;
        }

        int gridSize = data.gridSize();
        int count = Math.min(gridSize * gridSize, Math.min(data.heights().size(), data.colors().size()));
        if (count == 0) {
            return;
        }

        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (int i = 0; i < count; i++) {
            int h = data.heights().get(i);
            minY = Math.min(minY, h);
            maxY = Math.max(maxY, h);
        }
        float ySpan = Math.max(1.0F, maxY - minY);

        poseStack.pushPose();
        poseStack.translate(0.0, 0.65, 0.0);
        Matrix4f pose = poseStack.last().pose();
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.debugQuads());
        float cell = 1.0F / gridSize;

        for (int idx = 0; idx < count; idx++) {
            int gx = idx % gridSize;
            int gz = idx / gridSize;
            float x0 = gx * cell;
            float z0 = gz * cell;
            float x1 = x0 + cell;
            float z1 = z0 + cell;
            float h = ((data.heights().get(idx) - minY) / ySpan) * 0.45F + 0.04F;

            int rgb = data.colors().get(idx);
            int r = (rgb >>> 16) & 0xFF;
            int g = (rgb >>> 8) & 0xFF;
            int b = rgb & 0xFF;

            consumer.addVertex(pose, x0, h, z1).setColor(r, g, b, 190);
            consumer.addVertex(pose, x1, h, z1).setColor(r, g, b, 190);
            consumer.addVertex(pose, x1, h, z0).setColor(r, g, b, 190);
            consumer.addVertex(pose, x0, h, z0).setColor(r, g, b, 190);
        }
        poseStack.popPose();
    }
}
