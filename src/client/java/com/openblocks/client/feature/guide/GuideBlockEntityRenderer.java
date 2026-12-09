package com.openblocks.client.feature.guide;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.openblocks.OpenBlocksConfig;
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

/** Submits the guide wireframe through Minecraft's queued geometry path. */
public final class GuideBlockEntityRenderer implements BlockEntityRenderer<GuideBlockEntity, GuideBlockEntityRenderer.State> {
    public static final class State extends BlockEntityRenderState {
        private List<GuideShape.Vec3iPos> points = List.of();
        private int color;

        private State() {}
    }

    public GuideBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(GuideBlockEntity guide, State state, float partialTick, Vec3 cameraPos,
                                  net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderState.extractBase(guide, state, overlay);
        if (!guide.isActive() || guide.getLevel() == null) {
            state.points = List.of();
            return;
        }
        state.points = List.copyOf(guide.getShape().generatePoints(guide.getSizeX(), guide.getSizeY(), guide.getSizeZ()));
        state.color = guide.getColor();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (!OpenBlocksConfig.isFeatureEnabled("building_guide") || state.points.isEmpty()) {
            return;
        }
        int rgb = state.color;
        collector.submitCustomGeometry(poseStack, RenderTypes.linesTranslucent(), (pose, out) -> {
            for (GuideShape.Vec3iPos point : state.points) {
                float x0 = point.x() + 0.05F, y0 = point.y() + 0.05F, z0 = point.z() + 0.05F;
                float x1 = point.x() + 0.95F, y1 = point.y() + 0.95F, z1 = point.z() + 0.95F;
                line(out, pose, x0,y0,z0, x1,y0,z0, rgb);
                line(out, pose, x1,y0,z0, x1,y0,z1, rgb);
                line(out, pose, x1,y0,z1, x0,y0,z1, rgb);
                line(out, pose, x0,y0,z1, x0,y0,z0, rgb);
                line(out, pose, x0,y1,z0, x1,y1,z0, rgb);
                line(out, pose, x1,y1,z0, x1,y1,z1, rgb);
                line(out, pose, x1,y1,z1, x0,y1,z1, rgb);
                line(out, pose, x0,y1,z1, x0,y1,z0, rgb);
                line(out, pose, x0,y0,z0, x0,y1,z0, rgb);
                line(out, pose, x1,y0,z0, x1,y1,z0, rgb);
                line(out, pose, x1,y0,z1, x1,y1,z1, rgb);
                line(out, pose, x0,y0,z1, x0,y1,z1, rgb);
            }
        });
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    private static void line(VertexConsumer out, PoseStack.Pose pose,
                             float x0, float y0, float z0, float x1, float y1, float z1, int rgb) {
        out.addVertex(pose, x0, y0, z0).setColor(rgb | 0xBE000000);
        out.addVertex(pose, x1, y1, z1).setColor(rgb | 0xBE000000);
    }
}
