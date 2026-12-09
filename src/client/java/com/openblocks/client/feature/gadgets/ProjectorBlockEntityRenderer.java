package com.openblocks.client.feature.gadgets;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.openblocks.feature.gadgets.HeightMapData;
import com.openblocks.feature.gadgets.ProjectorBlockEntity;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;

/** Queues the projector's sampled terrain map using standard Minecraft geometry submission. */
public final class ProjectorBlockEntityRenderer implements BlockEntityRenderer<ProjectorBlockEntity, ProjectorBlockEntityRenderer.State> {
    public static final class State extends BlockEntityRenderState {
        private int gridSize;
        private List<Integer> heights = List.of();
        private List<Integer> colors = List.of();
    }

    public ProjectorBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ProjectorBlockEntity entity, State state, float partialTick, Vec3 cameraPos,
                                  net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderState.extractBase(entity, state, overlay);
        HeightMapData data = entity.getMapData();
        if (data == null) {
            state.heights = List.of();
            state.colors = List.of();
            return;
        }
        state.gridSize = data.gridSize();
        state.heights = List.copyOf(data.heights());
        state.colors = List.copyOf(data.colors());
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        int grid = state.gridSize;
        int count = Math.min(grid * grid, Math.min(state.heights.size(), state.colors.size()));
        if (count == 0 || grid <= 0) return;
        int min = state.heights.stream().limit(count).mapToInt(Integer::intValue).min().orElse(0);
        int max = state.heights.stream().limit(count).mapToInt(Integer::intValue).max().orElse(min);
        float span = Math.max(1.0F, max - min);
        collector.submitCustomGeometry(poseStack, RenderTypes.debugQuads(), (pose, out) -> {
            float cell = 1.0F / grid;
            for (int i = 0; i < count; i++) {
                float x0 = (i % grid) * cell;
                float z0 = (i / grid) * cell;
                float x1 = x0 + cell;
                float z1 = z0 + cell;
                float y = 0.65F + ((state.heights.get(i) - min) / span) * 0.45F + 0.04F;
                int rgb = state.colors.get(i) & 0xFFFFFF;
                out.addVertex(pose,x0,y,z1).setColor(0xBE000000 | rgb);
                out.addVertex(pose,x1,y,z1).setColor(0xBE000000 | rgb);
                out.addVertex(pose,x1,y,z0).setColor(0xBE000000 | rgb);
                out.addVertex(pose,x0,y,z0).setColor(0xBE000000 | rgb);
            }
        });
    }
}
