package com.openblocks.feature.guide.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.openblocks.Config;
import com.openblocks.feature.guide.GuideBlockEntity;
import com.openblocks.feature.guide.GuideShape;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;

/** Building Guide wireframe submitted to Minecraft's deferred renderer without persistent GPU buffers. */
public final class GuideBlockEntityRenderer implements BlockEntityRenderer<GuideBlockEntity, GuideBlockEntityRenderer.State> {
    public static final class State extends BlockEntityRenderState {
        private List<GuideShape.Vec3iPos> points = List.of();
        private int color;
    }

    public GuideBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(GuideBlockEntity blockEntity, State state, float partialTick, Vec3 cameraPos,
            net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(blockEntity, state, breakProgress);
        state.color = blockEntity.getColor();
        state.points = Config.isFeatureEnabled("building_guide") && blockEntity.isActive()
            ? blockEntity.getShape().generatePoints(blockEntity.getSizeX(), blockEntity.getSizeY(), blockEntity.getSizeZ())
            : List.of();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (state.points.isEmpty()) return;
        int r = (state.color >>> 16) & 0xFF;
        int g = (state.color >>> 8) & 0xFF;
        int b = state.color & 0xFF;
        collector.submitCustomGeometry(poseStack, RenderTypes.linesTranslucent(), (pose, consumer) -> {
            consumer.setLineWidth(1.5F);
            for (GuideShape.Vec3iPos point : state.points) {
                float x0 = point.x() + 0.05F, y0 = point.y() + 0.05F, z0 = point.z() + 0.05F;
                float x1 = point.x() + 0.95F, y1 = point.y() + 0.95F, z1 = point.z() + 0.95F;
                line(consumer, pose, x0, y0, z0, x1, y0, z0, r, g, b);
                line(consumer, pose, x1, y0, z0, x1, y0, z1, r, g, b);
                line(consumer, pose, x1, y0, z1, x0, y0, z1, r, g, b);
                line(consumer, pose, x0, y0, z1, x0, y0, z0, r, g, b);
                line(consumer, pose, x0, y1, z0, x1, y1, z0, r, g, b);
                line(consumer, pose, x1, y1, z0, x1, y1, z1, r, g, b);
                line(consumer, pose, x1, y1, z1, x0, y1, z1, r, g, b);
                line(consumer, pose, x0, y1, z1, x0, y1, z0, r, g, b);
                line(consumer, pose, x0, y0, z0, x0, y1, z0, r, g, b);
                line(consumer, pose, x1, y0, z0, x1, y1, z0, r, g, b);
                line(consumer, pose, x1, y0, z1, x1, y1, z1, r, g, b);
                line(consumer, pose, x0, y0, z1, x0, y1, z1, r, g, b);
            }
        });
    }

    @Override
    public boolean shouldRenderOffScreen() { return true; }

    @Override
    public int getViewDistance() { return 128; }

    private static void line(VertexConsumer consumer, PoseStack.Pose pose,
            float x0, float y0, float z0, float x1, float y1, float z1, int r, int g, int b) {
        consumer.addVertex(pose, x0, y0, z0).setColor(r, g, b, 190);
        consumer.addVertex(pose, x1, y1, z1).setColor(r, g, b, 190);
    }
}
